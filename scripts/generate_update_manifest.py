#!/usr/bin/env python3
"""
Builds, validates, and optionally Ed25519-signs BalalGram update manifests.
Also supports marking a published release manifest as withdrawn or superseded.
"""

import argparse
import base64
import datetime
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import zipfile

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
if SCRIPT_DIR not in sys.path:
    sys.path.insert(0, SCRIPT_DIR)
import ed25519_util  # noqa: E402


SCHEMA_VERSION = 1


def canonical_manifest_payload(manifest: dict) -> bytes:
    """
    Produces the exact deterministic UTF-8 payload shared identically between Python and Java.
    """
    notes = manifest.get("release_notes", "")
    notes_sha256 = hashlib.sha256(notes.encode("utf-8")).hexdigest()
    lines = [
        "BALAL_UPDATE_MANIFEST_V1",
        f"schema_version={int(manifest['schema_version'])}",
        f"application_id={manifest['application_id']}",
        f"product_name={manifest['product_name']}",
        f"channel={manifest['channel']}",
        f"version_name={manifest['version_name']}",
        f"version_code={int(manifest['version_code'])}",
        f"min_supported_version_code={int(manifest['min_supported_version_code'])}",
        f"release_date={manifest['release_date']}",
        f"release_notes_sha256={notes_sha256}",
        f"min_android_sdk={int(manifest['min_android_sdk'])}",
        f"mandatory={'true' if manifest.get('mandatory', False) else 'false'}",
        f"withdrawn={'true' if manifest.get('withdrawn', False) else 'false'}",
        f"superseded_by={manifest.get('superseded_by') or ''}",
        f"expires_at={manifest.get('expires_at') or ''}",
        f"signing_cert_sha256={(manifest.get('signing_cert_sha256') or '').lower()}",
    ]
    assets = sorted(
        manifest.get("assets", []),
        key=lambda a: (a.get("abi", ""), a.get("url", "")),
    )
    for asset in assets:
        lines.append(
            "asset="
            + "|".join([
                asset["abi"],
                asset["url"],
                str(int(asset["size_bytes"])),
                asset["sha256"].lower(),
                str(int(asset.get("min_android_sdk", manifest["min_android_sdk"]))),
                str(int(asset.get("version_code", manifest["version_code"]))),
            ])
        )
    lines.append(f"key_id={manifest.get('key_id') or ''}")
    return ("\n".join(lines) + "\n").encode("utf-8")


def sha256_file(path: str) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(65536), b""):
            h.update(chunk)
    return h.hexdigest()


def _find_tool(name: str):
    direct = shutil.which(name)
    if direct:
        return direct
    sdk_root = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT") or os.path.join(os.path.expanduser("~"), "AppData", "Local", "Android", "Sdk")
    bt_dir = os.path.join(sdk_root, "build-tools")
    if os.path.isdir(bt_dir):
        for ver in sorted(os.listdir(bt_dir), reverse=True):
            cand = os.path.join(bt_dir, ver, name)
            if os.path.exists(cand):
                return cand
            if os.path.exists(cand + ".exe"):
                return cand + ".exe"
            if os.path.exists(cand + ".bat"):
                return cand + ".bat"
    return None


def inspect_apk(apk_path: str) -> dict:
    aapt2 = _find_tool("aapt2")
    apksigner = _find_tool("apksigner")
    info = {
        "package_name": None,
        "version_code": None,
        "version_name": None,
        "min_sdk": 23,
        "abis": [],
        "signing_cert_sha256": None,
        "size_bytes": os.path.getsize(apk_path),
        "sha256": sha256_file(apk_path),
    }

    with zipfile.ZipFile(apk_path) as zf:
        abis = sorted({
            name.split("/")[1]
            for name in zf.namelist()
            if name.startswith("lib/") and name.count("/") >= 2
        })
        info["abis"] = abis

    if aapt2:
        res_aapt = subprocess.run([aapt2, "dump", "badging", apk_path], capture_output=True, text=True, encoding="utf-8", errors="replace")
        if res_aapt.returncode == 0:
            badging = res_aapt.stdout
            m_pkg = re.search(r"package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'", badging)
            if m_pkg:
                info["package_name"] = m_pkg.group(1)
                info["version_code"] = int(m_pkg.group(2))
                info["version_name"] = m_pkg.group(3)
            m_sdk = re.search(r"sdkVersion:'(\d+)'", badging)
            if m_sdk:
                info["min_sdk"] = int(m_sdk.group(1))
            m_nat = re.search(r"native-code: (.+)", badging)
            if m_nat and not info["abis"]:
                info["abis"] = re.findall(r"'([^']+)'", m_nat.group(1))

    if apksigner:
        res_sig = subprocess.run([apksigner, "verify", "--print-certs", apk_path], shell=apksigner.lower().endswith(".bat"), capture_output=True, text=True, encoding="utf-8", errors="replace")
        if res_sig.returncode == 0:
            m_cert = re.search(r"Signer #1 certificate SHA-256 digest:\s*([0-9a-fA-F]{64})", res_sig.stdout)
            if m_cert:
                info["signing_cert_sha256"] = m_cert.group(1).lower()

    return info


def sign_manifest(manifest: dict, private_key_raw: str, key_id: str) -> dict:
    manifest["key_id"] = key_id
    manifest["signature"] = ""
    if private_key_raw:
        seed = ed25519_util.parse_key_bytes(private_key_raw)
        payload = canonical_manifest_payload(manifest)
        manifest["signature"] = base64.b64encode(ed25519_util.sign(seed, payload)).decode("ascii")
    return manifest


def validate_manifest_dict(m: dict):
    if int(m.get("schema_version", -1)) != SCHEMA_VERSION:
        raise ValueError("Invalid schema_version")
    for req in ("application_id", "product_name", "channel", "version_name", "release_date", "signing_cert_sha256"):
        if not isinstance(m.get(req), str) or not m[req].strip():
            raise ValueError(f"Missing required field '{req}'")
    if m["channel"] not in ("stable", "beta"):
        raise ValueError(f"Invalid channel: {m['channel']}")
    if int(m.get("version_code", 0)) <= 0:
        raise ValueError("version_code must be > 0")
    if int(m.get("min_supported_version_code", 0)) < 1:
        raise ValueError("min_supported_version_code must be >= 1")
    if int(m.get("min_android_sdk", 0)) < 21:
        raise ValueError("min_android_sdk must be >= 21")
    if not re.fullmatch(r"[0-9a-f]{64}", m["signing_cert_sha256"].lower()):
        raise ValueError("signing_cert_sha256 must be 64 hex chars")
    assets = m.get("assets")
    if not isinstance(assets, list) or not assets:
        raise ValueError("assets must be a non-empty list")
    for a in assets:
        if not str(a.get("url", "")).startswith("https://"):
            raise ValueError(f"Asset URL must use HTTPS: {a.get('url')}")
        if int(a.get("size_bytes", 0)) <= 0:
            raise ValueError("Asset size_bytes must be > 0")
        if not re.fullmatch(r"[0-9a-f]{64}", str(a.get("sha256", "")).lower()):
            raise ValueError("Asset sha256 must be 64 hex chars")
        if not a.get("abi"):
            raise ValueError("Asset abi required")


def main():
    parser = argparse.ArgumentParser(description="Generate or update signed BalalGram release update manifest")
    parser.add_argument("--apk", action="append", default=[], help="Path to built APK (repeatable)")
    parser.add_argument("--channel", choices=["stable", "beta"])
    parser.add_argument("--tag", help="Git release tag (used in GitHub download URLs)")
    parser.add_argument("--owner", default="The-NeXeR")
    parser.add_argument("--repo", default="Balal-Gram")
    parser.add_argument("--release-notes-file", default="")
    parser.add_argument("--release-notes", default="")
    parser.add_argument("--min-supported-version-code", type=int, default=1)
    parser.add_argument("--mandatory", action="store_true")
    parser.add_argument("--expires-at", default="")
    parser.add_argument("--signing-cert-sha256", default="")
    parser.add_argument("--ed25519-private-key", default="", help="32-byte Ed25519 seed (base64/hex) or env var name")
    parser.add_argument("--key-id", default="k1")
    parser.add_argument("--output-manifest", required=True)
    parser.add_argument("--output-checksums", default="")
    parser.add_argument("--withdraw", action="store_true", help="Mark existing --output-manifest as withdrawn and re-sign")
    parser.add_argument("--superseded-by", default="", help="Optional replacement version_name when withdrawing")
    args = parser.parse_args()

    raw_priv = os.environ.get(args.ed25519_private_key, args.ed25519_private_key).strip() if args.ed25519_private_key else ""

    if args.withdraw:
        with open(args.output_manifest, "r", encoding="utf-8") as f:
            manifest = json.load(f)
        manifest["withdrawn"] = True
        if args.superseded_by:
            manifest["superseded_by"] = args.superseded_by
        manifest = sign_manifest(manifest, raw_priv, args.key_id)
        validate_manifest_dict(manifest)
        with open(args.output_manifest, "w", encoding="utf-8", newline="\n") as f:
            json.dump(manifest, f, indent=2, ensure_ascii=False)
            f.write("\n")
        print(f"Withdrew manifest: {args.output_manifest}")
        return

    if not args.apk or not args.channel or not args.tag:
        parser.error("--apk, --channel, and --tag are required unless --withdraw is set")

    notes = args.release_notes
    if args.release_notes_file and os.path.exists(args.release_notes_file):
        notes = open(args.release_notes_file, "r", encoding="utf-8").read()

    assets = []
    checksum_lines = []
    primary_meta = None
    supported_abis = set()

    for apk_path in args.apk:
        apk_abs = os.path.abspath(apk_path)
        meta = inspect_apk(apk_abs)
        if primary_meta is None:
            primary_meta = meta
        cert = (args.signing_cert_sha256 or meta.get("signing_cert_sha256") or "").lower()
        if not cert:
            raise RuntimeError(f"Could not determine signing_cert_sha256 for {apk_abs}")
        if meta["package_name"] and meta["package_name"] != "com.balalgram.messenger":
            raise RuntimeError(f"Unexpected package name '{meta['package_name']}' in {apk_abs}")
        if not meta["version_code"] or not meta["version_name"]:
            raise RuntimeError(f"Could not extract version_code/version_name from {apk_abs}")

        abis = meta["abis"]
        if len(abis) > 1 or not abis:
            abi_key = "universal"
            supported_abis.update(abis or ["arm64-v8a"])
        else:
            abi_key = abis[0]
            supported_abis.add(abi_key)

        filename = os.path.basename(apk_abs)
        url = f"https://github.com/{args.owner}/{args.repo}/releases/download/{args.tag}/{filename}"
        assets.append({
            "name": filename,
            "abi": abi_key,
            "url": url,
            "size_bytes": meta["size_bytes"],
            "sha256": meta["sha256"],
            "min_android_sdk": meta["min_sdk"],
            "version_code": meta["version_code"],
        })
        checksum_lines.append(f"{meta['sha256']}  {filename}")

    now_utc = datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
    max_vc = max(a["version_code"] for a in assets)
    min_sdk = min(a["min_android_sdk"] for a in assets)

    manifest = {
        "schema_version": SCHEMA_VERSION,
        "application_id": primary_meta["package_name"] or "com.balalgram.messenger",
        "product_name": "BalalGram",
        "channel": args.channel,
        "tag": args.tag,
        "version_name": primary_meta["version_name"],
        "version_code": max_vc,
        "min_supported_version_code": args.min_supported_version_code,
        "release_date": now_utc,
        "release_notes": notes,
        "min_android_sdk": min_sdk,
        "supported_abis": sorted(supported_abis),
        "mandatory": bool(args.mandatory),
        "withdrawn": False,
        "superseded_by": "",
        "expires_at": args.expires_at,
        "signing_cert_sha256": (args.signing_cert_sha256 or primary_meta["signing_cert_sha256"]).lower(),
        "assets": assets,
        "key_id": args.key_id if raw_priv else "",
        "signature": "",
    }
    manifest = sign_manifest(manifest, raw_priv, args.key_id if raw_priv else "")
    validate_manifest_dict(manifest)

    os.makedirs(os.path.dirname(os.path.abspath(args.output_manifest)), exist_ok=True)
    with open(args.output_manifest, "w", encoding="utf-8", newline="\n") as f:
        json.dump(manifest, f, indent=2, ensure_ascii=False)
        f.write("\n")

    if args.output_checksums:
        for mf in (args.output_manifest,):
            checksum_lines.append(f"{sha256_file(mf)}  {os.path.basename(mf)}")
        os.makedirs(os.path.dirname(os.path.abspath(args.output_checksums)), exist_ok=True)
        with open(args.output_checksums, "w", encoding="utf-8", newline="\n") as f:
            f.write("\n".join(checksum_lines) + "\n")

    print(f"Generated update manifest: {args.output_manifest} (signed={bool(manifest['signature'])})")


if __name__ == "__main__":
    main()

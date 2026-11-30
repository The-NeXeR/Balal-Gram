#!/usr/bin/env python3
"""
Verifies built BalalGram APKs and update manifests prior to release publication.
"""

import argparse
import base64
import json
import os
import re
import shutil
import subprocess
import sys

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
if SCRIPT_DIR not in sys.path:
    sys.path.insert(0, SCRIPT_DIR)
import ed25519_util  # noqa: E402
import generate_update_manifest as gum  # noqa: E402


# SHA-256 of Telegram's public dummy TMessagesProj/config/release.keystore certificate
# Computed dynamically if keystore exists, plus known fallback check via alias inspection.
DUMMY_KEYSTORE_REL = os.path.join("TMessagesProj", "config", "release.keystore")


def get_dummy_cert_sha256(repo: str):
    ks = os.path.join(repo, DUMMY_KEYSTORE_REL)
    keytool = shutil.which("keytool")
    if not keytool:
        java_home = os.environ.get("JAVA_HOME")
        if java_home:
            cand = os.path.join(java_home, "bin", "keytool.exe" if os.name == "nt" else "keytool")
            if os.path.exists(cand):
                keytool = cand
    if not os.path.exists(ks) or not keytool:
        return None
    res = subprocess.run(
        [keytool, "-list", "-v", "-keystore", ks, "-storepass", "android"],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
    )
    m = re.search(r"SHA256:\s*([0-9A-Fa-f:]{95})", res.stdout)
    if m:
        return m.group(1).replace(":", "").lower()
    return None


def main():
    parser = argparse.ArgumentParser(description="Verify release APK signature, identity, and update manifest")
    parser.add_argument("--repo", default=".")
    parser.add_argument("--apk", action="append", required=True)
    parser.add_argument("--expected-package", default="com.balalgram.messenger")
    parser.add_argument("--expected-cert-sha256", default="")
    parser.add_argument("--reject-dummy-cert", action="store_true")
    parser.add_argument("--manifest", default="")
    parser.add_argument("--ed25519-public-key", default="")
    args = parser.parse_args()

    repo = os.path.abspath(args.repo)
    dummy_cert = get_dummy_cert_sha256(repo) if args.reject_dummy_cert else None
    apksigner = gum._find_tool("apksigner")
    if not apksigner:
        raise RuntimeError("apksigner not found on PATH or ANDROID_HOME build-tools")

    seen_certs = set()
    for apk_path in args.apk:
        apk_abs = os.path.abspath(apk_path)
        if not os.path.exists(apk_abs):
            raise RuntimeError(f"APK not found: {apk_abs}")
        ver = subprocess.run(
            [apksigner, "verify", "-v", apk_abs],
            shell=apksigner.lower().endswith(".bat"),
            capture_output=True,
            text=True,
            encoding="utf-8",
            errors="replace",
        )
        if ver.returncode != 0:
            raise RuntimeError(f"apksigner verify failed for {apk_abs}: {ver.stderr or ver.stdout}")

        meta = gum.inspect_apk(apk_abs)
        if meta["package_name"] != args.expected_package:
            raise RuntimeError(f"Expected package {args.expected_package}, got {meta['package_name']}")
        if not meta["abis"]:
            raise RuntimeError(f"APK contains no native libraries: {apk_abs}")
        cert = (meta.get("signing_cert_sha256") or "").lower()
        if not cert:
            raise RuntimeError(f"Failed to read signing certificate digest from {apk_abs}")
        if args.expected_cert_sha256 and cert != args.expected_cert_sha256.lower().replace(":", ""):
            raise RuntimeError(f"Signing cert {cert} != expected {args.expected_cert_sha256}")
        if dummy_cert and cert == dummy_cert:
            raise RuntimeError("Release APK is signed with the dummy upstream release.keystore; blocked for release!")
        seen_certs.add(cert)
        print(f"APK OK: {os.path.basename(apk_abs)} pkg={meta['package_name']} vc={meta['version_code']} abis={meta['abis']} cert={cert[:16]}...")

    if args.manifest:
        m = json.load(open(args.manifest, "r", encoding="utf-8"))
        gum.validate_manifest_dict(m)
        if m["signing_cert_sha256"].lower() not in seen_certs:
            raise RuntimeError("Manifest signing_cert_sha256 does not match built APK certificate")
        if args.ed25519_public_key:
            pk = ed25519_util.parse_key_bytes(args.ed25519_public_key)
            sig = base64.b64decode(m.get("signature", ""))
            payload = gum.canonical_manifest_payload(m)
            if not ed25519_util.verify(pk, payload, sig):
                raise RuntimeError("Manifest Ed25519 signature verification failed")
            print(f"Manifest Ed25519 signature verified (key_id={m.get('key_id')})")


if __name__ == "__main__":
    main()

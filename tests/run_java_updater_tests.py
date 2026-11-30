#!/usr/bin/env python3
"""
Compiles pure Java 8 production classes from org.telegram.messenger.balalgram.updates.*
against minimal test stubs (Java 8 target) and executes BalalUpdaterTests, including
live Python-to-Java Ed25519 manifest signature cross-verification.
"""

import argparse
import base64
import json
import os
import shutil
import subprocess
import sys
import tempfile

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))


def find_jdk_tool(name: str) -> str:
    direct = shutil.which(name)
    if direct:
        return direct
    for base in [os.environ.get("JAVA_HOME", ""), r"C:\Program Files\Microsoft\jdk-17.0.20.101-hotspot"]:
        if base:
            cand = os.path.join(base, "bin", name + (".exe" if os.name == "nt" else ""))
            if os.path.exists(cand):
                return cand
    raise RuntimeError(f"Could not locate JDK tool: {name}")


def main():
    parser = argparse.ArgumentParser(description="Run pure Java 8 in-app updater unit tests")
    parser.add_argument("--repo", default=".")
    args = parser.parse_args()
    repo = os.path.abspath(args.repo)

    sys.path.insert(0, os.path.join(repo, "scripts"))
    import ed25519_util  # noqa: E402
    import generate_update_manifest as gum  # noqa: E402

    javac = find_jdk_tool("javac")
    java = find_jdk_tool("java")

    updates_dir = os.path.join(repo, "TMessagesProj", "src", "main", "java", "org", "telegram", "messenger", "balalgram", "updates")
    stubs_dir = os.path.join(repo, "tests", "java", "stubs")
    test_file = os.path.join(repo, "tests", "java", "BalalUpdaterTests.java")

    prod_files = [
        os.path.join(updates_dir, fn)
        for fn in (
            "Ed25519Verifier.java",
            "UpdateManifest.java",
            "UpdateManifestParser.java",
            "UpdatePreferences.java",
            "GitHubReleaseProvider.java",
            "UpdateChecker.java",
            "UpdateDownloader.java",
            "UpdateVerifier.java",
            "UpdateInstaller.java",
        )
    ]
    stub_files = [
        os.path.join(dp, fn)
        for dp, _, fns in os.walk(stubs_dir)
        for fn in fns
        if fn.endswith(".java")
    ]
    sources = prod_files + stub_files + [test_file]

    with tempfile.TemporaryDirectory() as tmp:
        classes_dir = os.path.join(tmp, "classes")
        os.makedirs(classes_dir, exist_ok=True)
        src_list = os.path.join(tmp, "sources.txt")
        with open(src_list, "w", encoding="utf-8") as f:
            for p in sources:
                f.write(p + "\n")

        subprocess.check_call([javac, "--release", "8", "-encoding", "UTF-8", "-d", classes_dir, f"@{src_list}"])

        # Generate a live Python-signed manifest containing Unicode emojis, newlines, and URLs
        seed = b"\x42" * 32
        pk = ed25519_util.public_key_from_seed(seed)
        keyring_json = json.dumps({"k1": base64.b64encode(pk).decode("ascii")}, separators=(",", ":"))
        sample_manifest = {
            "schema_version": 1,
            "application_id": "com.balalgram.messenger",
            "product_name": "BalalGram",
            "channel": "stable",
            "tag": "v13.3.0-stable",
            "version_name": "13.3.0",
            "version_code": 73048,
            "min_supported_version_code": 73000,
            "release_date": "2026-12-01T00:00:00Z",
            "release_notes": "Released 🌽 BalalGram v13.3.0!\nSee https://github.com/The-NeXeR/Balal-Gram for details.",
            "min_android_sdk": 23,
            "supported_abis": ["arm64-v8a"],
            "mandatory": False,
            "withdrawn": False,
            "superseded_by": "",
            "expires_at": "2027-01-01T00:00:00Z",
            "signing_cert_sha256": "a" * 64,
            "assets": [
                {
                    "name": "BalalGram-arm64-release.apk",
                    "abi": "arm64-v8a",
                    "url": "https://github.com/The-NeXeR/Balal-Gram/releases/download/v13.3.0-stable/BalalGram-arm64-release.apk",
                    "size_bytes": 41895205,
                    "sha256": "b" * 64,
                    "min_android_sdk": 23,
                    "version_code": 73048,
                }
            ],
            "key_id": "",
            "signature": "",
        }
        signed = gum.sign_manifest(sample_manifest, seed.hex(), "k1")
        manifest_path = os.path.join(tmp, "signed_manifest.json")
        with open(manifest_path, "w", encoding="utf-8") as f:
            json.dump(signed, f, ensure_ascii=False)

        subprocess.check_call([java, "-cp", classes_dir, "BalalUpdaterTests", manifest_path, keyring_json])


if __name__ == "__main__":
    main()

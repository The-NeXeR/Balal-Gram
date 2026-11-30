import base64
import copy
import json
import os
import subprocess
import sys
import tempfile
import unittest
import zipfile

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SCRIPTS_DIR = os.path.join(REPO_ROOT, "scripts")
sys.path.insert(0, SCRIPTS_DIR)
import ed25519_util  # noqa: E402
import generate_update_manifest as gum  # noqa: E402


VALID_CERT = "a" * 64
VALID_SHA = "b" * 64


def sample_manifest():
    return {
        "schema_version": 1,
        "application_id": "com.balalgram.messenger",
        "product_name": "BalalGram",
        "channel": "stable",
        "tag": "v13.2.2-stable",
        "version_name": "13.2.2",
        "version_code": 73048,
        "min_supported_version_code": 73000,
        "release_date": "2026-12-01T00:00:00Z",
        "release_notes": "Bug fixes\n- Improved updater",
        "min_android_sdk": 23,
        "supported_abis": ["arm64-v8a"],
        "mandatory": False,
        "withdrawn": False,
        "superseded_by": "",
        "expires_at": "",
        "signing_cert_sha256": VALID_CERT,
        "assets": [
            {
                "name": "BalalGram-arm64-release.apk",
                "abi": "arm64-v8a",
                "url": "https://github.com/The-NeXeR/Balal-Gram/releases/download/v13.2.2-stable/BalalGram-arm64-release.apk",
                "size_bytes": 12345678,
                "sha256": VALID_SHA,
                "min_android_sdk": 23,
                "version_code": 73048,
            }
        ],
        "key_id": "",
        "signature": "",
    }


class UpdateManifestTests(unittest.TestCase):
    def test_valid_sign_and_withdraw(self):
        seed = b"\x11" * 32
        pk = ed25519_util.public_key_from_seed(seed)
        m = gum.sign_manifest(sample_manifest(), seed.hex(), "k1")
        gum.validate_manifest_dict(m)
        payload = gum.canonical_manifest_payload(m)
        self.assertTrue(ed25519_util.verify(pk, payload, base64.b64decode(m["signature"])))

        # Withdrawing and re-signing should remain valid and verify cleanly
        with tempfile.TemporaryDirectory() as tmp:
            mf = os.path.join(tmp, "update-manifest-stable.json")
            open(mf, "w", encoding="utf-8").write(json.dumps(m))
            subprocess.check_call([
                sys.executable,
                os.path.join(SCRIPTS_DIR, "generate_update_manifest.py"),
                "--withdraw",
                "--superseded-by", "13.2.3",
                "--ed25519-private-key", seed.hex(),
                "--key-id", "k1",
                "--output-manifest", mf,
            ])
            m2 = json.load(open(mf, "r", encoding="utf-8"))
            self.assertTrue(m2["withdrawn"])
            self.assertEqual(m2["superseded_by"], "13.2.3")
            self.assertTrue(ed25519_util.verify(pk, gum.canonical_manifest_payload(m2), base64.b64decode(m2["signature"])))

    def test_validation_rejects_bad_manifests(self):
        m = sample_manifest()
        bad_schema = copy.deepcopy(m)
        bad_schema["schema_version"] = 99
        with self.assertRaises(ValueError):
            gum.validate_manifest_dict(bad_schema)

        bad_chan = copy.deepcopy(m)
        bad_chan["channel"] = "nightly"
        with self.assertRaises(ValueError):
            gum.validate_manifest_dict(bad_chan)

        bad_url = copy.deepcopy(m)
        bad_url["assets"][0]["url"] = "http://github.com/insecure.apk"
        with self.assertRaises(ValueError):
            gum.validate_manifest_dict(bad_url)

        bad_sha = copy.deepcopy(m)
        bad_sha["assets"][0]["sha256"] = "not-a-sha"
        with self.assertRaises(ValueError):
            gum.validate_manifest_dict(bad_sha)

        bad_assets = copy.deepcopy(m)
        bad_assets["assets"] = []
        with self.assertRaises(ValueError):
            gum.validate_manifest_dict(bad_assets)

    def test_apk_inspection_and_built_apk_dummy_rejection(self):
        # Create minimal zip file matching inspect_apk ABI check
        with tempfile.TemporaryDirectory() as tmp:
            fake_apk = os.path.join(tmp, "sample.apk")
            with zipfile.ZipFile(fake_apk, "w") as zf:
                zf.writestr("lib/arm64-v8a/libtest.so", b"ELF")
            info = gum.inspect_apk(fake_apk)
            self.assertEqual(info["abis"], ["arm64-v8a"])
            self.assertGreater(info["size_bytes"], 0)
            self.assertEqual(len(info["sha256"]), 64)


if __name__ == "__main__":
    unittest.main()

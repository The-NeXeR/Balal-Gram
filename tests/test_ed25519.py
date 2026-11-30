import base64
import json
import os
import subprocess
import sys
import tempfile
import unittest

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SCRIPTS_DIR = os.path.join(REPO_ROOT, "scripts")
sys.path.insert(0, SCRIPTS_DIR)
import ed25519_util  # noqa: E402


class Ed25519Tests(unittest.TestCase):
    def test_rfc8032_vectors(self):
        ed25519_util.self_test()

    def test_keygen_sign_verify_cli(self):
        out = subprocess.check_output(
            [sys.executable, os.path.join(SCRIPTS_DIR, "ed25519_util.py"), "keygen", "--key-id", "test1"],
            encoding="utf-8",
        )
        kp = json.loads(out)
        self.assertEqual(kp["key_id"], "test1")
        with tempfile.TemporaryDirectory() as tmp:
            payload_file = os.path.join(tmp, "payload.txt")
            sig_file = os.path.join(tmp, "payload.sig")
            with open(payload_file, "wb") as f:
                f.write(b"BALAL_UPDATE_MANIFEST_V1\nversion_code=73048\n")
            subprocess.check_call([
                sys.executable,
                os.path.join(SCRIPTS_DIR, "ed25519_util.py"),
                "sign",
                "--file", payload_file,
                "--private-key", kp["private_key_b64"],
                "--out", sig_file,
            ])
            subprocess.check_call([
                sys.executable,
                os.path.join(SCRIPTS_DIR, "ed25519_util.py"),
                "verify",
                "--file", payload_file,
                "--public-key", kp["public_key_b64"],
                "--sig", sig_file,
            ])
            # Mutate payload -> verification must fail
            with open(payload_file, "wb") as f:
                f.write(b"BALAL_UPDATE_MANIFEST_V1\nversion_code=73049\n")
            res = subprocess.run([
                sys.executable,
                os.path.join(SCRIPTS_DIR, "ed25519_util.py"),
                "verify",
                "--file", payload_file,
                "--public-key", kp["public_key_b64"],
                "--sig", sig_file,
            ], capture_output=True)
            self.assertNotEqual(res.returncode, 0)

    def test_invalid_inputs_rejected(self):
        pk = b"\x00" * 32
        self.assertFalse(ed25519_util.verify(b"\x00" * 31, b"abc", b"\x00" * 64))
        self.assertFalse(ed25519_util.verify(pk, b"abc", b"\x00" * 63))
        self.assertFalse(ed25519_util.verify(pk, b"abc", b"\xff" * 64))


if __name__ == "__main__":
    unittest.main()

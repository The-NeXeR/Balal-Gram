#!/usr/bin/env python3
"""
Pure-Python RFC 8032 Ed25519 key generation, signing, and verification utility.

Uses only the Python standard library (hashlib, secrets, json, argparse) so CI and
local release scripts require no external cryptographic dependencies.
"""

import argparse
import base64
import hashlib
import json
import os
import secrets
import sys

P = 2**255 - 19
L = 2**252 + 27742317777372353535851937790883648493


def _inv(z):
    return pow(z, P - 2, P)


D = (-121665 * _inv(121666)) % P
I = pow(2, (P - 1) // 4, P)


def _xrecover(y):
    xx = (y * y - 1) * _inv(D * y * y + 1)
    x = pow(xx, (P + 3) // 8, P)
    if (x * x - xx) % P != 0:
        x = (x * I) % P
    if x % 2 != 0:
        x = P - x
    return x


By = (4 * _inv(5)) % P
Bx = _xrecover(By)
B = (Bx % P, By % P, 1, (Bx * By) % P)


def _edwards_add(pt1, pt2):
    x1, y1, z1, t1 = pt1
    x2, y2, z2, t2 = pt2
    a = ((y1 - x1) * (y2 - x2)) % P
    b = ((y1 + x1) * (y2 + x2)) % P
    c = (t1 * 2 * D * t2) % P
    dd = (z1 * 2 * z2) % P
    e = (b - a) % P
    f = (dd - c) % P
    g = (dd + c) % P
    h = (b + a) % P
    return ((e * f) % P, (g * h) % P, (f * g) % P, (e * h) % P)


def _edwards_double(pt):
    x1, y1, z1, _ = pt
    a = (x1 * x1) % P
    b = (y1 * y1) % P
    c = (2 * z1 * z1) % P
    dd = (-a) % P
    e = ((x1 + y1) ** 2 - a - b) % P
    g = (dd + b) % P
    f = (g - c) % P
    h = (dd - b) % P
    return ((e * f) % P, (g * h) % P, (f * g) % P, (e * h) % P)


def _scalarmult(pt, e):
    res = (0, 1, 1, 0)
    cur = pt
    while e > 0:
        if e & 1:
            res = _edwards_add(res, cur)
        cur = _edwards_double(cur)
        e >>= 1
    return res


def _encodepoint(pt):
    x, y, z, _ = pt
    zi = _inv(z)
    x = (x * zi) % P
    y = (y * zi) % P
    bits = y | ((x & 1) << 255)
    return bits.to_bytes(32, "little")


def _decodepoint(s):
    if len(s) != 32:
        raise ValueError("Invalid public key length")
    un = int.from_bytes(s, "little")
    y = un & ((1 << 255) - 1)
    x_sign = (un >> 255) & 1
    if y >= P:
        raise ValueError("Invalid point y")
    u = (y * y - 1) % P
    v = (D * y * y + 1) % P
    # sqrt(u/v) = u * v^3 * (u * v^7)^((P-5)/8)
    v3 = (v * v * v) % P
    v7 = (v3 * v3 * v) % P
    x = (u * v3 * pow((u * v7) % P, (P - 5) // 8, P)) % P
    vx2 = (v * x * x) % P
    if vx2 != u:
        if vx2 == (-u) % P:
            x = (x * I) % P
        else:
            raise ValueError("Point not on curve")
    if x == 0 and x_sign == 1:
        raise ValueError("Invalid negative zero x")
    if (x & 1) != x_sign:
        x = P - x
    return (x, y, 1, (x * y) % P)


def _hint(m):
    return int.from_bytes(hashlib.sha512(m).digest(), "little")


def _secret_expand(seed):
    if len(seed) != 32:
        raise ValueError("Ed25519 seed must be 32 bytes")
    h = hashlib.sha512(seed).digest()
    a = int.from_bytes(h[:32], "little")
    a &= (1 << 254) - 8
    a |= 1 << 254
    return a, h[32:]


def public_key_from_seed(seed: bytes) -> bytes:
    a, _ = _secret_expand(seed)
    return _encodepoint(_scalarmult(B, a))


def sign(seed: bytes, message: bytes) -> bytes:
    a, prefix = _secret_expand(seed)
    pk = _encodepoint(_scalarmult(B, a))
    r = _hint(prefix + message) % L
    R = _encodepoint(_scalarmult(B, r))
    h = _hint(R + pk + message) % L
    s = (r + h * a) % L
    return R + s.to_bytes(32, "little")


def verify(public_key: bytes, message: bytes, signature: bytes) -> bool:
    if len(public_key) != 32 or len(signature) != 64:
        return False
    try:
        A = _decodepoint(public_key)
        R = _decodepoint(signature[:32])
    except ValueError:
        return False
    s = int.from_bytes(signature[32:], "little")
    if s >= L:
        return False
    h = _hint(signature[:32] + public_key + message) % L
    left = _encodepoint(_scalarmult(B, s))
    right = _encodepoint(_edwards_add(R, _scalarmult(A, h)))
    return left == right


def parse_key_bytes(raw: str) -> bytes:
    raw = raw.strip()
    if len(raw) in (64, 128) and all(c in "0123456789abcdefABCDEF" for c in raw):
        return bytes.fromhex(raw)[:32]
    data = base64.b64decode(raw)
    if len(data) == 64:
        return data[:32]
    if len(data) != 32:
        raise ValueError(f"Expected 32-byte key, got {len(data)} bytes")
    return data


def self_test():
    # RFC 8032 Section 7.1 TEST 1, TEST 2, TEST 3
    vectors = [
        (
            bytes.fromhex("9d61b19deffd5a60ba844af492ec2cc44449c5697b326919703bac031cae7f60"),
            bytes.fromhex("d75a980182b10ab7d54bfed3c964073a0ee172f3daa62325af021a68f707511a"),
            b"",
            bytes.fromhex(
                "e5564300c360ac729086e2cc806e828a84877f1eb8e5d974d873e06522490155"
                "5fb8821590a33bacc61e39701cf9b46bd25bf5f0595bbe24655141438e7a100b"
            ),
        ),
        (
            bytes.fromhex("4ccd089b28ff96da9db6c346ec114e0f5b8a319f35aba624da8cf6ed4fb8a6fb"),
            bytes.fromhex("3d4017c3e843895a92b70aa74d1b7ebc9c982ccf2ec4968cc0cd55f12af4660c"),
            b"r",
            bytes.fromhex(
                "92a009a9f0d4cab8720e820b5f642540a2b27b5416503f8fb3762223ebdb69da"
                "085ac1e43e15996e458f3613d0f11d8c387b2eaeb4302aeeb00d291612bb0c00"
            ),
        ),
        (
            bytes.fromhex("c5aa8df43f9f837bedb7442f31dcb7b166d38535076f094b85ce3a2e0b4458f7"),
            bytes.fromhex("fc51cd8e6218a1a38da47ed00230f0580816ed13ba3303ac5deb911548908025"),
            b"\xaf\x82",
            bytes.fromhex(
                "6291d657deec24024827e69c3abe01a30ce548a284743a445e3680d7db5ac3ac"
                "18ff9b538d16f290ae67f760984dc6594a7c15e9716ed28dc027beceea1ec40a"
            ),
        ),
    ]
    for idx, (sk, expected_pk, msg, expected_sig) in enumerate(vectors, 1):
        pk = public_key_from_seed(sk)
        assert pk == expected_pk, f"Vector {idx} public key mismatch"
        sig = sign(sk, msg)
        assert sig == expected_sig, f"Vector {idx} signature mismatch"
        assert verify(pk, msg, sig), f"Vector {idx} verify failed"
        bad = bytearray(sig)
        bad[0] ^= 1
        assert not verify(pk, msg, bytes(bad)), f"Vector {idx} accepted tampered sig"
    print(f"RFC 8032 Ed25519 self-test passed ({len(vectors)} vectors).")


def main():
    parser = argparse.ArgumentParser(description="Ed25519 utility for BalalGram update manifests")
    sub = parser.add_subparsers(dest="cmd", required=True)

    p_key = sub.add_parser("keygen", help="Generate a new Ed25519 signing keypair")
    p_key.add_argument("--key-id", default="k1")

    p_sign = sub.add_parser("sign", help="Sign a file with an Ed25519 seed (base64 or hex)")
    p_sign.add_argument("--file", required=True)
    p_sign.add_argument("--private-key", required=True, help="32-byte seed in base64/hex or env var name")
    p_sign.add_argument("--out", help="Optional output file for base64 signature")

    p_ver = sub.add_parser("verify", help="Verify a file signature")
    p_ver.add_argument("--file", required=True)
    p_ver.add_argument("--public-key", required=True, help="32-byte public key in base64 or hex")
    p_ver.add_argument("--sig", required=True, help="Base64 signature string or path to .sig file")

    sub.add_parser("self-test", help="Run RFC 8032 test vectors")

    args = parser.parse_args()
    if args.cmd == "self-test":
        self_test()
    elif args.cmd == "keygen":
        seed = secrets.token_bytes(32)
        pk = public_key_from_seed(seed)
        payload = {
            "key_id": args.key_id,
            "private_key_b64": base64.b64encode(seed).decode("ascii"),
            "public_key_b64": base64.b64encode(pk).decode("ascii"),
            "keyring_json": json.dumps({args.key_id: base64.b64encode(pk).decode("ascii")}, separators=(",", ":")),
        }
        print(json.dumps(payload, indent=2))
    elif args.cmd == "sign":
        raw_key = os.environ.get(args.private_key, args.private_key)
        seed = parse_key_bytes(raw_key)
        data = open(args.file, "rb").read()
        sig_b64 = base64.b64encode(sign(seed, data)).decode("ascii")
        if args.out:
            open(args.out, "w", encoding="utf-8", newline="\n").write(sig_b64 + "\n")
        else:
            print(sig_b64)
    elif args.cmd == "verify":
        pk = parse_key_bytes(args.public_key)
        data = open(args.file, "rb").read()
        sig_raw = open(args.sig, "r", encoding="utf-8").read().strip() if os.path.exists(args.sig) else args.sig.strip()
        sig = base64.b64decode(sig_raw)
        ok = verify(pk, data, sig)
        print("VALID" if ok else "INVALID")
        sys.exit(0 if ok else 1)


if __name__ == "__main__":
    main()

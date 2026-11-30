package org.telegram.messenger.balalgram.updates;

import android.text.TextUtils;
import android.util.Base64;

import org.json.JSONObject;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * Pure Java 8 RFC 8032 Ed25519 signature verifier for BalalGram update manifests.
 */
public final class Ed25519Verifier {

    private static final BigInteger P = BigInteger.ONE.shiftLeft(255).subtract(BigInteger.valueOf(19));
    private static final BigInteger L = BigInteger.ONE.shiftLeft(252).add(new BigInteger("27742317777372353535851937790883648493"));
    private static final BigInteger D = BigInteger.valueOf(-121665).multiply(BigInteger.valueOf(121666).modInverse(P)).mod(P);
    private static final BigInteger TWO = BigInteger.valueOf(2);
    private static final BigInteger I = TWO.modPow(P.subtract(BigInteger.ONE).divide(BigInteger.valueOf(4)), P);
    private static final BigInteger BY = BigInteger.valueOf(4).multiply(BigInteger.valueOf(5).modInverse(P)).mod(P);
    private static final BigInteger BX = recoverX(BY);
    private static final Point BASE = new Point(BX, BY, BigInteger.ONE, BX.multiply(BY).mod(P));
    private static final Point IDENTITY = new Point(BigInteger.ZERO, BigInteger.ONE, BigInteger.ONE, BigInteger.ZERO);

    private Ed25519Verifier() {
    }

    private static final class Point {
        final BigInteger x;
        final BigInteger y;
        final BigInteger z;
        final BigInteger t;

        Point(BigInteger x, BigInteger y, BigInteger z, BigInteger t) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.t = t;
        }
    }

    private static BigInteger recoverX(BigInteger y) {
        BigInteger y2 = y.multiply(y).mod(P);
        BigInteger xx = y2.subtract(BigInteger.ONE).multiply(D.multiply(y2).add(BigInteger.ONE).modInverse(P)).mod(P);
        BigInteger x = xx.modPow(P.add(BigInteger.valueOf(3)).divide(BigInteger.valueOf(8)), P);
        if (!x.multiply(x).subtract(xx).mod(P).equals(BigInteger.ZERO)) {
            x = x.multiply(I).mod(P);
        }
        if (x.testBit(0)) {
            x = P.subtract(x);
        }
        return x;
    }

    private static Point decodePoint(byte[] encoded) {
        if (encoded == null || encoded.length != 32) {
            return null;
        }
        byte[] copy = Arrays.copyOf(encoded, 32);
        int xSign = (copy[31] >> 7) & 1;
        copy[31] &= 0x7F;
        BigInteger y = fromLittleEndian(copy);
        if (y.compareTo(P) >= 0) {
            return null;
        }
        BigInteger y2 = y.multiply(y).mod(P);
        BigInteger u = y2.subtract(BigInteger.ONE).mod(P);
        BigInteger v = D.multiply(y2).add(BigInteger.ONE).mod(P);
        BigInteger v3 = v.multiply(v).mod(P).multiply(v).mod(P);
        BigInteger v7 = v3.multiply(v3).mod(P).multiply(v).mod(P);
        BigInteger uv7 = u.multiply(v7).mod(P);
        BigInteger exp = P.subtract(BigInteger.valueOf(5)).divide(BigInteger.valueOf(8));
        BigInteger x = u.multiply(v3).mod(P).multiply(uv7.modPow(exp, P)).mod(P);
        BigInteger vx2 = v.multiply(x).mod(P).multiply(x).mod(P);
        if (!vx2.equals(u)) {
            if (vx2.equals(u.negate().mod(P))) {
                x = x.multiply(I).mod(P);
            } else {
                return null;
            }
        }
        if (x.equals(BigInteger.ZERO) && xSign == 1) {
            return null;
        }
        if ((x.testBit(0) ? 1 : 0) != xSign) {
            x = P.subtract(x);
        }
        return new Point(x, y, BigInteger.ONE, x.multiply(y).mod(P));
    }

    private static Point add(Point p1, Point p2) {
        BigInteger a = p1.y.subtract(p1.x).multiply(p2.y.subtract(p2.x)).mod(P);
        BigInteger b = p1.y.add(p1.x).multiply(p2.y.add(p2.x)).mod(P);
        BigInteger c = p1.t.multiply(TWO).multiply(D).multiply(p2.t).mod(P);
        BigInteger dd = p1.z.multiply(TWO).multiply(p2.z).mod(P);
        BigInteger e = b.subtract(a).mod(P);
        BigInteger f = dd.subtract(c).mod(P);
        BigInteger g = dd.add(c).mod(P);
        BigInteger h = b.add(a).mod(P);
        return new Point(
                e.multiply(f).mod(P),
                g.multiply(h).mod(P),
                f.multiply(g).mod(P),
                e.multiply(h).mod(P)
        );
    }

    private static Point doublePoint(Point pt) {
        BigInteger a = pt.x.multiply(pt.x).mod(P);
        BigInteger b = pt.y.multiply(pt.y).mod(P);
        BigInteger c = TWO.multiply(pt.z).multiply(pt.z).mod(P);
        BigInteger dd = a.negate().mod(P);
        BigInteger sum = pt.x.add(pt.y);
        BigInteger e = sum.multiply(sum).subtract(a).subtract(b).mod(P);
        BigInteger g = dd.add(b).mod(P);
        BigInteger f = g.subtract(c).mod(P);
        BigInteger h = dd.subtract(b).mod(P);
        return new Point(
                e.multiply(f).mod(P),
                g.multiply(h).mod(P),
                f.multiply(g).mod(P),
                e.multiply(h).mod(P)
        );
    }

    private static Point scalarMult(Point pt, BigInteger scalar) {
        Point res = IDENTITY;
        Point cur = pt;
        int bitLen = scalar.bitLength();
        for (int i = 0; i < bitLen; i++) {
            if (scalar.testBit(i)) {
                res = add(res, cur);
            }
            cur = doublePoint(cur);
        }
        return res;
    }

    private static byte[] encodePoint(Point pt) {
        BigInteger zi = pt.z.modInverse(P);
        BigInteger x = pt.x.multiply(zi).mod(P);
        BigInteger y = pt.y.multiply(zi).mod(P);
        byte[] out = toLittleEndian32(y);
        if (x.testBit(0)) {
            out[31] |= (byte) 0x80;
        }
        return out;
    }

    private static BigInteger fromLittleEndian(byte[] bytes) {
        byte[] be = new byte[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            be[bytes.length - 1 - i] = bytes[i];
        }
        return new BigInteger(1, be);
    }

    private static byte[] toLittleEndian32(BigInteger value) {
        byte[] be = value.toByteArray();
        byte[] le = new byte[32];
        for (int i = 0; i < 32; i++) {
            int beIdx = be.length - 1 - i;
            le[i] = beIdx >= 0 ? be[beIdx] : 0;
        }
        return le;
    }

    private static BigInteger sha512ModL(byte[] rBytes, byte[] pkBytes, byte[] message) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            md.update(rBytes);
            md.update(pkBytes);
            md.update(message);
            return fromLittleEndian(md.digest()).mod(L);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-512 unavailable", e);
        }
    }

    public static boolean verify(byte[] publicKey, byte[] message, byte[] signature) {
        if (publicKey == null || message == null || signature == null) {
            return false;
        }
        if (publicKey.length != 32 || signature.length != 64) {
            return false;
        }
        Point aPoint = decodePoint(publicKey);
        byte[] rBytes = Arrays.copyOfRange(signature, 0, 32);
        Point rPoint = decodePoint(rBytes);
        if (aPoint == null || rPoint == null) {
            return false;
        }
        BigInteger s = fromLittleEndian(Arrays.copyOfRange(signature, 32, 64));
        if (s.compareTo(L) >= 0) {
            return false;
        }
        BigInteger h = sha512ModL(rBytes, publicKey, message);
        byte[] left = encodePoint(scalarMult(BASE, s));
        byte[] right = encodePoint(add(rPoint, scalarMult(aPoint, h)));
        return Arrays.equals(left, right);
    }

    public static boolean verifyFromKeyring(String keyringJson, String keyId, byte[] message, String sigBase64) {
        if (TextUtils.isEmpty(keyringJson) || TextUtils.isEmpty(keyId) || TextUtils.isEmpty(sigBase64) || message == null) {
            return false;
        }
        try {
            JSONObject obj = new JSONObject(keyringJson);
            String pkRaw = obj.optString(keyId, "");
            if (TextUtils.isEmpty(pkRaw)) {
                return false;
            }
            byte[] pk = parseKey(pkRaw);
            byte[] sig = Base64.decode(sigBase64.trim(), Base64.DEFAULT);
            return verify(pk, message, sig);
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean hasAnyKey(String keyringJson) {
        if (TextUtils.isEmpty(keyringJson)) {
            return false;
        }
        try {
            JSONObject obj = new JSONObject(keyringJson);
            return obj.length() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    public static byte[] parseKey(String raw) {
        String trimmed = raw != null ? raw.trim() : "";
        if (trimmed.length() == 64 && trimmed.matches("[0-9a-fA-F]{64}")) {
            byte[] out = new byte[32];
            for (int i = 0; i < 32; i++) {
                out[i] = (byte) Integer.parseInt(trimmed.substring(i * 2, i * 2 + 2), 16);
            }
            return out;
        }
        return Base64.decode(trimmed, Base64.DEFAULT);
    }
}

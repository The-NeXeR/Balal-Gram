package android.util;

public final class Base64 {
    public static final int DEFAULT = 0;

    public static byte[] decode(String str, int flags) {
        String clean = str.replaceAll("\\s+", "");
        return java.util.Base64.getDecoder().decode(clean);
    }

    public static String encodeToString(byte[] input, int flags) {
        return java.util.Base64.getEncoder().encodeToString(input);
    }
}

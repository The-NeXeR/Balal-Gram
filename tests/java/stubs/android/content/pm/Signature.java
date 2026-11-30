package android.content.pm;

import java.util.Arrays;

public class Signature {
    private final byte[] bytes;
    public Signature(byte[] bytes) { this.bytes = bytes; }
    public byte[] toByteArray() { return Arrays.copyOf(bytes, bytes.length); }
}

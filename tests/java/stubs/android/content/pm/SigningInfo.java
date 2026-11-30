package android.content.pm;

public class SigningInfo {
    private final Signature[] signers;
    public SigningInfo(Signature[] signers) { this.signers = signers; }
    public boolean hasMultipleSigners() { return signers != null && signers.length > 1; }
    public Signature[] getApkContentsSigners() { return signers; }
    public Signature[] getSigningCertificateHistory() { return signers; }
}

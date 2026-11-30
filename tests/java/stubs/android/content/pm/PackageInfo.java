package android.content.pm;

public class PackageInfo {
    public String packageName;
    public int versionCode;
    public String versionName;
    public ApplicationInfo applicationInfo = new ApplicationInfo();
    public Signature[] signatures;
    public SigningInfo signingInfo;

    public long getLongVersionCode() { return versionCode; }
}

package android.content;

import android.content.pm.PackageManager;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class Context {
    public static final int MODE_PRIVATE = 0;
    private final Map<String, SharedPreferences> prefsMap = new HashMap<>();
    private final String packageName;
    private final File filesDir;

    public Context() {
        this("com.balalgram.messenger", new File(System.getProperty("java.io.tmpdir"), "balal_test_files"));
    }

    public Context(String packageName, File filesDir) {
        this.packageName = packageName;
        this.filesDir = filesDir;
    }

    public Context getApplicationContext() { return this; }
    public String getPackageName() { return packageName; }
    public File getFilesDir() { return filesDir; }
    public PackageManager getPackageManager() { return new PackageManager(); }
    public void startActivity(Intent intent) {}
    public SharedPreferences getSharedPreferences(String name, int mode) {
        return prefsMap.computeIfAbsent(name, k -> new SharedPreferences.InMemorySharedPreferences());
    }
}

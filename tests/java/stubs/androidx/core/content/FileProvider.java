package androidx.core.content;

import android.content.Context;
import android.net.Uri;
import java.io.File;

public class FileProvider {
    public static Uri getUriForFile(Context ctx, String authority, File file) {
        return Uri.parse("content://" + authority + "/" + file.getName());
    }
}

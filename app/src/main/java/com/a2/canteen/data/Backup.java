package com.a2.canteen.data;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/** نسخة احتياطية من قاعدة البيانات إلى مجلد التنزيلات. */
public final class Backup {

    public static final String FILE_NAME = "canteen_v2.db";

    private Backup() {}

    /** بيرجع مسار النسخة أو null لو فشلت. */
    public static String exportToDownloads(Context c, Store store) {
        InputStream in = null;
        OutputStream out = null;
        try {
            store.checkpoint();
            File db = new File(store.dbPath());
            if (!db.exists()) return null;

            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues v = new ContentValues();
                v.put(MediaStore.Downloads.DISPLAY_NAME, FILE_NAME);
                v.put(MediaStore.Downloads.MIME_TYPE, "application/octet-stream");
                Uri uri = c.getContentResolver()
                        .insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (uri == null) return null;
                out = c.getContentResolver().openOutputStream(uri, "wt");
            } else {
                File dir = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS);
                if (!dir.exists()) dir.mkdirs();
                out = new FileOutputStream(new File(dir, FILE_NAME));
            }
            if (out == null) return null;
            in = new FileInputStream(db);
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            out.flush();
            return "Download/" + FILE_NAME;
        } catch (Exception e) {
            return null;
        } finally {
            try {
                if (in != null) in.close();
            } catch (Exception ignored) {
            }
            try {
                if (out != null) out.close();
            } catch (Exception ignored) {
            }
        }
    }
}

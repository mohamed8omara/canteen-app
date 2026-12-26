package com.a2.alkanten.data;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/** نسخة احتياطية من قاعدة البيانات واستعادتها. */
public final class Backup {

    private Backup() {}

    /** ينسخ ملف القاعدة لمكان اختاره المستخدم. */
    public static boolean export(Context c, Store store, Uri target) {
        try {
            Cursor cur = store.db().rawQuery("PRAGMA wal_checkpoint(FULL)", null);
            if (cur != null) cur.close();
            File db = new File(store.dbPath());
            InputStream in = new FileInputStream(db);
            OutputStream out = c.getContentResolver().openOutputStream(target, "wt");
            if (out == null) {
                in.close();
                return false;
            }
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            in.close();
            out.flush();
            out.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** يستبدل قاعدة البيانات الحالية بالملف المختار. */
    public static boolean restore(Context c, Store store, Uri source) {
        try {
            File db = new File(store.dbPath());
            String path = db.getAbsolutePath();
            store.close();
            InputStream in = c.getContentResolver().openInputStream(source);
            if (in == null) return false;
            OutputStream out = new FileOutputStream(path);
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            in.close();
            out.flush();
            out.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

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

    /** ينسخ ملف القاعدة لمكان اختاره المستخدم. null يعني نجحت. */
    public static String export(Context c, Store store, Uri target) {
        InputStream in = null;
        OutputStream out = null;
        try {
            Cursor cur = store.db().rawQuery("PRAGMA wal_checkpoint(FULL)", null);
            if (cur != null) cur.close();
            File db = new File(store.dbPath());
            if (!db.exists() || db.length() == 0) return "ملف البيانات مش موجود.";
            in = new FileInputStream(db);
            out = c.getContentResolver().openOutputStream(target, "wt");
            if (out == null) return "مش قادر أكتب الملف في المكان ده.";
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            out.flush();
            return null;
        } catch (Exception e) {
            return "النسخة ما اتحفظتش: " + e.getMessage();
        } finally {
            try { if (in != null) in.close(); } catch (Exception ignored) {}
            try { if (out != null) out.close(); } catch (Exception ignored) {}
        }
    }

    /**
     * يستبدل قاعدة البيانات الحالية بالملف المختار.
     * null يعني نجحت. بيتأكد إن الملف قاعدة SQLite سليمة قبل ما يلمس البيانات الحالية،
     * وبيمسح ملفات -wal و -shm القديمة (من غيرهم القاعدة بتتقري ناقصة أو بايظة).
     */
    public static String restore(Context c, Store store, Uri source) {
        File tmp = new File(c.getCacheDir(), "restore_check.db");
        try {
            InputStream in = c.getContentResolver().openInputStream(source);
            if (in == null) return "مش قادر أفتح الملف.";
            OutputStream out = new FileOutputStream(tmp);
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            in.close();
            out.flush();
            out.close();
        } catch (Exception e) {
            return "مش قادر أقرا الملف: " + e.getMessage();
        }

        String check = check(tmp);
        if (check != null) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return check;
        }

        String path = new File(store.dbPath()).getAbsolutePath();
        store.close();
        deleteSideFiles(path);
        try {
            FileInputStream in = new FileInputStream(tmp);
            FileOutputStream out = new FileOutputStream(path);
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            in.close();
            out.flush();
            out.close();
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            return null;
        } catch (Exception e) {
            return "الاستعادة وقفت: " + e.getMessage();
        }
    }

    /** بيتأكد إن الملف قاعدة SQLite وفيها جداول التطبيق. */
    private static String check(File file) {
        if (!file.exists() || file.length() < 100) return "الملف فاضي أو مش قاعدة بيانات.";
        byte[] head = new byte[16];
        try {
            FileInputStream in = new FileInputStream(file);
            int n = in.read(head);
            in.close();
            if (n < 16) return "الملف مش قاعدة بيانات.";
        } catch (Exception e) {
            return "مش قادر أقرا الملف.";
        }
        String sig = new String(head);
        if (!sig.startsWith("SQLite format 3")) return "الملف ده مش نسخة احتياطية من الكانتين.";
        try {
            android.database.sqlite.SQLiteDatabase db =
                    android.database.sqlite.SQLiteDatabase.openDatabase(file.getAbsolutePath(), null,
                            android.database.sqlite.SQLiteDatabase.OPEN_READONLY);
            boolean ok = false;
            Cursor c = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name IN " +
                    "('items','sales','settings','closings')", null);
            try {
                int n = 0;
                while (c.moveToNext()) n++;
                ok = n >= 3;
            } finally {
                c.close();
            }
            if (!ok) {
                db.close();
                return "الملف مش نسخة احتياطية من الكانتين.";
            }
            // نسخة التطبيق القديم مفيهاش عمود method — استعادتها هنا بتكسر الشاشات.
            boolean hasMethod = false;
            Cursor cols = db.rawQuery("PRAGMA table_info(sales)", null);
            try {
                int idx = cols.getColumnIndex("name");
                while (cols.moveToNext()) {
                    if ("method".equals(cols.getString(idx))) hasMethod = true;
                }
            } finally {
                cols.close();
            }
            db.close();
            if (!hasMethod) {
                return "دي نسخة التطبيق القديم. استخدم «استيراد بيانات الكانتين القديم» بدل الاستعادة.";
            }
            return null;
        } catch (Exception e) {
            return "الملف تالف أو مش مقروء.";
        }
    }

    private static void deleteSideFiles(String path) {
        String[] extra = {"-wal", "-shm", "-journal"};
        for (String e : extra) {
            File f = new File(path + e);
            if (f.exists()) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
    }
}

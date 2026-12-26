package com.a2.alkanten.data;

import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * استيراد بيانات تطبيق الكانتين القديم (com.a2.canteen).
 * أندرويد بيمنع تطبيق يقرا ملفات تطبيق تاني، فالملف لازم ييجي من بره:
 * نسخة احتياطية (.db) المستخدم يختارها، أو نسخة محطوطة في مجلد التنزيلات.
 */
public final class OldImport {

    private OldImport() {}

    /** أماكن شائعة بيحط فيها المستخدم النسخة. */
    public static File findInDownloads() {
        String base = "/storage/emulated/0/Download/";
        for (String n : NAMES) {
            File f = new File(base + n);
            if (f.exists() && f.canRead()) return f;
        }
        return null;
    }

    private static final String[] NAMES = {"canteen_v2.db", "canteen.db", "alkanten-old.db", "canteen-backup.db"};

    /**
     * يدوّر على نسخة القديم في مجلد التنزيلات: الأول بالمسار العادي،
     * وبعدين من MediaStore (أندرويد ١١+ بيمنع المسارات المباشرة).
     */
    public static Uri findDownloadsUri(Context ctx) {
        File f = findInDownloads();
        if (f != null) return Uri.fromFile(f);
        if (Build.VERSION.SDK_INT < 29) return null;
        try {
            Uri collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI;
            String[] proj = {MediaStore.Downloads._ID, MediaStore.Downloads.DISPLAY_NAME};
            Cursor c = ctx.getContentResolver().query(collection, proj, null, null,
                    MediaStore.Downloads.DATE_ADDED + " DESC");
            if (c == null) return null;
            try {
                int idIdx = c.getColumnIndex(MediaStore.Downloads._ID);
                int nameIdx = c.getColumnIndex(MediaStore.Downloads.DISPLAY_NAME);
                while (c.moveToNext()) {
                    String name = c.getString(nameIdx);
                    if (name == null) continue;
                    for (String want : NAMES) {
                        if (want.equalsIgnoreCase(name.trim())) {
                            return ContentUris.withAppendedId(collection, c.getLong(idIdx));
                        }
                    }
                }
            } finally {
                c.close();
            }
        } catch (Exception ignored) {
            // ما فيش صلاحية أو ما فيش ملفات
        }
        return null;
    }

    public static String importFromUri(Context ctx, Store store, Uri uri) {
        return importFromUri(ctx, store, uri, true);
    }

    public static String importFromUri(Context ctx, Store store, Uri uri, boolean oldInvoicesPaid) {
        try {
            File tmp = new File(ctx.getCacheDir(), "old_canteen.db");
            InputStream in = ctx.getContentResolver().openInputStream(uri);
            if (in == null) return "مش قادر أفتح الملف.";
            FileOutputStream out = new FileOutputStream(tmp);
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            in.close();
            out.close();
            return importFromFile(store, tmp, oldInvoicesPaid);
        } catch (Exception e) {
            return "مش قادر أقرا الملف: " + e.getMessage();
        }
    }

    public static String importFromFile(Store store, File file) {
        return importFromFile(store, file, true);
    }

    /**
     * oldInvoicesPaid = الفواتير القديمة مدفوعة: مستحق الموردين يبدأ صفر،
     * وفلوس الفواتير بتتحسب خارجة من الخزنة وقتها (زي ما حصل فعلاً).
     */
    public static String importFromFile(Store store, File file, boolean oldInvoicesPaid) {
        SQLiteDatabase old = null;
        try {
            old = SQLiteDatabase.openDatabase(file.getAbsolutePath(), null,
                    SQLiteDatabase.OPEN_READONLY);
            Set<String> tables = tables(old);
            if (!tables.contains("items") || !tables.contains("sales")) {
                return "الملف ده مش نسخة من قاعدة الكانتين القديم.";
            }
            if (hasColumn(old, "sales", "method") || tables.contains("closings")) {
                return "الملف ده نسخة من التطبيق الجديد نفسه. لو عايز ترجّعه استخدم «استعادة نسخة».";
            }

            SQLiteDatabase d = store.db();
            d.beginTransaction();
            try {
                int items = 0;
                int customers = 0;
                int suppliers = 0;
                int sales = 0;
                int payments = 0;
                int purchases = 0;
                int expenses = 0;
                int vouchers = 0;

                Map<Long, Long> supplierIds = new HashMap<>();
                Cursor c = old.rawQuery("SELECT id,name,phone,note FROM suppliers", null);
                while (c.moveToNext()) {
                    ContentValues v = new ContentValues();
                    v.put("name", text(c, 1));
                    v.put("phone", text(c, 2));
                    v.put("note", text(c, 3));
                    long id = d.insert("suppliers", null, v);
                    supplierIds.put(c.getLong(0), id);
                    suppliers++;
                }
                c.close();

                Map<Long, Long> customerIds = new HashMap<>();
                c = old.rawQuery("SELECT id,name,phone,wallet,active FROM customers", null);
                while (c.moveToNext()) {
                    ContentValues v = new ContentValues();
                    v.put("name", text(c, 1));
                    v.put("phone", text(c, 2));
                    v.put("wallet", c.getInt(3));
                    v.put("active", c.getInt(4));
                    long id = d.insert("customers", null, v);
                    customerIds.put(c.getLong(0), id);
                    customers++;
                }
                c.close();

                Map<Long, Long> itemIds = new HashMap<>();
                c = old.rawQuery("SELECT id,name,cost,margin,price,stock,active FROM items", null);
                while (c.moveToNext()) {
                    String name = text(c, 1).trim();
                    long existing = existingItem(d, name);
                    ContentValues v = new ContentValues();
                    v.put("name", name);
                    v.put("cost", c.getLong(2));
                    v.put("margin", c.getLong(3));
                    v.put("price", c.getLong(4));
                    v.put("stock", c.getLong(5));
                    v.put("active", c.getInt(6));
                    if (existing != 0) {
                        d.update("items", v, "id=?", new String[]{String.valueOf(existing)});
                        itemIds.put(c.getLong(0), existing);
                    } else {
                        long id = d.insert("items", null, v);
                        itemIds.put(c.getLong(0), id);
                        items++;
                    }
                }
                c.close();

                c = old.rawQuery("SELECT id,customer_id,customer_name,at,total FROM sales", null);
                while (c.moveToNext()) {
                    long oldCustomer = c.getLong(1);
                    ContentValues v = new ContentValues();
                    Long mapped = customerIds.get(oldCustomer);
                    v.put("customer_id", mapped == null ? 0 : mapped);
                    v.put("customer_name", text(c, 2));
                    v.put("at", c.getLong(3));
                    v.put("total", c.getLong(4));
                    v.put("method", oldCustomer == 0 ? "cash" : "credit");
                    long id = d.insert("sales", null, v);
                    copySaleLines(old, d, c.getLong(0), id, itemIds);
                    sales++;
                }
                c.close();

                c = old.rawQuery("SELECT id,customer_id,at,amount,note FROM payments", null);
                while (c.moveToNext()) {
                    Long mapped = customerIds.get(c.getLong(1));
                    if (mapped == null) continue;
                    ContentValues v = new ContentValues();
                    v.put("customer_id", mapped);
                    v.put("at", c.getLong(2));
                    v.put("amount", c.getLong(3));
                    v.put("method", "cash");
                    v.put("note", text(c, 4));
                    d.insert("payments", null, v);
                    payments++;
                }
                c.close();

                long openingPaid = 0;
                c = old.rawQuery("SELECT id,supplier_id,supplier_name,at,total FROM purchases", null);
                while (c.moveToNext()) {
                    Long mapped = supplierIds.get(c.getLong(1));
                    ContentValues v = new ContentValues();
                    v.put("supplier_id", mapped == null ? 0 : mapped);
                    v.put("supplier_name", text(c, 2));
                    v.put("at", c.getLong(3));
                    long pTotal = c.getLong(4);
                    v.put("total", pTotal);
                    v.put("paid", oldInvoicesPaid ? pTotal : 0);
                    if (oldInvoicesPaid) openingPaid += pTotal;
                    v.put("method", "cash");
                    v.put("invoice_no", "");
                    long id = d.insert("purchases", null, v);
                    copyPurchaseLines(old, d, c.getLong(0), id, itemIds);
                    purchases++;
                }
                c.close();

                c = old.rawQuery("SELECT id,at,amount,note FROM expenses", null);
                while (c.moveToNext()) {
                    ContentValues v = new ContentValues();
                    v.put("at", c.getLong(1));
                    v.put("amount", c.getLong(2));
                    v.put("note", text(c, 3));
                    v.put("method", "cash");
                    d.insert("expenses", null, v);
                    expenses++;
                }
                c.close();

                c = old.rawQuery("SELECT id,at,amount,purpose,person FROM vouchers", null);
                while (c.moveToNext()) {
                    ContentValues v = new ContentValues();
                    v.put("at", c.getLong(1));
                    v.put("amount", c.getLong(2));
                    v.put("purpose", text(c, 3));
                    v.put("person", text(c, 4));
                    v.put("method", "cash");
                    d.insert("vouchers", null, v);
                    vouchers++;
                }
                c.close();

                // الفواتير القديمة مدفوعة = فلوس خرجت قبل ما التطبيق يبدأ يتتبع الخزنة،
                // فبنسجل رصيد افتتاحي بنفس القيمة عشان الدرج ما يبدأش سالب.
                if (openingPaid > 0) {
                    ContentValues ov = new ContentValues();
                    ov.put("at", System.currentTimeMillis());
                    ov.put("amount", openingPaid);
                    ov.put("method", "cash");
                    ov.put("note", "رصيد افتتاحي من بيانات القديم");
                    d.insert("opening", null, ov);
                }

                c = old.rawQuery("SELECT value FROM settings WHERE key='cycle_start_day'", null);
                if (c.moveToFirst()) {
                    ContentValues v = new ContentValues();
                    v.put("key", Store.KEY_CYCLE_START);
                    v.put("value", c.getString(0));
                    d.insertWithOnConflict("settings", null, v, SQLiteDatabase.CONFLICT_REPLACE);
                }
                c.close();

                d.setTransactionSuccessful();
                return "تم الاستيراد: " + items + " صنف، " + customers + " عميل، "
                        + suppliers + " مورد، " + sales + " بيعة، " + payments + " دفعة، "
                        + purchases + " فاتورة شراء، " + expenses + " مصروف، " + vouchers + " بون.";
            } finally {
                d.endTransaction();
            }
        } catch (Exception e) {
            return "الاستيراد وقف: " + e.getMessage();
        } finally {
            if (old != null) old.close();
        }
    }

    private static long existingItem(SQLiteDatabase d, String name) {
        Cursor c = d.rawQuery("SELECT id FROM items WHERE TRIM(name)=?", new String[]{name});
        try {
            return c.moveToFirst() ? c.getLong(0) : 0;
        } finally {
            c.close();
        }
    }

    private static void copySaleLines(SQLiteDatabase old, SQLiteDatabase d, long oldSale,
                                      long newSale, Map<Long, Long> itemIds) {
        Cursor c = old.rawQuery(
                "SELECT item_id,item_name,qty,unit_price,unit_cost FROM sale_lines WHERE sale_id=?",
                new String[]{String.valueOf(oldSale)});
        while (c.moveToNext()) {
            Long mapped = itemIds.get(c.getLong(0));
            ContentValues v = new ContentValues();
            v.put("sale_id", newSale);
            v.put("item_id", mapped == null ? 0 : mapped);
            v.put("item_name", text(c, 1));
            v.put("qty", c.getLong(2));
            v.put("unit_price", c.getLong(3));
            v.put("unit_cost", c.getLong(4));
            d.insert("sale_lines", null, v);
        }
        c.close();
    }

    private static void copyPurchaseLines(SQLiteDatabase old, SQLiteDatabase d, long oldPurchase,
                                          long newPurchase, Map<Long, Long> itemIds) {
        Cursor c = old.rawQuery(
                "SELECT item_id,item_name,qty,unit_cost,unit_margin,unit_price FROM purchase_lines WHERE purchase_id=?",
                new String[]{String.valueOf(oldPurchase)});
        while (c.moveToNext()) {
            Long mapped = itemIds.get(c.getLong(0));
            ContentValues v = new ContentValues();
            v.put("purchase_id", newPurchase);
            v.put("item_id", mapped == null ? 0 : mapped);
            v.put("item_name", text(c, 1));
            v.put("qty", c.getLong(2));
            v.put("unit_cost", c.getLong(3));
            v.put("unit_margin", c.getLong(4));
            v.put("unit_price", c.getLong(5));
            d.insert("purchase_lines", null, v);
        }
        c.close();
    }

    private static boolean hasColumn(SQLiteDatabase db, String table, String column) {
        Cursor c = db.rawQuery("PRAGMA table_info(" + table + ")", null);
        try {
            int idx = c.getColumnIndex("name");
            while (c.moveToNext()) {
                if (column.equals(c.getString(idx))) return true;
            }
        } finally {
            c.close();
        }
        return false;
    }

    private static Set<String> tables(SQLiteDatabase db) {
        Set<String> out = new HashSet<>();
        Cursor c = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null);
        while (c.moveToNext()) out.add(c.getString(0));
        c.close();
        return out;
    }

    private static String text(Cursor c, int index) {
        String v = c.getString(index);
        return v == null ? "" : v;
    }
}

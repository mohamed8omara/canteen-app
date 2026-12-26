package com.a2.alkanten.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** قاعدة البيانات. كل الفلوس بالقروش (أعداد صحيحة). */
public final class Db extends SQLiteOpenHelper {

    public static final String NAME = "alkanten.db";
    public static final int VERSION = 2;

    public Db(Context context) {
        super(context, NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE suppliers(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "phone TEXT NOT NULL DEFAULT ''," +
                "note TEXT NOT NULL DEFAULT '')");

        db.execSQL("CREATE TABLE customers(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "phone TEXT NOT NULL DEFAULT ''," +
                "wallet INTEGER NOT NULL DEFAULT 0," +
                "active INTEGER NOT NULL DEFAULT 1)");

        db.execSQL("CREATE TABLE items(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT NOT NULL," +
                "cost INTEGER NOT NULL DEFAULT 0," +
                "margin INTEGER NOT NULL DEFAULT 0," +
                "price INTEGER NOT NULL DEFAULT 0," +
                "stock INTEGER NOT NULL DEFAULT 0," +
                "active INTEGER NOT NULL DEFAULT 1)");

        db.execSQL("CREATE TABLE purchases(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "supplier_id INTEGER NOT NULL DEFAULT 0," +
                "supplier_name TEXT NOT NULL DEFAULT ''," +
                "at INTEGER NOT NULL," +
                "invoice_no TEXT NOT NULL DEFAULT ''," +
                "total INTEGER NOT NULL DEFAULT 0," +
                "paid INTEGER NOT NULL DEFAULT 0," +
                "method TEXT NOT NULL DEFAULT 'cash'," +
                "note TEXT NOT NULL DEFAULT '')");

        db.execSQL("CREATE TABLE purchase_lines(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "purchase_id INTEGER NOT NULL," +
                "item_id INTEGER NOT NULL," +
                "item_name TEXT NOT NULL DEFAULT ''," +
                "qty INTEGER NOT NULL," +
                "unit_cost INTEGER NOT NULL," +
                "unit_margin INTEGER NOT NULL," +
                "unit_price INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE sales(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "customer_id INTEGER NOT NULL DEFAULT 0," +
                "customer_name TEXT NOT NULL DEFAULT ''," +
                "at INTEGER NOT NULL," +
                "total INTEGER NOT NULL DEFAULT 0," +
                "method TEXT NOT NULL DEFAULT 'cash')");

        db.execSQL("CREATE TABLE sale_lines(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "sale_id INTEGER NOT NULL," +
                "item_id INTEGER NOT NULL," +
                "item_name TEXT NOT NULL DEFAULT ''," +
                "qty INTEGER NOT NULL," +
                "unit_price INTEGER NOT NULL," +
                "unit_cost INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE payments(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "customer_id INTEGER NOT NULL," +
                "at INTEGER NOT NULL," +
                "amount INTEGER NOT NULL," +
                "method TEXT NOT NULL DEFAULT 'cash'," +
                "note TEXT NOT NULL DEFAULT '')");

        db.execSQL("CREATE TABLE supplier_payments(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "supplier_id INTEGER NOT NULL," +
                "at INTEGER NOT NULL," +
                "amount INTEGER NOT NULL," +
                "method TEXT NOT NULL DEFAULT 'cash'," +
                "note TEXT NOT NULL DEFAULT '')");

        db.execSQL("CREATE TABLE expenses(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "at INTEGER NOT NULL," +
                "amount INTEGER NOT NULL," +
                "note TEXT NOT NULL DEFAULT ''," +
                "method TEXT NOT NULL DEFAULT 'cash')");

        db.execSQL("CREATE TABLE vouchers(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "at INTEGER NOT NULL," +
                "amount INTEGER NOT NULL," +
                "purpose TEXT NOT NULL DEFAULT ''," +
                "person TEXT NOT NULL DEFAULT ''," +
                "method TEXT NOT NULL DEFAULT 'cash')");

        db.execSQL("CREATE TABLE closings(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "at INTEGER NOT NULL," +
                "day_start INTEGER NOT NULL," +
                "day_end INTEGER NOT NULL," +
                "cash_sales INTEGER NOT NULL DEFAULT 0," +
                "wallet_sales INTEGER NOT NULL DEFAULT 0," +
                "credit_sales INTEGER NOT NULL DEFAULT 0," +
                "total_sales INTEGER NOT NULL DEFAULT 0," +
                "profit INTEGER NOT NULL DEFAULT 0," +
                "expenses INTEGER NOT NULL DEFAULT 0," +
                "vouchers INTEGER NOT NULL DEFAULT 0," +
                "cash_balance INTEGER NOT NULL DEFAULT 0," +
                "wallet_balance INTEGER NOT NULL DEFAULT 0," +
                "note TEXT NOT NULL DEFAULT '')");

        db.execSQL("CREATE TABLE settings(key TEXT PRIMARY KEY, value TEXT NOT NULL)");

        // رصيد افتتاحي: بيستخدم عند استيراد بيانات القديم عشان الدرج ما يبدأش سالب.
        createOpening(db);

        db.execSQL("CREATE TABLE purchase_images(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "purchase_id INTEGER NOT NULL," +
                "path TEXT NOT NULL," +
                "at INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE voucher_images(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "voucher_id INTEGER NOT NULL," +
                "path TEXT NOT NULL," +
                "at INTEGER NOT NULL)");

        db.execSQL("CREATE INDEX idx_sales_at ON sales(at)");
        db.execSQL("CREATE INDEX idx_sales_customer ON sales(customer_id)");
        db.execSQL("CREATE INDEX idx_sale_lines_sale ON sale_lines(sale_id)");
        db.execSQL("CREATE INDEX idx_payments_customer ON payments(customer_id)");
        db.execSQL("CREATE INDEX idx_payments_at ON payments(at)");
        db.execSQL("CREATE INDEX idx_supplier_payments_supplier ON supplier_payments(supplier_id)");
        db.execSQL("CREATE INDEX idx_expenses_at ON expenses(at)");
        db.execSQL("CREATE INDEX idx_vouchers_at ON vouchers(at)");
        db.execSQL("CREATE INDEX idx_purchases_at ON purchases(at)");
        db.execSQL("CREATE INDEX idx_purchase_lines_purchase ON purchase_lines(purchase_id)");
        db.execSQL("CREATE INDEX idx_purchase_images_purchase ON purchase_images(purchase_id)");
        db.execSQL("CREATE INDEX idx_voucher_images_voucher ON voucher_images(voucher_id)");
        db.execSQL("CREATE INDEX idx_closings_day ON closings(day_start)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 2: جدول الرصيد الافتتاحي (بيتحتاج عند استيراد بيانات القديم).
        createOpening(db);
    }

    private void createOpening(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS opening(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "at INTEGER NOT NULL," +
                "amount INTEGER NOT NULL," +
                "method TEXT NOT NULL DEFAULT 'cash'," +
                "note TEXT NOT NULL DEFAULT '')");
    }
}

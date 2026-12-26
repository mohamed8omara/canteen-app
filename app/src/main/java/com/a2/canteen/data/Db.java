package com.a2.canteen.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** SQLite schema. All money columns are piastres (integers). */
public final class Db extends SQLiteOpenHelper {

    // 1.0.0 used "canteen.db" with a different schema (items/sales/expenses only).
    // A new file means the update never trips over the old tables.
    public static final String NAME = "canteen_v2.db";
    public static final int VERSION = 1;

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
                "total INTEGER NOT NULL DEFAULT 0)");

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
                "total INTEGER NOT NULL DEFAULT 0)");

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
                "note TEXT NOT NULL DEFAULT '')");

        db.execSQL("CREATE TABLE expenses(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "at INTEGER NOT NULL," +
                "amount INTEGER NOT NULL," +
                "note TEXT NOT NULL DEFAULT '')");

        db.execSQL("CREATE TABLE vouchers(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "at INTEGER NOT NULL," +
                "amount INTEGER NOT NULL," +
                "purpose TEXT NOT NULL DEFAULT ''," +
                "person TEXT NOT NULL DEFAULT '')");

        db.execSQL("CREATE TABLE settings(key TEXT PRIMARY KEY, value TEXT NOT NULL)");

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
        db.execSQL("CREATE INDEX idx_expenses_at ON expenses(at)");
        db.execSQL("CREATE INDEX idx_vouchers_at ON vouchers(at)");
        db.execSQL("CREATE INDEX idx_purchase_lines_purchase ON purchase_lines(purchase_id)");
        db.execSQL("CREATE INDEX idx_purchase_images_purchase ON purchase_images(purchase_id)");
        db.execSQL("CREATE INDEX idx_voucher_images_voucher ON voucher_images(voucher_id)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 1.1.0 is the first release with this schema.
    }
}

package com.a2.canteen.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.a2.canteen.core.Expense;
import com.a2.canteen.core.Item;
import com.a2.canteen.core.Sale;

import java.util.ArrayList;
import java.util.List;

/** Local SQLite storage. Money is stored in piastres, times as epoch millis. */
public class Db extends SQLiteOpenHelper {

    private static final String NAME = "canteen.db";
    private static final int VERSION = 1;

    public Db(Context context) {
        super(context.getApplicationContext(), NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE items ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT NOT NULL,"
                + "price INTEGER NOT NULL,"
                + "active INTEGER NOT NULL DEFAULT 1,"
                + "created_at INTEGER NOT NULL,"
                + "sort_order INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE sales ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "item_id INTEGER NOT NULL,"
                + "item_name TEXT NOT NULL,"
                + "qty INTEGER NOT NULL,"
                + "unit_price INTEGER NOT NULL,"
                + "total INTEGER NOT NULL,"
                + "ts INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE expenses ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "amount INTEGER NOT NULL,"
                + "note TEXT,"
                + "ts INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX idx_sales_ts ON sales(ts)");
        db.execSQL("CREATE INDEX idx_expenses_ts ON expenses(ts)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // v1 has no migrations yet; later versions add them here.
    }

    // ---- items ----

    public List<Item> items() {
        List<Item> out = new ArrayList<>();
        Cursor c = getReadableDatabase().query("items",
                new String[]{"id", "name", "price", "active", "created_at", "sort_order"},
                "active = 1", null, null, null, "sort_order ASC, name ASC");
        try {
            while (c.moveToNext()) {
                out.add(new Item(c.getLong(0), c.getString(1), c.getLong(2), c.getInt(3) == 1, c.getLong(4), c.getInt(5)));
            }
        } finally {
            c.close();
        }
        return out;
    }

    public Item item(long id) {
        Cursor c = getReadableDatabase().query("items",
                new String[]{"id", "name", "price", "active", "created_at", "sort_order"},
                "id = ?", new String[]{Long.toString(id)}, null, null, null);
        try {
            if (c.moveToNext()) {
                return new Item(c.getLong(0), c.getString(1), c.getLong(2), c.getInt(3) == 1, c.getLong(4), c.getInt(5));
            }
        } finally {
            c.close();
        }
        return null;
    }

    public long addItem(String name, long price, long now) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("price", price);
        v.put("active", 1);
        v.put("created_at", now);
        v.put("sort_order", nextSortOrder());
        return getWritableDatabase().insert("items", null, v);
    }

    public void updateItem(long id, String name, long price) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("price", price);
        getWritableDatabase().update("items", v, "id = ?", new String[]{Long.toString(id)});
    }

    /** Items are retired, not erased, so old sales keep their item id. */
    public void deleteItem(long id) {
        ContentValues v = new ContentValues();
        v.put("active", 0);
        getWritableDatabase().update("items", v, "id = ?", new String[]{Long.toString(id)});
    }

    private int nextSortOrder() {
        Cursor c = getReadableDatabase().rawQuery("SELECT COALESCE(MAX(sort_order), 0) + 1 FROM items", null);
        try {
            return c.moveToFirst() ? c.getInt(0) : 1;
        } finally {
            c.close();
        }
    }

    // ---- sales ----

    public long addSale(long itemId, String itemName, int qty, long unitPrice, long ts) {
        ContentValues v = new ContentValues();
        v.put("item_id", itemId);
        v.put("item_name", itemName);
        v.put("qty", qty);
        v.put("unit_price", unitPrice);
        v.put("total", Sale.totalFor(qty, unitPrice));
        v.put("ts", ts);
        return getWritableDatabase().insert("sales", null, v);
    }

    public void deleteSale(long id) {
        getWritableDatabase().delete("sales", "id = ?", new String[]{Long.toString(id)});
    }

    public List<Sale> salesBetween(long from, long to, Long itemFilter) {
        List<Sale> out = new ArrayList<>();
        String where = "ts >= ? AND ts <= ?";
        List<String> args = new ArrayList<>();
        args.add(Long.toString(from));
        args.add(Long.toString(to));
        if (itemFilter != null && itemFilter != 0L) {
            where += " AND item_id = ?";
            args.add(Long.toString(itemFilter));
        }
        Cursor c = getReadableDatabase().query("sales",
                new String[]{"id", "item_id", "item_name", "qty", "unit_price", "total", "ts"},
                where, args.toArray(new String[0]), null, null, "ts DESC");
        try {
            while (c.moveToNext()) {
                out.add(new Sale(c.getLong(0), c.getLong(1), c.getString(2), c.getInt(3), c.getLong(4), c.getLong(5), c.getLong(6)));
            }
        } finally {
            c.close();
        }
        return out;
    }

    // ---- expenses ----

    public long addExpense(long amount, String note, long ts) {
        ContentValues v = new ContentValues();
        v.put("amount", amount);
        v.put("note", note == null ? "" : note);
        v.put("ts", ts);
        return getWritableDatabase().insert("expenses", null, v);
    }

    public void deleteExpense(long id) {
        getWritableDatabase().delete("expenses", "id = ?", new String[]{Long.toString(id)});
    }

    public List<Expense> expensesBetween(long from, long to) {
        List<Expense> out = new ArrayList<>();
        Cursor c = getReadableDatabase().query("expenses",
                new String[]{"id", "amount", "note", "ts"},
                "ts >= ? AND ts <= ?", new String[]{Long.toString(from), Long.toString(to)},
                null, null, "ts DESC");
        try {
            while (c.moveToNext()) {
                out.add(new Expense(c.getLong(0), c.getLong(1), c.getString(2), c.getLong(3)));
            }
        } finally {
            c.close();
        }
        return out;
    }
}

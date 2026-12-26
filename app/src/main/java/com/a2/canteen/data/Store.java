package com.a2.canteen.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.a2.canteen.core.Customer;
import com.a2.canteen.core.Expense;
import com.a2.canteen.core.Item;
import com.a2.canteen.core.ItemNames;
import com.a2.canteen.core.Ledger;
import com.a2.canteen.core.MoneyRules;
import com.a2.canteen.core.Payment;
import com.a2.canteen.core.Purchase;
import com.a2.canteen.core.PurchaseLine;
import com.a2.canteen.core.Sale;
import com.a2.canteen.core.SaleLine;
import com.a2.canteen.core.Supplier;
import com.a2.canteen.core.Voucher;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Every read and write the screens need, on top of SQLite. */
public final class Store {

    public static final String KEY_CYCLE_START = "cycle_start_day";
    public static final String KEY_FONT_SCALE = "font_scale";
    public static final String KEY_LAST_UPDATE_CHECK = "last_update_check";

    /** One row of the home screen's recent activity. */
    public static final class Activity {
        public static final int CASH_SALE = 0;
        public static final int CREDIT_SALE = 1;
        public static final int PAYMENT = 2;
        public static final int EXPENSE = 3;
        public static final int VOUCHER = 4;

        public long at;
        public int kind;
        public String name = "";
        public String note = "";
        public long amount;
    }

    private final Db helper;

    public Store(Context context) {
        this.helper = new Db(context.getApplicationContext());
    }

    /** مسار ملف القاعدة، للنسخ الاحتياطي. */
    public String dbPath() {
        return helper.getReadableDatabase().getPath();
    }

    /** يفضّي ال-WAL قبل نسخ الملف عشان النسخة تبقى كاملة. */
    public void checkpoint() {
        try {
            android.database.Cursor c = db().rawQuery("PRAGMA wal_checkpoint(FULL)", null);
            if (c != null) c.close();
        } catch (Exception ignored) {
        }
    }

    private SQLiteDatabase db() {
        return helper.getWritableDatabase();
    }

    // ---------------------------------------------------------------- settings

    public int getInt(String key, int def) {
        Cursor c = db().rawQuery("SELECT value FROM settings WHERE key=?", new String[]{key});
        try {
            if (c.moveToFirst()) {
                try {
                    return Integer.parseInt(c.getString(0));
                } catch (NumberFormatException e) {
                    return def;
                }
            }
        } finally {
            c.close();
        }
        return def;
    }

    public void setInt(String key, int value) {
        ContentValues v = new ContentValues();
        v.put("key", key);
        v.put("value", String.valueOf(value));
        db().insertWithOnConflict("settings", null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public float getFloat(String key, float def) {
        Cursor c = db().rawQuery("SELECT value FROM settings WHERE key=?", new String[]{key});
        try {
            if (c.moveToFirst()) {
                try {
                    return Float.parseFloat(c.getString(0));
                } catch (NumberFormatException e) {
                    return def;
                }
            }
        } finally {
            c.close();
        }
        return def;
    }

    public void setFloat(String key, float value) {
        ContentValues v = new ContentValues();
        v.put("key", key);
        v.put("value", String.valueOf(value));
        db().insertWithOnConflict("settings", null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public long getLong(String key, long def) {
        Cursor c = db().rawQuery("SELECT value FROM settings WHERE key=?", new String[]{key});
        try {
            if (c.moveToFirst()) {
                try {
                    return Long.parseLong(c.getString(0));
                } catch (NumberFormatException e) {
                    return def;
                }
            }
        } finally {
            c.close();
        }
        return def;
    }

    public void setLong(String key, long value) {
        ContentValues v = new ContentValues();
        v.put("key", key);
        v.put("value", String.valueOf(value));
        db().insertWithOnConflict("settings", null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public int cycleStartDay() {
        int day = getInt(KEY_CYCLE_START, 18);
        if (day < 1) day = 1;
        if (day > 31) day = 31;
        return day;
    }

    // --------------------------------------------------------------- suppliers

    public List<Supplier> suppliers() {
        List<Supplier> out = new ArrayList<>();
        Cursor c = db().rawQuery("SELECT id,name,phone,note FROM suppliers ORDER BY name", null);
        try {
            while (c.moveToNext()) {
                out.add(new Supplier(c.getLong(0), c.getString(1), c.getString(2), c.getString(3)));
            }
        } finally {
            c.close();
        }
        return out;
    }

    public long saveSupplier(Supplier s) {
        ContentValues v = new ContentValues();
        v.put("name", s.name);
        v.put("phone", s.phone);
        v.put("note", s.note);
        if (s.id == 0) {
            s.id = db().insert("suppliers", null, v);
            return s.id;
        }
        db().update("suppliers", v, "id=?", new String[]{String.valueOf(s.id)});
        return s.id;
    }

    public void deleteSupplier(long id) {
        db().delete("suppliers", "id=?", new String[]{String.valueOf(id)});
    }

    // ------------------------------------------------------------------- items

    public List<Item> items() {
        List<Item> out = new ArrayList<>();
        Cursor c = db().rawQuery(
                "SELECT id,name,cost,margin,price,stock,active FROM items WHERE active=1 ORDER BY name", null);
        try {
            while (c.moveToNext()) {
                out.add(new Item(c.getLong(0), c.getString(1), c.getLong(2), c.getLong(3),
                        c.getLong(4), c.getInt(5), c.getInt(6) == 1));
            }
        } finally {
            c.close();
        }
        return out;
    }

    public Item item(long id) {
        Cursor c = db().rawQuery(
                "SELECT id,name,cost,margin,price,stock,active FROM items WHERE id=?",
                new String[]{String.valueOf(id)});
        try {
            if (c.moveToFirst()) {
                return new Item(c.getLong(0), c.getString(1), c.getLong(2), c.getLong(3),
                        c.getLong(4), c.getInt(5), c.getInt(6) == 1);
            }
        } finally {
            c.close();
        }
        return null;
    }

    /**
     * أول صنف نشط بنفس الاسم (بعد تطبيع الاسم)، غير الصنف نفسه.
     * بيرجّع null لو مفيش — يعني الاسم متاح.
     */
    public Item itemWithSameName(String name, long exceptId) {
        return ItemNames.exact(items(), name, exceptId);
    }

    /** بيحفظ الصنف. بيرجّع -1 من غير ما يحفظ لو فيه صنف تاني بنفس الاسم. */
    public long saveItem(Item it) {
        if (itemWithSameName(it.name, it.id) != null) return -1;
        ContentValues v = new ContentValues();
        v.put("name", it.name);
        v.put("cost", it.cost);
        v.put("margin", it.margin);
        v.put("price", it.price);
        v.put("stock", it.stock);
        v.put("active", it.active ? 1 : 0);
        if (it.id == 0) {
            it.id = db().insert("items", null, v);
            return it.id;
        }
        db().update("items", v, "id=?", new String[]{String.valueOf(it.id)});
        return it.id;
    }

    public void archiveItem(long id) {
        ContentValues v = new ContentValues();
        v.put("active", 0);
        db().update("items", v, "id=?", new String[]{String.valueOf(id)});
    }

    // --------------------------------------------------------------- customers

    public List<Customer> customers() {
        List<Customer> out = new ArrayList<>();
        Cursor c = db().rawQuery(
                "SELECT id,name,phone,wallet,active FROM customers WHERE active=1 ORDER BY name", null);
        try {
            while (c.moveToNext()) {
                out.add(new Customer(c.getLong(0), c.getString(1), c.getString(2), c.getInt(3) == 1,
                        c.getInt(4) == 1));
            }
        } finally {
            c.close();
        }
        return out;
    }

    public Customer customer(long id) {
        Cursor c = db().rawQuery("SELECT id,name,phone,wallet,active FROM customers WHERE id=?",
                new String[]{String.valueOf(id)});
        try {
            if (c.moveToFirst()) {
                return new Customer(c.getLong(0), c.getString(1), c.getString(2), c.getInt(3) == 1,
                        c.getInt(4) == 1);
            }
        } finally {
            c.close();
        }
        return null;
    }

    public long saveCustomer(Customer cu) {
        ContentValues v = new ContentValues();
        v.put("name", cu.name);
        v.put("phone", cu.phone);
        v.put("wallet", cu.wallet ? 1 : 0);
        v.put("active", cu.active ? 1 : 0);
        if (cu.id == 0) {
            cu.id = db().insert("customers", null, v);
            return cu.id;
        }
        db().update("customers", v, "id=?", new String[]{String.valueOf(cu.id)});
        return cu.id;
    }

    public void archiveCustomer(long id) {
        ContentValues v = new ContentValues();
        v.put("active", 0);
        db().update("customers", v, "id=?", new String[]{String.valueOf(id)});
    }

    /** What the customer owes right now; negative means the shop owes them. */
    public long customerBalance(long customerId) {
        return customerOwed(customerId) - customerPaid(customerId);
    }

    public long customerOwed(long customerId) {
        return scalar("SELECT COALESCE(SUM(total),0) FROM sales WHERE customer_id=?",
                String.valueOf(customerId));
    }

    public long customerPaid(long customerId) {
        return scalar("SELECT COALESCE(SUM(amount),0) FROM payments WHERE customer_id=?",
                String.valueOf(customerId));
    }

    public long customerOwedBetween(long customerId, long from, long to) {
        return scalar("SELECT COALESCE(SUM(total),0) FROM sales WHERE customer_id=? AND at>=? AND at<=?",
                String.valueOf(customerId), String.valueOf(from), String.valueOf(to));
    }

    public long customerPaidBetween(long customerId, long from, long to) {
        return scalar("SELECT COALESCE(SUM(amount),0) FROM payments WHERE customer_id=? AND at>=? AND at<=?",
                String.valueOf(customerId), String.valueOf(from), String.valueOf(to));
    }

    public long totalOwed() {
        return scalar("SELECT COALESCE(SUM(total),0) FROM sales WHERE customer_id<>0", null)
                - scalar("SELECT COALESCE(SUM(amount),0) FROM payments", null);
    }

    // ------------------------------------------------------------------- sales

    public long recordSale(long customerId, String customerName, List<SaleLine> lines) {
        if (lines == null || lines.isEmpty()) return 0;
        long total = 0;
        for (SaleLine l : lines) total += l.total();

        // سؤال ١: البيع النقدي مسموح (customerId == 0) وبيتقبض في نفس اللحظة،
        // ومش بيتحسب على أي زبون.
        SQLiteDatabase d = db();
        d.beginTransaction();
        try {
            ContentValues sv = new ContentValues();
            sv.put("customer_id", customerId);
            sv.put("customer_name", customerName == null ? "" : customerName);
            sv.put("at", System.currentTimeMillis());
            sv.put("total", total);
            long saleId = d.insert("sales", null, sv);
            for (SaleLine l : lines) {
                ContentValues lv = new ContentValues();
                lv.put("sale_id", saleId);
                lv.put("item_id", l.itemId);
                lv.put("item_name", l.itemName);
                lv.put("qty", l.qty);
                lv.put("unit_price", l.unitPrice);
                lv.put("unit_cost", l.unitCost);
                d.insert("sale_lines", null, lv);
                d.execSQL("UPDATE items SET stock = MAX(0, stock - ?) WHERE id=?",
                        new Object[]{l.qty, l.itemId});
            }
            // سؤال ٢: الدفعة بتتخصم أوتوماتيك من اللي عليه، والزيادة رصيد له،
            // والرصيد بيتاكل لوحده من أول بيعة جاية — كله بيطلع من فرق
            // (مبيعات الزبون − دفعاته) في customerBalance، فمفيش خطوة زيادة هنا.
            d.setTransactionSuccessful();
            return saleId;
        } finally {
            d.endTransaction();
        }
    }

    public List<Sale> salesBetween(long from, long to) {
        List<Sale> out = new ArrayList<>();
        Map<Long, Sale> byId = new HashMap<>();
        Cursor c = db().rawQuery(
                "SELECT id,customer_id,customer_name,at,total FROM sales WHERE at>=? AND at<=? ORDER BY at DESC",
                new String[]{String.valueOf(from), String.valueOf(to)});
        try {
            while (c.moveToNext()) {
                Sale s = new Sale(c.getLong(0), c.getLong(1), c.getString(2), c.getLong(3), c.getLong(4));
                out.add(s);
                byId.put(s.id, s);
            }
        } finally {
            c.close();
        }
        if (out.isEmpty()) return out;
        Cursor l = db().rawQuery(
                "SELECT sale_id,item_id,item_name,qty,unit_price,unit_cost FROM sale_lines " +
                        "WHERE sale_id IN (SELECT id FROM sales WHERE at>=? AND at<=?) ORDER BY id",
                new String[]{String.valueOf(from), String.valueOf(to)});
        try {
            while (l.moveToNext()) {
                Sale s = byId.get(l.getLong(0));
                if (s != null) {
                    s.lines.add(new SaleLine(l.getLong(1), l.getString(2), l.getInt(3),
                            l.getLong(4), l.getLong(5)));
                }
            }
        } finally {
            l.close();
        }
        return out;
    }

    public List<Sale> salesOf(long customerId) {
        return salesBetween(Long.MIN_VALUE / 2, Long.MAX_VALUE / 2, customerId);
    }

    private List<Sale> salesBetween(long from, long to, long customerId) {
        List<Sale> out = new ArrayList<>();
        Map<Long, Sale> byId = new HashMap<>();
        Cursor c = db().rawQuery(
                "SELECT id,customer_id,customer_name,at,total FROM sales " +
                        "WHERE customer_id=? AND at>=? AND at<=? ORDER BY at DESC",
                new String[]{String.valueOf(customerId), String.valueOf(from), String.valueOf(to)});
        try {
            while (c.moveToNext()) {
                Sale s = new Sale(c.getLong(0), c.getLong(1), c.getString(2), c.getLong(3), c.getLong(4));
                out.add(s);
                byId.put(s.id, s);
            }
        } finally {
            c.close();
        }
        if (out.isEmpty()) return out;
        Cursor l = db().rawQuery(
                "SELECT sale_id,item_id,item_name,qty,unit_price,unit_cost FROM sale_lines " +
                        "WHERE sale_id IN (SELECT id FROM sales WHERE customer_id=? AND at>=? AND at<=?) ORDER BY id",
                new String[]{String.valueOf(customerId), String.valueOf(from), String.valueOf(to)});
        try {
            while (l.moveToNext()) {
                Sale s = byId.get(l.getLong(0));
                if (s != null) {
                    s.lines.add(new SaleLine(l.getLong(1), l.getString(2), l.getInt(3),
                            l.getLong(4), l.getLong(5)));
                }
            }
        } finally {
            l.close();
        }
        return out;
    }

    // ---------------------------------------------------------------- payments

    public long recordPayment(long customerId, long amount, String note) {
        ContentValues v = new ContentValues();
        v.put("customer_id", customerId);
        v.put("at", System.currentTimeMillis());
        v.put("amount", amount);
        v.put("note", note == null ? "" : note);
        return db().insert("payments", null, v);
    }

    public List<Payment> paymentsBetween(long from, long to) {
        return payments("SELECT id,customer_id,at,amount,note FROM payments WHERE at>=? AND at<=? ORDER BY at DESC",
                new String[]{String.valueOf(from), String.valueOf(to)});
    }

    public List<Payment> paymentsOf(long customerId) {
        return payments("SELECT id,customer_id,at,amount,note FROM payments WHERE customer_id=? ORDER BY at DESC",
                new String[]{String.valueOf(customerId)});
    }

    private List<Payment> payments(String sql, String[] args) {
        List<Payment> out = new ArrayList<>();
        Cursor c = db().rawQuery(sql, args);
        try {
            while (c.moveToNext()) {
                out.add(new Payment(c.getLong(0), c.getLong(1), c.getLong(2), c.getLong(3), c.getString(4)));
            }
        } finally {
            c.close();
        }
        return out;
    }

    // ------------------------------------------------------- expenses, vouchers

    public long recordExpense(long amount, String note) {
        ContentValues v = new ContentValues();
        v.put("at", System.currentTimeMillis());
        v.put("amount", amount);
        v.put("note", note == null ? "" : note);
        return db().insert("expenses", null, v);
    }

    public long recordVoucher(long amount, String purpose, String person) {
        // سؤال ٤: مبلغ البون يدوي من غير سقف؛ VOUCHER_MAX = 0 يعني مفيش حد أقصى.
        ContentValues v = new ContentValues();
        v.put("at", System.currentTimeMillis());
        v.put("amount", amount);
        v.put("purpose", purpose == null ? "" : purpose);
        v.put("person", person == null ? "" : person);
        return db().insert("vouchers", null, v);
    }

    public List<Expense> expensesBetween(long from, long to) {
        List<Expense> out = new ArrayList<>();
        Cursor c = db().rawQuery("SELECT id,at,amount,note FROM expenses WHERE at>=? AND at<=? ORDER BY at DESC",
                new String[]{String.valueOf(from), String.valueOf(to)});
        try {
            while (c.moveToNext()) {
                out.add(new Expense(c.getLong(0), c.getLong(1), c.getLong(2), c.getString(3)));
            }
        } finally {
            c.close();
        }
        return out;
    }

    public List<Voucher> vouchersBetween(long from, long to) {
        List<Voucher> out = new ArrayList<>();
        Map<Long, Voucher> byId = new HashMap<>();
        Cursor c = db().rawQuery(
                "SELECT id,at,amount,purpose,person FROM vouchers WHERE at>=? AND at<=? ORDER BY at DESC",
                new String[]{String.valueOf(from), String.valueOf(to)});
        try {
            while (c.moveToNext()) {
                Voucher v = new Voucher(c.getLong(0), c.getLong(1), c.getLong(2), c.getString(3), c.getString(4));
                out.add(v);
                byId.put(v.id, v);
            }
        } finally {
            c.close();
        }
        if (out.isEmpty()) return out;
        Cursor im = db().rawQuery(
                "SELECT voucher_id,path FROM voucher_images " +
                        "WHERE voucher_id IN (SELECT id FROM vouchers WHERE at>=? AND at<=?) ORDER BY id",
                new String[]{String.valueOf(from), String.valueOf(to)});
        try {
            while (im.moveToNext()) {
                Voucher v = byId.get(im.getLong(0));
                if (v != null) v.images.add(im.getString(1));
            }
        } finally {
            im.close();
        }
        return out;
    }

    // ---------------------------------------------------------------- purchase

    public long recordPurchase(long supplierId, String supplierName, List<PurchaseLine> lines) {
        if (lines == null || lines.isEmpty()) return 0;
        long total = 0;
        for (PurchaseLine l : lines) total += l.total();
        SQLiteDatabase d = db();
        d.beginTransaction();
        try {
            ContentValues pv = new ContentValues();
            pv.put("supplier_id", supplierId);
            pv.put("supplier_name", supplierName == null ? "" : supplierName);
            pv.put("at", System.currentTimeMillis());
            pv.put("total", total);
            long purchaseId = d.insert("purchases", null, pv);
            for (PurchaseLine l : lines) {
                ContentValues lv = new ContentValues();
                lv.put("purchase_id", purchaseId);
                lv.put("item_id", l.itemId);
                lv.put("item_name", l.itemName);
                lv.put("qty", l.qty);
                lv.put("unit_cost", l.unitCost);
                lv.put("unit_margin", l.unitMargin);
                lv.put("unit_price", l.unitPrice);
                d.insert("purchase_lines", null, lv);

                // سؤال ٣: «لو السعر اتغير يتحدث في كل حته» — فاتورة الشراء الجديدة
                // بتحدّث سعر الصنف كله، والحركات القديمة محتفظة بسعرها.
                if (MoneyRules.NEW_PURCHASE_UPDATES_ITEM_PRICE) {
                    d.execSQL("UPDATE items SET cost=?, margin=?, price=?, stock=stock+? WHERE id=?",
                            new Object[]{l.unitCost, l.unitMargin, l.unitPrice, l.qty, l.itemId});
                } else {
                    d.execSQL("UPDATE items SET stock=stock+? WHERE id=?", new Object[]{l.qty, l.itemId});
                }
            }
            d.setTransactionSuccessful();
            return purchaseId;
        } finally {
            d.endTransaction();
        }
    }

    public List<Purchase> purchasesBetween(long from, long to) {
        List<Purchase> out = new ArrayList<>();
        Map<Long, Purchase> byId = new HashMap<>();
        Cursor c = db().rawQuery(
                "SELECT id,supplier_id,supplier_name,at,total FROM purchases WHERE at>=? AND at<=? ORDER BY at DESC",
                new String[]{String.valueOf(from), String.valueOf(to)});
        try {
            while (c.moveToNext()) {
                Purchase p = new Purchase(c.getLong(0), c.getLong(1), c.getString(2), c.getLong(3), c.getLong(4));
                out.add(p);
                byId.put(p.id, p);
            }
        } finally {
            c.close();
        }
        if (out.isEmpty()) return out;
        Cursor im = db().rawQuery(
                "SELECT purchase_id,path FROM purchase_images " +
                        "WHERE purchase_id IN (SELECT id FROM purchases WHERE at>=? AND at<=?) ORDER BY id",
                new String[]{String.valueOf(from), String.valueOf(to)});
        try {
            while (im.moveToNext()) {
                Purchase p = byId.get(im.getLong(0));
                if (p != null) p.images.add(im.getString(1));
            }
        } finally {
            im.close();
        }
        Cursor l = db().rawQuery(
                "SELECT purchase_id,item_id,item_name,qty,unit_cost,unit_margin,unit_price FROM purchase_lines " +
                        "WHERE purchase_id IN (SELECT id FROM purchases WHERE at>=? AND at<=?) ORDER BY id",
                new String[]{String.valueOf(from), String.valueOf(to)});
        try {
            while (l.moveToNext()) {
                Purchase p = byId.get(l.getLong(0));
                if (p != null) {
                    p.lines.add(new PurchaseLine(l.getLong(1), l.getString(2), l.getInt(3),
                            l.getLong(4), l.getLong(5), l.getLong(6)));
                }
            }
        } finally {
            l.close();
        }
        return out;
    }

    // -------------------------------------------------------- purchase photos

    public long addPurchaseImage(long purchaseId, String path) {
        ContentValues v = new ContentValues();
        v.put("purchase_id", purchaseId);
        v.put("path", path);
        v.put("at", System.currentTimeMillis());
        return db().insert("purchase_images", null, v);
    }

    public List<String> purchaseImages(long purchaseId) {
        List<String> out = new ArrayList<>();
        Cursor c = db().rawQuery("SELECT path FROM purchase_images WHERE purchase_id=? ORDER BY id",
                new String[]{String.valueOf(purchaseId)});
        try {
            while (c.moveToNext()) out.add(c.getString(0));
        } finally {
            c.close();
        }
        return out;
    }

    public long addVoucherImage(long voucherId, String path) {
        ContentValues v = new ContentValues();
        v.put("voucher_id", voucherId);
        v.put("path", path);
        v.put("at", System.currentTimeMillis());
        return db().insert("voucher_images", null, v);
    }

    public List<String> voucherImages(long voucherId) {
        List<String> out = new ArrayList<>();
        Cursor c = db().rawQuery("SELECT path FROM voucher_images WHERE voucher_id=? ORDER BY id",
                new String[]{String.valueOf(voucherId)});
        try {
            while (c.moveToNext()) out.add(c.getString(0));
        } finally {
            c.close();
        }
        return out;
    }

    /** Removes the row; the caller deletes the file from disk. */
    public void removePurchaseImage(long purchaseId, String path) {
        db().delete("purchase_images", "purchase_id=? AND path=?",
                new String[]{String.valueOf(purchaseId), path});
    }

    // ----------------------------------------------------------------- summary

    public Ledger.Summary summary(long from, long to) {
        return Ledger.summarize(salesBetween(from, to), expensesBetween(from, to),
                vouchersBetween(from, to), paymentsBetween(from, to));
    }

    public List<SaleLine> saleLines(long from, long to) {
        return Ledger.linesOf(salesBetween(from, to));
    }

    /** What came in and went out of the drawer during [from, to]. */
    public long drawerNet(long from, long to) {
        long cashSales = scalar(
                "SELECT COALESCE(SUM(total),0) FROM sales WHERE customer_id=0 AND at>=? AND at<=?",
                String.valueOf(from), String.valueOf(to));
        long paymentsIn = scalar("SELECT COALESCE(SUM(amount),0) FROM payments WHERE at>=? AND at<=?",
                String.valueOf(from), String.valueOf(to));
        long expenses = scalar("SELECT COALESCE(SUM(amount),0) FROM expenses WHERE at>=? AND at<=?",
                String.valueOf(from), String.valueOf(to));
        long vouchers = scalar("SELECT COALESCE(SUM(amount),0) FROM vouchers WHERE at>=? AND at<=?",
                String.valueOf(from), String.valueOf(to));
        return cashSales + paymentsIn - expenses - vouchers;
    }

    public long drawerIn(long from, long to) {
        return scalar("SELECT COALESCE(SUM(total),0) FROM sales WHERE customer_id=0 AND at>=? AND at<=?",
                String.valueOf(from), String.valueOf(to))
                + scalar("SELECT COALESCE(SUM(amount),0) FROM payments WHERE at>=? AND at<=?",
                String.valueOf(from), String.valueOf(to));
    }

    public long drawerOut(long from, long to) {
        return scalar("SELECT COALESCE(SUM(amount),0) FROM expenses WHERE at>=? AND at<=?",
                String.valueOf(from), String.valueOf(to))
                + scalar("SELECT COALESCE(SUM(amount),0) FROM vouchers WHERE at>=? AND at<=?",
                String.valueOf(from), String.valueOf(to));
    }

    public List<Activity> activity(int limit) {
        List<Activity> out = new ArrayList<>();
        String sql = "SELECT at, kind, name, note, amount FROM (" +
                "SELECT at, 0 AS kind, customer_name AS name, '' AS note, total AS amount FROM sales WHERE customer_id=0 " +
                "UNION ALL SELECT at, 1, customer_name, '', total FROM sales WHERE customer_id<>0 " +
                "UNION ALL SELECT p.at, 2, COALESCE(c.name,''), p.note, p.amount FROM payments p LEFT JOIN customers c ON c.id=p.customer_id " +
                "UNION ALL SELECT at, 3, '', note, amount FROM expenses " +
                "UNION ALL SELECT at, 4, person, purpose, amount FROM vouchers" +
                ") ORDER BY at DESC LIMIT " + Math.max(1, limit);
        Cursor c = db().rawQuery(sql, null);
        try {
            while (c.moveToNext()) {
                Activity a = new Activity();
                a.at = c.getLong(0);
                a.kind = c.getInt(1);
                a.name = c.getString(2) == null ? "" : c.getString(2);
                a.note = c.getString(3) == null ? "" : c.getString(3);
                a.amount = c.getLong(4);
                out.add(a);
            }
        } finally {
            c.close();
        }
        return out;
    }

    public List<Item> lowStock(int threshold) {
        List<Item> out = new ArrayList<>();
        Cursor c = db().rawQuery(
                "SELECT id,name,cost,margin,price,stock,active FROM items " +
                        "WHERE active=1 AND stock<=? ORDER BY stock ASC, name", new String[]{String.valueOf(threshold)});
        try {
            while (c.moveToNext()) {
                out.add(new Item(c.getLong(0), c.getString(1), c.getLong(2), c.getLong(3),
                        c.getLong(4), c.getInt(5), c.getInt(6) == 1));
            }
        } finally {
            c.close();
        }
        return out;
    }

    private long scalar(String sql, String... args) {
        Cursor c = db().rawQuery(sql, args);
        try {
            if (c.moveToFirst()) return c.getLong(0);
        } finally {
            c.close();
        }
        return 0;
    }
}

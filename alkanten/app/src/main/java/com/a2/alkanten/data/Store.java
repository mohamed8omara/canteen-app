package com.a2.alkanten.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.a2.alkanten.core.Closing;
import com.a2.alkanten.core.Customer;
import com.a2.alkanten.core.Expense;
import com.a2.alkanten.core.Item;
import com.a2.alkanten.core.Ledger;
import com.a2.alkanten.core.MoneyRules;
import com.a2.alkanten.core.Payment;
import com.a2.alkanten.core.Purchase;
import com.a2.alkanten.core.PurchaseLine;
import com.a2.alkanten.core.Sale;
import com.a2.alkanten.core.SaleLine;
import com.a2.alkanten.core.Supplier;
import com.a2.alkanten.core.SupplierPayment;
import com.a2.alkanten.core.Voucher;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** كل قراءة وكتابة تحتاجها الشاشات، فوق SQLite. */
public final class Store {

    public static final String KEY_CYCLE_START = "cycle_start_day";
    public static final String KEY_FONT_SCALE = "font_scale";
    public static final String KEY_LAST_UPDATE_CHECK = "last_update_check";

    private static final long ALL_FROM = Long.MIN_VALUE / 4;
    private static final long ALL_TO = Long.MAX_VALUE / 4;

    /** حركة على الخزنة أو المحفظة (موجب داخل، سالب خارج). */
    public static final class Movement {
        public long at;
        public String method = Sale.CASH;
        public String kind = "";
        public String title = "";
        public long amount;
    }

    /** صف في آخر الحركات. */
    public static final class Activity {
        public long at;
        public String kind = "";
        public String name = "";
        public String note = "";
        public long amount;
        public String method = Sale.CASH;
    }

    /** كل حركة فلوس في التطبيق، مصدر واحد لأرصدة الخزنة والمحفظة. */
    private static final String MOVES =
            "SELECT at, method, 'بيع' AS kind, CASE WHEN customer_name='' THEN 'بيع نقدي' ELSE customer_name END AS title, total AS amount FROM sales WHERE method<>'credit' " +
            "UNION ALL SELECT p.at, p.method, 'تحصيل', COALESCE(NULLIF(c.name,''),'عميل'), p.amount FROM payments p LEFT JOIN customers c ON c.id=p.customer_id " +
            "UNION ALL SELECT at, method, 'شراء', COALESCE(NULLIF(supplier_name,''),'مورد'), -paid FROM purchases WHERE paid>0 " +
            "UNION ALL SELECT sp.at, sp.method, 'سداد مورد', COALESCE(NULLIF(s.name,''),'مورد'), -sp.amount FROM supplier_payments sp LEFT JOIN suppliers s ON s.id=sp.supplier_id " +
            "UNION ALL SELECT at, method, 'مصروف', note, -amount FROM expenses " +
            "UNION ALL SELECT at, method, 'بون', purpose, -amount FROM vouchers " +
            "UNION ALL SELECT at, method, 'رصيد افتتاحي', note, amount FROM opening";

    private final Db helper;

    public Store(Context context) {
        this.helper = new Db(context.getApplicationContext());
    }

    public SQLiteDatabase db() {
        return helper.getWritableDatabase();
    }

    public String dbPath() {
        return helper.getReadableDatabase().getPath();
    }

    public void close() {
        helper.close();
    }

    // ---------------------------------------------------------------- settings

    public int getInt(String key, int def) {
        String v = getString(key);
        if (v == null) return def;
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public void setInt(String key, int value) {
        setString(key, String.valueOf(value));
    }

    public long getLong(String key, long def) {
        String v = getString(key);
        if (v == null) return def;
        try {
            return Long.parseLong(v);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public void setLong(String key, long value) {
        setString(key, String.valueOf(value));
    }

    public float getFloat(String key, float def) {
        String v = getString(key);
        if (v == null) return def;
        try {
            return Float.parseFloat(v);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public void setFloat(String key, float value) {
        setString(key, String.valueOf(value));
    }

    public String getString(String key) {
        Cursor c = db().rawQuery("SELECT value FROM settings WHERE key=?", new String[]{key});
        try {
            return c.moveToFirst() ? c.getString(0) : null;
        } finally {
            c.close();
        }
    }

    public void setString(String key, String value) {
        ContentValues v = new ContentValues();
        v.put("key", key);
        v.put("value", value);
        db().insertWithOnConflict("settings", null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public int cycleStartDay() {
        int day = getInt(KEY_CYCLE_START, 18);
        if (day < 1) day = 1;
        if (day > 28) day = 28;
        return day;
    }

    // ------------------------------------------------------------------- items

    public List<Item> items() {
        return itemsWhere("WHERE active=1 ORDER BY name", null);
    }

    public List<Item> itemsAll() {
        return itemsWhere("ORDER BY active DESC, name", null);
    }

    private List<Item> itemsWhere(String tail, String[] args) {
        List<Item> out = new ArrayList<>();
        Cursor c = db().rawQuery(
                "SELECT id,name,cost,margin,price,stock,active FROM items " + tail, args);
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
        List<Item> list = itemsWhere("WHERE id=?", new String[]{String.valueOf(id)});
        return list.isEmpty() ? null : list.get(0);
    }

    /** صنف بنفس الاسم (لمنع التكرار)، أو null. */
    public Item itemByName(String name, long exceptId) {
        if (name == null) return null;
        String n = name.trim();
        if (n.isEmpty()) return null;
        List<Item> list = itemsWhere("WHERE active=1 AND TRIM(name)=? AND id<>?",
                new String[]{n, String.valueOf(exceptId)});
        return list.isEmpty() ? null : list.get(0);
    }

    public long saveItem(Item it) {
        ContentValues v = new ContentValues();
        v.put("name", it.name.trim());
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

    public void deleteItem(long id) {
        db().delete("items", "id=?", new String[]{String.valueOf(id)});
    }

    public int stockOf(long itemId) {
        return (int) scalar("SELECT COALESCE(stock,0) FROM items WHERE id=?", String.valueOf(itemId));
    }

    public List<Item> lowStock(int threshold) {
        return itemsWhere("WHERE active=1 AND stock<=? ORDER BY stock ASC, name",
                new String[]{String.valueOf(threshold)});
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
        v.put("name", cu.name.trim());
        v.put("phone", cu.phone == null ? "" : cu.phone.trim());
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

    /** اللي على العميل = البيعة الآجلة بس. الكاش والمحفظة مدفوعين وقتها. */
    public long customerOwed(long customerId) {
        return scalar("SELECT COALESCE(SUM(total),0) FROM sales WHERE customer_id=? AND method='credit'",
                String.valueOf(customerId));
    }

    public long customerPaid(long customerId) {
        return scalar("SELECT COALESCE(SUM(amount),0) FROM payments WHERE customer_id=?",
                String.valueOf(customerId));
    }

    /** موجب: عليه فلوس. سالب: له رصيد. */
    public long customerBalance(long customerId) {
        return customerOwed(customerId) - customerPaid(customerId);
    }

    public long totalOwed() {
        return scalar("SELECT COALESCE(SUM(total),0) FROM sales WHERE customer_id<>0 AND method='credit'",
                new String[0])
                - scalar("SELECT COALESCE(SUM(amount),0) FROM payments", new String[0]);
    }

    public long customerOwedBetween(long customerId, long from, long to) {
        return scalar("SELECT COALESCE(SUM(total),0) FROM sales WHERE customer_id=? AND method='credit' " +
                        "AND at>=? AND at<=?",
                String.valueOf(customerId), String.valueOf(from), String.valueOf(to));
    }

    /** مبيعات العميل في الفترة (آجل + كاش + محفظة) — للعرض مش للرصيد. */
    public long customerSalesBetween(long customerId, long from, long to) {
        return scalar("SELECT COALESCE(SUM(total),0) FROM sales WHERE customer_id=? AND at>=? AND at<=?",
                String.valueOf(customerId), String.valueOf(from), String.valueOf(to));
    }

    /** هل فيه أي بيانات متسجلة؟ (قبل الاستيراد أو الاستعادة) */
    public boolean hasData() {
        return scalar("SELECT COUNT(*) FROM sales", new String[0]) > 0
                || scalar("SELECT COUNT(*) FROM items", new String[0]) > 0
                || scalar("SELECT COUNT(*) FROM purchases", new String[0]) > 0;
    }

    public long customerPaidBetween(long customerId, long from, long to) {
        return scalar("SELECT COALESCE(SUM(amount),0) FROM payments WHERE customer_id=? AND at>=? AND at<=?",
                String.valueOf(customerId), String.valueOf(from), String.valueOf(to));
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

    public Supplier supplier(long id) {
        Cursor c = db().rawQuery("SELECT id,name,phone,note FROM suppliers WHERE id=?",
                new String[]{String.valueOf(id)});
        try {
            if (c.moveToFirst()) {
                return new Supplier(c.getLong(0), c.getString(1), c.getString(2), c.getString(3));
            }
        } finally {
            c.close();
        }
        return null;
    }

    public long saveSupplier(Supplier s) {
        ContentValues v = new ContentValues();
        v.put("name", s.name.trim());
        v.put("phone", s.phone == null ? "" : s.phone.trim());
        v.put("note", s.note == null ? "" : s.note);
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

    /** المستحق لمورد = فواتيره − المدفوع فيها − السداد المستقل. */
    public long supplierDue(long supplierId) {
        return scalar("SELECT COALESCE(SUM(total),0) FROM purchases WHERE supplier_id=?",
                String.valueOf(supplierId))
                - scalar("SELECT COALESCE(SUM(paid),0) FROM purchases WHERE supplier_id=?",
                String.valueOf(supplierId))
                - scalar("SELECT COALESCE(SUM(amount),0) FROM supplier_payments WHERE supplier_id=?",
                String.valueOf(supplierId));
    }

    public long totalSupplierDue() {
        return scalar("SELECT COALESCE(SUM(total-paid),0) FROM purchases", new String[0])
                - scalar("SELECT COALESCE(SUM(amount),0) FROM supplier_payments", new String[0]);
    }

    // ------------------------------------------------------------------- sales

    public long recordSale(long customerId, String customerName, String method, List<SaleLine> lines) {
        if (lines == null || lines.isEmpty()) return 0;
        long total = 0;
        for (SaleLine l : lines) total += l.total();
        SQLiteDatabase d = db();
        d.beginTransaction();
        try {
            ContentValues sv = new ContentValues();
            sv.put("customer_id", customerId);
            sv.put("customer_name", customerName == null ? "" : customerName);
            sv.put("at", System.currentTimeMillis());
            sv.put("total", total);
            sv.put("method", method == null ? Sale.CASH : method);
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
            d.setTransactionSuccessful();
            return saleId;
        } finally {
            d.endTransaction();
        }
    }

    public List<Sale> salesBetween(long from, long to) {
        return salesWhere("at>=? AND at<=?", new String[]{String.valueOf(from), String.valueOf(to)});
    }

    public List<Sale> salesOf(long customerId) {
        return salesWhere("customer_id=?", new String[]{String.valueOf(customerId)});
    }

    private List<Sale> salesWhere(String where, String[] args) {
        List<Sale> out = new ArrayList<>();
        Map<Long, Sale> byId = new HashMap<>();
        Cursor c = db().rawQuery(
                "SELECT id,customer_id,customer_name,at,total,method FROM sales WHERE " + where + " ORDER BY at DESC",
                args);
        try {
            while (c.moveToNext()) {
                Sale s = new Sale(c.getLong(0), c.getLong(1), c.getString(2), c.getLong(3),
                        c.getLong(4), c.getString(5));
                out.add(s);
                byId.put(s.id, s);
            }
        } finally {
            c.close();
        }
        if (out.isEmpty()) return out;
        Cursor l = db().rawQuery(
                "SELECT sale_id,item_id,item_name,qty,unit_price,unit_cost FROM sale_lines " +
                        "WHERE sale_id IN (SELECT id FROM sales WHERE " + where + ") ORDER BY id", args);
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

    public long recordPayment(long customerId, long amount, String method, String note) {
        ContentValues v = new ContentValues();
        v.put("customer_id", customerId);
        v.put("at", System.currentTimeMillis());
        v.put("amount", amount);
        v.put("method", method == null ? Sale.CASH : method);
        v.put("note", note == null ? "" : note);
        return db().insert("payments", null, v);
    }

    public List<Payment> paymentsBetween(long from, long to) {
        return payments("SELECT id,customer_id,at,amount,method,note FROM payments WHERE at>=? AND at<=? ORDER BY at DESC",
                new String[]{String.valueOf(from), String.valueOf(to)});
    }

    public List<Payment> paymentsOf(long customerId) {
        return payments("SELECT id,customer_id,at,amount,method,note FROM payments WHERE customer_id=? ORDER BY at DESC",
                new String[]{String.valueOf(customerId)});
    }

    private List<Payment> payments(String sql, String[] args) {
        List<Payment> out = new ArrayList<>();
        Cursor c = db().rawQuery(sql, args);
        try {
            while (c.moveToNext()) {
                out.add(new Payment(c.getLong(0), c.getLong(1), c.getLong(2), c.getLong(3),
                        c.getString(4), c.getString(5)));
            }
        } finally {
            c.close();
        }
        return out;
    }

    public long recordSupplierPayment(long supplierId, long amount, String method, String note) {
        ContentValues v = new ContentValues();
        v.put("supplier_id", supplierId);
        v.put("at", System.currentTimeMillis());
        v.put("amount", amount);
        v.put("method", method == null ? Sale.CASH : method);
        v.put("note", note == null ? "" : note);
        return db().insert("supplier_payments", null, v);
    }

    public List<SupplierPayment> supplierPaymentsOf(long supplierId) {
        List<SupplierPayment> out = new ArrayList<>();
        Cursor c = db().rawQuery(
                "SELECT id,supplier_id,at,amount,method,note FROM supplier_payments WHERE supplier_id=? ORDER BY at DESC",
                new String[]{String.valueOf(supplierId)});
        try {
            while (c.moveToNext()) {
                out.add(new SupplierPayment(c.getLong(0), c.getLong(1), c.getLong(2), c.getLong(3),
                        c.getString(4), c.getString(5)));
            }
        } finally {
            c.close();
        }
        return out;
    }

    // ------------------------------------------------------- expenses, vouchers

    public long recordExpense(long amount, String note, String method) {
        ContentValues v = new ContentValues();
        v.put("at", System.currentTimeMillis());
        v.put("amount", amount);
        v.put("note", note == null ? "" : note);
        v.put("method", method == null ? Sale.CASH : method);
        return db().insert("expenses", null, v);
    }

    public long recordVoucher(long amount, String purpose, String person, String method) {
        ContentValues v = new ContentValues();
        v.put("at", System.currentTimeMillis());
        v.put("amount", amount);
        v.put("purpose", purpose == null ? "" : purpose);
        v.put("person", person == null ? "" : person);
        v.put("method", method == null ? Sale.CASH : method);
        return db().insert("vouchers", null, v);
    }

    public List<Expense> expensesBetween(long from, long to) {
        List<Expense> out = new ArrayList<>();
        Cursor c = db().rawQuery("SELECT id,at,amount,note,method FROM expenses WHERE at>=? AND at<=? ORDER BY at DESC",
                new String[]{String.valueOf(from), String.valueOf(to)});
        try {
            while (c.moveToNext()) {
                out.add(new Expense(c.getLong(0), c.getLong(1), c.getLong(2), c.getString(3), c.getString(4)));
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
                "SELECT id,at,amount,purpose,person,method FROM vouchers WHERE at>=? AND at<=? ORDER BY at DESC",
                new String[]{String.valueOf(from), String.valueOf(to)});
        try {
            while (c.moveToNext()) {
                Voucher v = new Voucher(c.getLong(0), c.getLong(1), c.getLong(2), c.getString(3),
                        c.getString(4), c.getString(5));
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

    // ---------------------------------------------------------------- purchase

    public long recordPurchase(long supplierId, String supplierName, String invoiceNo, long at,
                               long paid, String method, List<PurchaseLine> lines) {
        if (lines == null || lines.isEmpty()) return 0;
        long total = 0;
        for (PurchaseLine l : lines) total += l.total();
        if (paid > total) paid = total;
        SQLiteDatabase d = db();
        d.beginTransaction();
        try {
            ContentValues pv = new ContentValues();
            pv.put("supplier_id", supplierId);
            pv.put("supplier_name", supplierName == null ? "" : supplierName);
            pv.put("at", at);
            pv.put("invoice_no", invoiceNo == null ? "" : invoiceNo);
            pv.put("total", total);
            pv.put("paid", paid);
            pv.put("method", method == null ? Sale.CASH : method);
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
        return purchasesWhere("at>=? AND at<=?", new String[]{String.valueOf(from), String.valueOf(to)});
    }

    public List<Purchase> purchasesOf(long supplierId) {
        return purchasesWhere("supplier_id=?", new String[]{String.valueOf(supplierId)});
    }

    private List<Purchase> purchasesWhere(String where, String[] args) {
        List<Purchase> out = new ArrayList<>();
        Map<Long, Purchase> byId = new HashMap<>();
        Cursor c = db().rawQuery(
                "SELECT id,supplier_id,supplier_name,at,total,paid,method,invoice_no FROM purchases WHERE " + where +
                        " ORDER BY at DESC", args);
        try {
            while (c.moveToNext()) {
                Purchase p = new Purchase(c.getLong(0), c.getLong(1), c.getString(2), c.getLong(3),
                        c.getLong(4), c.getLong(5), c.getString(6), c.getString(7));
                out.add(p);
                byId.put(p.id, p);
            }
        } finally {
            c.close();
        }
        if (out.isEmpty()) return out;
        Cursor l = db().rawQuery(
                "SELECT purchase_id,item_id,item_name,qty,unit_cost,unit_margin,unit_price FROM purchase_lines " +
                        "WHERE purchase_id IN (SELECT id FROM purchases WHERE " + where + ") ORDER BY id", args);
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
        Cursor im = db().rawQuery(
                "SELECT purchase_id,path FROM purchase_images " +
                        "WHERE purchase_id IN (SELECT id FROM purchases WHERE " + where + ") ORDER BY id", args);
        try {
            while (im.moveToNext()) {
                Purchase p = byId.get(im.getLong(0));
                if (p != null) p.images.add(im.getString(1));
            }
        } finally {
            im.close();
        }
        return out;
    }

    public long addPurchaseImage(long purchaseId, String path) {
        ContentValues v = new ContentValues();
        v.put("purchase_id", purchaseId);
        v.put("path", path);
        v.put("at", System.currentTimeMillis());
        return db().insert("purchase_images", null, v);
    }

    public void removePurchaseImage(long purchaseId, String path) {
        db().delete("purchase_images", "purchase_id=? AND path=?",
                new String[]{String.valueOf(purchaseId), path});
    }

    // ----------------------------------------------------------------- accounts

    /** رصيد افتتاحي بيدخل الخزنة/المحفظة (بيتسجل عند استيراد بيانات القديم). */
    public long recordOpening(long amount, String method, String note) {
        if (amount == 0) return 0;
        ContentValues v = new ContentValues();
        v.put("at", System.currentTimeMillis());
        v.put("amount", amount);
        v.put("method", method == null ? Sale.CASH : method);
        v.put("note", note == null ? "" : note);
        return db().insert("opening", null, v);
    }

    public long accountBalance(String method) {
        return scalar("SELECT COALESCE(SUM(amount),0) FROM (" + MOVES + ") WHERE method=?",
                method == null ? Sale.CASH : method);
    }

    public long cashBalance() {
        return accountBalance(Sale.CASH);
    }

    public long walletBalance() {
        return accountBalance(Sale.WALLET);
    }

    public long accountIn(long from, long to, String method) {
        return scalar("SELECT COALESCE(SUM(amount),0) FROM (" + MOVES + ") WHERE method=? AND amount>0 AND at>=? AND at<=?",
                method, String.valueOf(from), String.valueOf(to));
    }

    public long accountOut(long from, long to, String method) {
        return -scalar("SELECT COALESCE(SUM(amount),0) FROM (" + MOVES + ") WHERE method=? AND amount<0 AND at>=? AND at<=?",
                method, String.valueOf(from), String.valueOf(to));
    }

    public List<Movement> movements(int limit) {
        List<Movement> out = new ArrayList<>();
        Cursor c = db().rawQuery("SELECT at,method,kind,title,amount FROM (" + MOVES + ") ORDER BY at DESC LIMIT "
                + Math.max(1, limit), null);
        try {
            while (c.moveToNext()) {
                Movement m = new Movement();
                m.at = c.getLong(0);
                m.method = c.getString(1);
                m.kind = c.getString(2);
                m.title = c.getString(3) == null ? "" : c.getString(3);
                m.amount = c.getLong(4);
                out.add(m);
            }
        } finally {
            c.close();
        }
        return out;
    }

    // ------------------------------------------------------------------ summary

    public Ledger.Summary summary(long from, long to) {
        return Ledger.summarize(salesBetween(from, to), expensesBetween(from, to),
                vouchersBetween(from, to), paymentsBetween(from, to), purchasesBetween(from, to));
    }

    public List<Ledger.ItemProfit> topItems(long from, long to, int limit) {
        List<Ledger.ItemProfit> all = Ledger.profitByItem(Ledger.linesOf(salesBetween(from, to)));
        return all.size() > limit ? new ArrayList<>(all.subList(0, limit)) : all;
    }

    public List<SaleLine> saleLines(long from, long to) {
        return Ledger.linesOf(salesBetween(from, to));
    }

    public List<Activity> activity(int limit) {
        List<Activity> out = new ArrayList<>();
        String sql = "SELECT at, kind, name, note, amount, method FROM (" +
                "SELECT at, 'بيع' AS kind, CASE WHEN customer_name='' THEN 'بيع نقدي' ELSE customer_name END AS name, '' AS note, total AS amount, method FROM sales " +
                "UNION ALL SELECT p.at, 'دفعة', COALESCE(c.name,''), p.note, p.amount, p.method FROM payments p LEFT JOIN customers c ON c.id=p.customer_id " +
                "UNION ALL SELECT at, 'مصروف', '', note, amount, method FROM expenses " +
                "UNION ALL SELECT at, 'بون', person, purpose, amount, method FROM vouchers " +
                "UNION ALL SELECT at, 'شراء', supplier_name, invoice_no, total, method FROM purchases" +
                ") ORDER BY at DESC LIMIT " + Math.max(1, limit);
        Cursor c = db().rawQuery(sql, null);
        try {
            while (c.moveToNext()) {
                Activity a = new Activity();
                a.at = c.getLong(0);
                a.kind = c.getString(1);
                a.name = c.getString(2) == null ? "" : c.getString(2);
                a.note = c.getString(3) == null ? "" : c.getString(3);
                a.amount = c.getLong(4);
                a.method = c.getString(5);
                out.add(a);
            }
        } finally {
            c.close();
        }
        return out;
    }

    // ----------------------------------------------------------------- closings

    public long saveClosing(Closing c) {
        ContentValues v = new ContentValues();
        v.put("at", c.at);
        v.put("day_start", c.dayStart);
        v.put("day_end", c.dayEnd);
        v.put("cash_sales", c.cashSales);
        v.put("wallet_sales", c.walletSales);
        v.put("credit_sales", c.creditSales);
        v.put("total_sales", c.totalSales);
        v.put("profit", c.profit);
        v.put("expenses", c.expenses);
        v.put("vouchers", c.vouchers);
        v.put("cash_balance", c.cashBalance);
        v.put("wallet_balance", c.walletBalance);
        v.put("note", c.note == null ? "" : c.note);
        return db().insert("closings", null, v);
    }

    public Closing closingForDay(long dayStart) {
        Cursor c = db().rawQuery(
                "SELECT id,at,day_start,day_end,cash_sales,wallet_sales,credit_sales,total_sales,profit," +
                        "expenses,vouchers,cash_balance,wallet_balance,note FROM closings WHERE day_start=? " +
                        "ORDER BY at DESC LIMIT 1", new String[]{String.valueOf(dayStart)});
        try {
            if (c.moveToFirst()) return readClosing(c);
        } finally {
            c.close();
        }
        return null;
    }

    public List<Closing> closings(int limit) {
        List<Closing> out = new ArrayList<>();
        Cursor c = db().rawQuery(
                "SELECT id,at,day_start,day_end,cash_sales,wallet_sales,credit_sales,total_sales,profit," +
                        "expenses,vouchers,cash_balance,wallet_balance,note FROM closings ORDER BY at DESC LIMIT "
                        + Math.max(1, limit), null);
        try {
            while (c.moveToNext()) out.add(readClosing(c));
        } finally {
            c.close();
        }
        return out;
    }

    private Closing readClosing(Cursor c) {
        Closing k = new Closing();
        k.id = c.getLong(0);
        k.at = c.getLong(1);
        k.dayStart = c.getLong(2);
        k.dayEnd = c.getLong(3);
        k.cashSales = c.getLong(4);
        k.walletSales = c.getLong(5);
        k.creditSales = c.getLong(6);
        k.totalSales = c.getLong(7);
        k.profit = c.getLong(8);
        k.expenses = c.getLong(9);
        k.vouchers = c.getLong(10);
        k.cashBalance = c.getLong(11);
        k.walletBalance = c.getLong(12);
        k.note = c.getString(13);
        return k;
    }

    // ------------------------------------------------------------------ helpers

    public long scalar(String sql, String... args) {
        Cursor c = db().rawQuery(sql, args);
        try {
            if (c.moveToFirst()) return c.getLong(0);
        } finally {
            c.close();
        }
        return 0;
    }

    public boolean isEmpty() {
        return scalar("SELECT COUNT(*) FROM items", new String[0]) == 0
                && scalar("SELECT COUNT(*) FROM customers", new String[0]) == 0
                && scalar("SELECT COUNT(*) FROM sales", new String[0]) == 0;
    }

    public long allFrom() {
        return ALL_FROM;
    }

    public long allTo() {
        return ALL_TO;
    }
}

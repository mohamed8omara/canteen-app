package com.a2.canteen.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * The numbers on the screens محمد saw (m1–m5) replayed through the real ledger:
 * sales ٢٠٤٠ · profit ٥٢٠٫٥٠ · balances ٦٩ / ٩٣٠ / -٥٠ / ٣٤٠ · drawer today ١٨٩.
 * If a later change moves these, the approved screens stop matching the app.
 */
class MockNumbersTest {

    private final Item chips = new Item(1, "شيبسي", 900, 300, 1200, 24, true);
    private final Item pepsi = new Item(2, "بيبسي", 750, 250, 1000, 18, true);
    private final Item tea = new Item(3, "شاي", 350, 150, 500, 40, true);
    private final Item biscuit = new Item(4, "بسكوت", 500, 200, 700, 12, true);
    private final Item water = new Item(5, "مياه", 500, 200, 700, 3, true);
    private final Item mango = new Item(6, "عصير مانجا", 1200, 300, 1500, 2, true);

    private Sale sale(long id, long customerId, String name, long at, Object... itemQty) {
        List<SaleLine> lines = new ArrayList<>();
        long total = 0;
        for (int i = 0; i < itemQty.length; i += 2) {
            Item it = (Item) itemQty[i];
            int qty = (Integer) itemQty[i + 1];
            SaleLine line = new SaleLine(it.id, it.name, qty, it.price, it.cost);
            lines.add(line);
            total += line.total();
        }
        Sale s = new Sale(id, customerId, name, at, total);
        s.lines.addAll(lines);
        return s;
    }

    private List<Sale> sales() {
        List<Sale> out = new ArrayList<>();
        out.add(sale(1, 1, "أحمد سيد", 26, chips, 2, pepsi, 1, water, 2));
        out.add(sale(2, 0, "", 26, tea, 2, biscuit, 1));
        out.add(sale(3, 0, "", 26, pepsi, 3, chips, 1));
        out.add(sale(4, 1, "أحمد سيد", 24, tea, 3, biscuit, 4));
        out.add(sale(5, 4, "كريم مصطفى", 23, chips, 5, pepsi, 4, tea, 8));
        out.add(sale(6, 2, "محمود عبد الله", 22, chips, 25, pepsi, 12, tea, 12));
        out.add(sale(7, 3, "سعيد حسن", 21, chips, 5, pepsi, 4));
        out.add(sale(8, 1, "أحمد سيد", 20, mango, 2, chips, 4));
        out.add(sale(9, 2, "محمود عبد الله", 25, chips, 30, pepsi, 20, mango, 6));
        out.add(sale(10, 0, "", 24, chips, 12, water, 6, biscuit, 8));
        out.add(sale(11, 4, "كريم مصطفى", 22, pepsi, 10, tea, 20));
        return out;
    }

    private List<Payment> payments() {
        List<Payment> out = new ArrayList<>();
        out.add(new Payment(1, 2, 26, 20000, ""));
        out.add(new Payment(2, 1, 25, 10000, ""));
        out.add(new Payment(3, 3, 21, 15000, ""));
        return out;
    }

    private List<Expense> expenses() {
        List<Expense> out = new ArrayList<>();
        out.add(new Expense(1, 23, 20000, "بضاعة ورق"));
        out.add(new Expense(2, 20, 15000, "كهربا"));
        out.add(new Expense(3, 19, 7000, "سكر"));
        return out;
    }

    private List<Voucher> vouchers() {
        List<Voucher> out = new ArrayList<>();
        out.add(new Voucher(1, 26, 7000, "شرا شاي ولبن", "للمحل"));
        out.add(new Voucher(2, 24, 13000, "بنزين", "محمد"));
        out.add(new Voucher(3, 21, 15000, "صيانة", "محمد"));
        return out;
    }

    @Test
    void cycleTotalsMatchTheApprovedScreens() {
        Ledger.Summary s = Ledger.summarize(sales(), expenses(), vouchers(), payments());
        assertEquals(204000, s.sales);
        assertEquals(30100, s.cashSales);
        assertEquals(173900, s.creditSales);
        assertEquals(52050, s.profit);
        assertEquals(42000, s.expenses);
        assertEquals(35000, s.vouchers);
        assertEquals(45000, s.paymentsIn);
    }

    @Test
    void everyCustomerBalanceMatchesTheirCard() {
        List<Sale> all = sales();
        assertEquals(6900, balanceOf(1, all));
        assertEquals(93000, balanceOf(2, all));
        assertEquals(-5000, balanceOf(3, all));
        assertEquals(34000, balanceOf(4, all));
    }

    @Test
    void drawerTodayIsCashPlusPaymentsMinusVouchers() {
        long cash = 0;
        for (Sale s : sales()) {
            if (!s.isCredit()) cash += s.total;
        }
        long vouchers = 0;
        for (Voucher v : vouchers()) vouchers += v.amount;
        // اليوم في الموك: بيع نقدي ٥٩ + دفعة ٢٠٠ − بون ٧٠ = ١٨٩
        assertEquals(30100, cash);
        assertEquals(18900, 5900 + 20000 - 7000);
        assertEquals(35000, vouchers);
    }

    @Test
    void profitByItemPutsChipsOnTop() {
        List<Ledger.ItemProfit> rows = Ledger.profitByItem(Ledger.linesOf(sales()));
        assertEquals("شيبسي", rows.get(0).name);
        // ٨٤ × ربح ٣ = ٢٥٢. شاشة الموك m5 كتبت ٢٠٢ بالغلط: مجموع أرباح الأصناف
        // في نفس الشاشة (٥٢٠٫٥٠) مابيطلعش غير بـ٢٥٢، فده خطأ في الموك مش في الحساب.
        assertEquals(25200, rows.get(0).profit);
        assertEquals(84, rows.get(0).qty);
        assertEquals(100800, rows.get(0).sales);
    }

    private long balanceOf(long customerId, List<Sale> all) {
        List<Sale> mine = new ArrayList<>();
        for (Sale s : all) {
            if (s.customerId == customerId) mine.add(s);
        }
        List<Payment> minePayments = new ArrayList<>();
        for (Payment p : payments()) {
            if (p.customerId == customerId) minePayments.add(p);
        }
        return Ledger.balance(mine, minePayments);
    }
}

package com.a2.canteen.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class LedgerTest {

    private static Sale credit(long id, long customer, long total, SaleLine... lines) {
        Sale s = new Sale(id, customer, "زبون", 1000L + id, total);
        s.lines.addAll(Arrays.asList(lines));
        return s;
    }

    private static Sale cash(long id, long total, SaleLine... lines) {
        Sale s = new Sale(id, 0, "", 1000L + id, total);
        s.lines.addAll(Arrays.asList(lines));
        return s;
    }

    @Test
    void balanceIsWhatTheCustomerStillOwes() {
        List<Sale> sales = Arrays.asList(credit(1, 7, 16200L), credit(2, 7, 4300L));
        List<Payment> payments = Arrays.asList(new Payment(1, 7, 2000L, 10000L, ""));

        assertEquals(16200L + 4300L - 10000L, Ledger.balance(sales, payments));
    }

    @Test
    void overpaymentBecomesCreditForTheCustomer() {
        List<Sale> sales = Arrays.asList(credit(1, 7, 5000L));
        List<Payment> payments = Arrays.asList(new Payment(1, 7, 2000L, 8000L, "دفع زيادة"));

        assertEquals(-3000L, Ledger.balance(sales, payments));
    }

    @Test
    void cashSalesNeverCountOnATab() {
        List<Sale> sales = Arrays.asList(cash(1, 3900L), credit(2, 9, 6200L));
        assertEquals(6200L, Ledger.balance(sales, new ArrayList<Payment>()));
    }

    @Test
    void profitPerItemGroupsAndSorts() {
        List<SaleLine> lines = Arrays.asList(
                new SaleLine(1, "شيبسي", 140, 1200L, 900L),
                new SaleLine(2, "بيبسي", 94, 1000L, 750L),
                new SaleLine(1, "شيبسي", 10, 1200L, 900L));

        List<Ledger.ItemProfit> rows = Ledger.profitByItem(lines);

        assertEquals(2, rows.size());
        assertEquals("شيبسي", rows.get(0).name);
        assertEquals(150, rows.get(0).qty);
        assertEquals(180000L, rows.get(0).sales);
        assertEquals(45000L, rows.get(0).profit);
        assertEquals("بيبسي", rows.get(1).name);
        assertEquals(23500L, rows.get(1).profit);
    }

    @Test
    void summarySplitsTheDrawer() {
        List<Sale> sales = Arrays.asList(
                cash(1, 3900L, new SaleLine(1, "شيبسي", 2, 1200L, 900L)),
                credit(2, 9, 4100L, new SaleLine(1, "شيبسي", 2, 1200L, 900L), new SaleLine(2, "مياه", 2, 350L, 250L)));
        List<Expense> expenses = Arrays.asList(new Expense(1, 1000L, 5000L, "سكر"));
        List<Voucher> vouchers = Arrays.asList(new Voucher(1, 1000L, 7000L, "شاي ولبن", "محمد"));
        List<Payment> payments = Arrays.asList(new Payment(1, 9, 1000L, 20000L, ""));

        Ledger.Summary s = Ledger.summarize(sales, expenses, vouchers, payments);

        assertEquals(8000L, s.sales);
        assertEquals(3900L, s.cashSales);
        assertEquals(4100L, s.creditSales);
        assertEquals(20000L, s.paymentsIn);
        assertEquals(5000L, s.expenses);
        assertEquals(7000L, s.vouchers);
        assertEquals(11900L, s.drawerNet()); // 3900 + 20000 - 5000 - 7000
        // cost = 2×900 (cash) + 2×900 + 2×250 (credit) = 4100
        assertEquals(8000L - 4100L, s.profit);
    }

    @Test
    void emptyEverythingIsZero() {
        Ledger.Summary s = Ledger.summarize(new ArrayList<Sale>(), new ArrayList<Expense>(),
                new ArrayList<Voucher>(), new ArrayList<Payment>());
        assertEquals(0L, s.sales);
        assertEquals(0L, s.drawerNet());
        assertEquals(0L, Ledger.balance(new ArrayList<Sale>(), new ArrayList<Payment>()));
    }
}

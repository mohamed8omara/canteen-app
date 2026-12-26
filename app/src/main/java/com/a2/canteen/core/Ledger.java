package com.a2.canteen.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** All the money sums the screens need, in one testable place. */
public final class Ledger {

    public static final class ItemProfit {
        public final long itemId;
        public final String name;
        public long qty;
        public long sales;
        public long profit;

        ItemProfit(long itemId, String name) {
            this.itemId = itemId;
            this.name = name;
        }
    }

    public static final class Summary {
        public long sales;        // كل المبيعات (نقدي + تقريشة)
        public long cashSales;    // اللي دخل الدرج من بيع نقدي
        public long creditSales;  // اللي اتسجل على الزباين
        public long cost;         // تكلفة اللي اتباع
        public long profit;
        public long expenses;
        public long vouchers;
        public long paymentsIn;

        public long drawerNet() {
            return cashSales + paymentsIn - expenses - vouchers;
        }
    }

    private Ledger() {}

    /** What the customer owes now; negative means the shop owes them (رصيد له). */
    public static long balance(List<Sale> creditSales, List<Payment> payments) {
        long owed = 0;
        if (creditSales != null) {
            for (Sale s : creditSales) {
                if (s != null && s.isCredit()) owed += s.total;
            }
        }
        if (payments != null) {
            for (Payment p : payments) {
                if (p != null) owed -= p.amount;
            }
        }
        return owed;
    }

    public static List<ItemProfit> profitByItem(List<SaleLine> lines) {
        Map<Long, ItemProfit> map = new LinkedHashMap<>();
        if (lines != null) {
            for (SaleLine l : lines) {
                if (l == null) continue;
                ItemProfit row = map.get(l.itemId);
                if (row == null) {
                    row = new ItemProfit(l.itemId, l.itemName);
                    map.put(l.itemId, row);
                }
                row.qty += l.qty;
                row.sales += l.total();
                row.profit += l.profit();
            }
        }
        List<ItemProfit> out = new ArrayList<>(map.values());
        Collections.sort(out, new Comparator<ItemProfit>() {
            @Override
            public int compare(ItemProfit a, ItemProfit b) {
                if (b.profit != a.profit) return Long.compare(b.profit, a.profit);
                return a.name.compareTo(b.name);
            }
        });
        return out;
    }

    public static Summary summarize(List<Sale> sales, List<Expense> expenses, List<Voucher> vouchers, List<Payment> payments) {
        Summary s = new Summary();
        if (sales != null) {
            for (Sale sale : sales) {
                if (sale == null) continue;
                s.sales += sale.total;
                if (sale.isCredit()) s.creditSales += sale.total;
                else s.cashSales += sale.total;
                for (SaleLine l : sale.lines) {
                    s.cost += (long) l.qty * l.unitCost;
                }
            }
        }
        s.profit = s.sales - s.cost;
        if (expenses != null) {
            for (Expense e : expenses) {
                if (e != null) s.expenses += e.amount;
            }
        }
        if (vouchers != null) {
            for (Voucher v : vouchers) {
                if (v != null) s.vouchers += v.amount;
            }
        }
        if (payments != null) {
            for (Payment p : payments) {
                if (p != null) s.paymentsIn += p.amount;
            }
        }
        return s;
    }

    /** Flattens the lines of many sales, for the per-item profit report. */
    public static List<SaleLine> linesOf(List<Sale> sales) {
        List<SaleLine> out = new ArrayList<>();
        if (sales != null) {
            for (Sale s : sales) {
                if (s != null) out.addAll(s.lines);
            }
        }
        return out;
    }
}

package com.a2.canteen.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Totals and per-item breakdown for a date range, optionally one item only. */
public final class Report {

    public static final class Row {
        public final long itemId;
        public final String name;
        public long qty;
        public long total;

        Row(long itemId, String name) {
            this.itemId = itemId;
            this.name = name;
        }
    }

    public static final class Result {
        public long income;
        public long expense;
        public int saleCount;
        public int expenseCount;
        public long unitsSold;
        public final List<Row> rows = new ArrayList<>();

        public long net() {
            return income - expense;
        }
    }

    private Report() {}

    /**
     * @param itemFilter null or 0 for every item, otherwise the item id to keep.
     */
    public static Result build(List<Sale> sales, List<Expense> expenses, Long itemFilter) {
        Result r = new Result();
        Map<Long, Row> byItem = new LinkedHashMap<>();

        if (sales != null) {
            for (Sale s : sales) {
                if (s == null) continue;
                if (itemFilter != null && itemFilter != 0L && s.itemId != itemFilter) continue;
                r.income += s.total;
                r.saleCount++;
                r.unitsSold += s.qty;
                Row row = byItem.get(s.itemId);
                if (row == null) {
                    row = new Row(s.itemId, s.itemName == null ? "" : s.itemName);
                    byItem.put(s.itemId, row);
                }
                row.qty += s.qty;
                row.total += s.total;
            }
        }
        if (expenses != null) {
            for (Expense e : expenses) {
                if (e == null) continue;
                r.expense += e.amount;
                r.expenseCount++;
            }
        }
        r.rows.addAll(byItem.values());
        Collections.sort(r.rows, new Comparator<Row>() {
            @Override
            public int compare(Row a, Row b) {
                if (b.total != a.total) return Long.compare(b.total, a.total);
                return a.name.compareTo(b.name);
            }
        });
        return r;
    }

    /** Income minus expenses for one day. */
    public static Result forDay(List<Sale> sales, List<Expense> expenses) {
        return build(sales, expenses, null);
    }
}

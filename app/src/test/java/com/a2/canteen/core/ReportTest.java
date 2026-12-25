package com.a2.canteen.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

class ReportTest {

    private static Sale sale(long id, long itemId, String name, int qty, long unit) {
        return new Sale(id, itemId, name, qty, unit, Sale.totalFor(qty, unit), 1000L + id);
    }

    @Test
    void addsUpIncomeExpenseAndNet() {
        List<Sale> sales = Arrays.asList(
                sale(1, 10, "شاي", 2, 500),
                sale(2, 11, "قهوة", 1, 1000));
        List<Expense> expenses = Arrays.asList(
                new Expense(1, 3000, "سكر", 5000L));

        Report.Result r = Report.build(sales, expenses, null);

        assertEquals(2000L, r.income);
        assertEquals(3000L, r.expense);
        assertEquals(-1000L, r.net());
        assertEquals(2, r.saleCount);
        assertEquals(1, r.expenseCount);
        assertEquals(3L, r.unitsSold);
    }

    @Test
    void groupsByItemAndSortsByTotal() {
        List<Sale> sales = Arrays.asList(
                sale(1, 10, "شاي", 1, 500),
                sale(2, 11, "قهوة", 3, 1000),
                sale(3, 10, "شاي", 3, 500));

        Report.Result r = Report.build(sales, new ArrayList<Expense>(), null);

        assertEquals(2, r.rows.size());
        assertEquals("قهوة", r.rows.get(0).name);
        assertEquals(3000L, r.rows.get(0).total);
        assertEquals(3L, r.rows.get(0).qty);
        assertEquals("شاي", r.rows.get(1).name);
        assertEquals(2000L, r.rows.get(1).total);
        assertEquals(4L, r.rows.get(1).qty);
        assertEquals(5000L, r.income);
    }

    @Test
    void filtersToOneItem() {
        List<Sale> sales = Arrays.asList(
                sale(1, 10, "شاي", 1, 500),
                sale(2, 11, "قهوة", 2, 1000));

        Report.Result r = Report.build(sales, new ArrayList<Expense>(), 11L);

        assertEquals(2000L, r.income);
        assertEquals(1, r.rows.size());
        assertEquals("قهوة", r.rows.get(0).name);
    }

    @Test
    void handlesEmptyInput() {
        Report.Result r = Report.build(new ArrayList<Sale>(), new ArrayList<Expense>(), null);
        assertEquals(0L, r.income);
        assertEquals(0L, r.expense);
        assertEquals(0L, r.net());
        assertEquals(0, r.rows.size());
    }

    @Test
    void saleTotalIsQuantityTimesPrice() {
        assertEquals(1500L, Sale.totalFor(3, 500));
        assertEquals(0L, Sale.totalFor(0, 500));
        assertEquals(0L, Sale.totalFor(-2, 500));
    }
}

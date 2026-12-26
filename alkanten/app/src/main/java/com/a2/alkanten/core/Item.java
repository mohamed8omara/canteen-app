package com.a2.alkanten.core;

/** صنف في الكانتين: تكلفة الشراء، ربح القطعة، سعر البيع، والمخزون. */
public final class Item {
    public long id;
    public String name;
    public long cost;      // سعر الشراء للقطعة
    public long margin;    // ربح القطعة
    public long price;     // سعر البيع
    public int stock;
    public boolean active = true;

    public Item(long id, String name, long cost, long margin, long price, int stock, boolean active) {
        this.id = id;
        this.name = name;
        this.cost = cost;
        this.margin = margin;
        this.price = price;
        this.stock = stock;
        this.active = active;
    }

    public static long priceFor(long cost, long margin) {
        return Math.max(0, cost) + Math.max(0, margin);
    }

    /** الربح المتوقع لو المخزون كله اتباع. */
    public long expectedProfit() {
        return Math.max(0, stock) * margin;
    }

    public long stockValue() {
        return Math.max(0, stock) * cost;
    }
}

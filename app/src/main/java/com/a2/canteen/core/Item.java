package com.a2.canteen.core;

/** A canteen item with its current cost, margin, sale price and stock. */
public final class Item {
    public long id;
    public String name;
    public long cost;      // سعر الشراء للقطعة
    public long margin;    // الربح لكل قطعة
    public long price;     // سعر البيع = cost + margin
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
}

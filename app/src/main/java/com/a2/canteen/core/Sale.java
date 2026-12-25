package com.a2.canteen.core;

/**
 * A recorded sale. The item name and unit price are copied here on purpose:
 * reports must keep showing what was actually sold even if the item is later
 * renamed, re-priced or deleted.
 */
public final class Sale {
    public long id;
    public long itemId;
    public String itemName;
    public int qty;
    public long unitPrice;
    public long total;
    public long at;

    public Sale(long id, long itemId, String itemName, int qty, long unitPrice, long total, long at) {
        this.id = id;
        this.itemId = itemId;
        this.itemName = itemName;
        this.qty = qty;
        this.unitPrice = unitPrice;
        this.total = total;
        this.at = at;
    }

    public static long totalFor(int qty, long unitPrice) {
        return Math.max(0, qty) * Math.max(0, unitPrice);
    }
}

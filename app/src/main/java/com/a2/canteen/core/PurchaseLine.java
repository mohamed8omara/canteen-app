package com.a2.canteen.core;

/** Item, quantity, purchase price and the profit per piece chosen on this invoice. */
public final class PurchaseLine {
    public long itemId;
    public String itemName;
    public int qty;
    public long unitCost;
    public long unitMargin;
    public long unitPrice;

    public PurchaseLine(long itemId, String itemName, int qty, long unitCost, long unitMargin, long unitPrice) {
        this.itemId = itemId;
        this.itemName = itemName == null ? "" : itemName;
        this.qty = qty;
        this.unitCost = unitCost;
        this.unitMargin = unitMargin;
        this.unitPrice = unitPrice;
    }

    public long total() {
        return qty * unitCost;
    }
}

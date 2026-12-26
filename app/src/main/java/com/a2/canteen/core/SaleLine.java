package com.a2.canteen.core;

/** One item inside a sale; the cost is copied here so profit stays true. */
public final class SaleLine {
    public long itemId;
    public String itemName;
    public int qty;
    public long unitPrice;
    public long unitCost;

    public SaleLine(long itemId, String itemName, int qty, long unitPrice, long unitCost) {
        this.itemId = itemId;
        this.itemName = itemName == null ? "" : itemName;
        this.qty = qty;
        this.unitPrice = unitPrice;
        this.unitCost = unitCost;
    }

    public long total() {
        return qty * unitPrice;
    }

    public long profit() {
        return qty * (unitPrice - unitCost);
    }
}

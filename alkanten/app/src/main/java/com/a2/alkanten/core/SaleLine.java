package com.a2.alkanten.core;

/** بند في البيعة: الصنف والكمية وسعر البيع وتكلفته وقت البيع. */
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

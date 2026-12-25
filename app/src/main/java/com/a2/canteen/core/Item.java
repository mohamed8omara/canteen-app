package com.a2.canteen.core;

/** One canteen item with its selling price in piastres. */
public final class Item {
    public long id;
    public String name;
    public long price;
    public boolean active = true;
    public long createdAt;
    public int sortOrder;

    public Item(long id, String name, long price, boolean active, long createdAt, int sortOrder) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.active = active;
        this.createdAt = createdAt;
        this.sortOrder = sortOrder;
    }
}

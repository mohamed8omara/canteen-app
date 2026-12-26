package com.a2.canteen.core;

/** A tab customer (تقريشة). */
public final class Customer {
    public long id;
    public String name;
    public String phone;
    public boolean wallet;
    public boolean active = true;

    public Customer(long id, String name, String phone, boolean wallet, boolean active) {
        this.id = id;
        this.name = name;
        this.phone = phone == null ? "" : phone;
        this.wallet = wallet;
        this.active = active;
    }

    public String initial() {
        return name == null || name.isEmpty() ? "؟" : name.substring(0, 1);
    }
}

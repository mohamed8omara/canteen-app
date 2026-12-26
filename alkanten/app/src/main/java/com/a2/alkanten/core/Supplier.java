package com.a2.alkanten.core;

/** مورد. */
public final class Supplier {
    public long id;
    public String name;
    public String phone;
    public String note;

    public Supplier(long id, String name, String phone, String note) {
        this.id = id;
        this.name = name;
        this.phone = phone == null ? "" : phone;
        this.note = note == null ? "" : note;
    }
}

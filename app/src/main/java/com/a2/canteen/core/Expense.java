package com.a2.canteen.core;

/** Money that left the drawer for the shop. */
public final class Expense {
    public long id;
    public long at;
    public long amount;
    public String note;

    public Expense(long id, long at, long amount, String note) {
        this.id = id;
        this.at = at;
        this.amount = amount;
        this.note = note == null ? "" : note;
    }
}

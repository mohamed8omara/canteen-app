package com.a2.canteen.core;

/** Money that went out of the till: supplies, change, anything. */
public final class Expense {
    public long id;
    public long amount;
    public String note;
    public long at;

    public Expense(long id, long amount, String note, long at) {
        this.id = id;
        this.amount = amount;
        this.note = note == null ? "" : note;
        this.at = at;
    }
}

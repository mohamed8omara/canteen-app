package com.a2.alkanten.core;

/** مصروف خرج من الخزنة أو المحفظة. */
public final class Expense {
    public long id;
    public long at;
    public long amount;
    public String note;
    public String method = Sale.CASH;

    public Expense(long id, long at, long amount, String note, String method) {
        this.id = id;
        this.at = at;
        this.amount = amount;
        this.note = note == null ? "" : note;
        this.method = method == null ? Sale.CASH : method;
    }
}

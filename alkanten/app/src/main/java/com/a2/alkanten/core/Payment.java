package com.a2.alkanten.core;

/** دفعة من عميل، كاش أو محفظة. */
public final class Payment {
    public long id;
    public long customerId;
    public long at;
    public long amount;
    public String method = Sale.CASH;
    public String note;

    public Payment(long id, long customerId, long at, long amount, String method, String note) {
        this.id = id;
        this.customerId = customerId;
        this.at = at;
        this.amount = amount;
        this.method = method == null ? Sale.CASH : method;
        this.note = note == null ? "" : note;
    }
}

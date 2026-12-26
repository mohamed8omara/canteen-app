package com.a2.canteen.core;

/** Money a customer handed over. More than the balance becomes credit for them. */
public final class Payment {
    public long id;
    public long customerId;
    public long at;
    public long amount;
    public String note;

    public Payment(long id, long customerId, long at, long amount, String note) {
        this.id = id;
        this.customerId = customerId;
        this.at = at;
        this.amount = amount;
        this.note = note == null ? "" : note;
    }
}

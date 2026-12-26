package com.a2.alkanten.core;

/** دفعة لمورد. */
public final class SupplierPayment {
    public long id;
    public long supplierId;
    public long at;
    public long amount;
    public String method = Sale.CASH;
    public String note;

    public SupplierPayment(long id, long supplierId, long at, long amount, String method, String note) {
        this.id = id;
        this.supplierId = supplierId;
        this.at = at;
        this.amount = amount;
        this.method = method == null ? Sale.CASH : method;
        this.note = note == null ? "" : note;
    }
}

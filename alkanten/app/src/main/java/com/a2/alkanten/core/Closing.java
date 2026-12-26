package com.a2.alkanten.core;

/** إقفال يوم: أرقام اليوم وأرصدة الخزنة والمحفظة في لحظة الإقفال. */
public final class Closing {
    public long id;
    public long at;
    public long dayStart;
    public long dayEnd;
    public long cashSales;
    public long walletSales;
    public long creditSales;
    public long totalSales;
    public long profit;
    public long expenses;
    public long vouchers;
    public long cashBalance;
    public long walletBalance;
    public String note = "";

    public Closing() {}
}

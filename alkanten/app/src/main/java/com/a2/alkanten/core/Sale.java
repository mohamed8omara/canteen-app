package com.a2.alkanten.core;

import java.util.ArrayList;
import java.util.List;

/** عملية بيع واحدة. method: كاش أو محفظة، والآجل بيتسجل على العميل. */
public final class Sale {
    public static final String CASH = "cash";
    public static final String WALLET = "wallet";
    public static final String CREDIT = "credit";

    public long id;
    public long customerId;
    public String customerName;
    public long at;
    public long total;
    public String method = CASH;
    public final List<SaleLine> lines = new ArrayList<>();

    public Sale(long id, long customerId, String customerName, long at, long total, String method) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName == null ? "" : customerName;
        this.at = at;
        this.total = total;
        this.method = method == null ? CASH : method;
    }

    public boolean isCredit() {
        return CREDIT.equals(method);
    }

    public int units() {
        int n = 0;
        for (SaleLine l : lines) n += l.qty;
        return n;
    }
}

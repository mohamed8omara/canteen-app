package com.a2.canteen.core;

import java.util.ArrayList;
import java.util.List;

/**
 * One trip to the counter. customerId == 0 means a cash sale; otherwise the
 * total goes on that customer's tab for the cycle.
 */
public final class Sale {
    public long id;
    public long customerId;
    public String customerName;
    public long at;
    public long total;
    public final List<SaleLine> lines = new ArrayList<>();

    public Sale(long id, long customerId, String customerName, long at, long total) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName == null ? "" : customerName;
        this.at = at;
        this.total = total;
    }

    public boolean isCredit() {
        return customerId != 0L;
    }

    public int units() {
        int n = 0;
        for (SaleLine l : lines) n += l.qty;
        return n;
    }
}

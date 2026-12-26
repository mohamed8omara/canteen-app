package com.a2.alkanten.core;

import java.util.ArrayList;
import java.util.List;

/** بون سحب: مبلغ خرج بغرض واسم شخص. */
public final class Voucher {
    public long id;
    public long at;
    public long amount;
    public String purpose;
    public String person;
    public String method = Sale.CASH;
    /** صور البون على الجهاز. */
    public final List<String> images = new ArrayList<>();

    public Voucher(long id, long at, long amount, String purpose, String person, String method) {
        this.id = id;
        this.at = at;
        this.amount = amount;
        this.purpose = purpose == null ? "" : purpose;
        this.person = person == null ? "" : person;
        this.method = method == null ? Sale.CASH : method;
    }
}

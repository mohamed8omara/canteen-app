package com.a2.canteen.core;

import java.util.ArrayList;
import java.util.List;

/** بون: cash taken out of the drawer, with a purpose and a person. */
public final class Voucher {
    public long id;
    public long at;
    public long amount;
    public String purpose;
    public String person;
    /** صور البون على الجهاز. */
    public final List<String> images = new ArrayList<>();

    public Voucher(long id, long at, long amount, String purpose, String person) {
        this.id = id;
        this.at = at;
        this.amount = amount;
        this.purpose = purpose == null ? "" : purpose;
        this.person = person == null ? "" : person;
    }
}

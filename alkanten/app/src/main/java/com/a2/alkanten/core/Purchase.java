package com.a2.alkanten.core;

import java.util.ArrayList;
import java.util.List;

/** فاتورة شراء من مورد، ببند بند. */
public final class Purchase {
    public long id;
    public long supplierId;
    public String supplierName;
    public long at;
    public long total;
    public long paid;
    public String method = Sale.CASH;
    public String invoiceNo = "";
    public String note = "";
    public final List<PurchaseLine> lines = new ArrayList<>();
    /** مسارات صور الفاتورة على الجهاز. */
    public final List<String> images = new ArrayList<>();

    public Purchase(long id, long supplierId, String supplierName, long at, long total, long paid, String method, String invoiceNo) {
        this.id = id;
        this.supplierId = supplierId;
        this.supplierName = supplierName == null ? "" : supplierName;
        this.at = at;
        this.total = total;
        this.paid = paid;
        this.method = method == null ? Sale.CASH : method;
        this.invoiceNo = invoiceNo == null ? "" : invoiceNo;
    }

    public long remaining() {
        return Math.max(0, total - paid);
    }
}

package com.a2.canteen.core;

import java.util.ArrayList;
import java.util.List;

/** One purchase invoice from a supplier. */
public final class Purchase {
    public long id;
    public long supplierId;
    public String supplierName;
    public long at;
    public long total;
    public final List<PurchaseLine> lines = new ArrayList<>();
    /** ملفات صور الفاتورة على الجهاز (JPEG مضغوط). */
    public final List<String> images = new ArrayList<>();

    public Purchase(long id, long supplierId, String supplierName, long at, long total) {
        this.id = id;
        this.supplierId = supplierId;
        this.supplierName = supplierName == null ? "" : supplierName;
        this.at = at;
        this.total = total;
    }
}

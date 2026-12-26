package com.a2.alkanten.core;

import java.util.ArrayList;
import java.util.List;

/** The basket of the sale screen: items go in one tap at a time. */
public final class Cart {

    private final List<SaleLine> lines = new ArrayList<>();

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public List<SaleLine> lines() {
        return lines;
    }

    /** Adds one piece of the item, snapshotting its price and cost. */
    public void add(Item item) {
        if (item == null) return;
        for (SaleLine l : lines) {
            if (l.itemId == item.id) {
                l.qty++;
                return;
            }
        }
        lines.add(new SaleLine(item.id, item.name, 1, item.price, item.cost));
    }

    /** Removes one piece; the line disappears at zero. */
    public void removeOne(long itemId) {
        for (int i = 0; i < lines.size(); i++) {
            SaleLine l = lines.get(i);
            if (l.itemId == itemId) {
                l.qty--;
                if (l.qty <= 0) lines.remove(i);
                return;
            }
        }
    }

    public int qtyOf(long itemId) {
        for (SaleLine l : lines) {
            if (l.itemId == itemId) return l.qty;
        }
        return 0;
    }

    public void clear() {
        lines.clear();
    }

    public int units() {
        int n = 0;
        for (SaleLine l : lines) n += l.qty;
        return n;
    }

    public int kinds() {
        return lines.size();
    }

    public long total() {
        long t = 0;
        for (SaleLine l : lines) t += l.total();
        return t;
    }
}

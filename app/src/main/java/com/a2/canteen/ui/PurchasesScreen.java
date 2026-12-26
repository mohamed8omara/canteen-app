package com.a2.canteen.ui;

import android.app.AlertDialog;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.canteen.MainActivity;
import com.a2.canteen.R;
import com.a2.canteen.core.ArabicDate;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.core.Money;
import com.a2.canteen.core.Purchase;
import com.a2.canteen.core.PurchaseLine;

import java.util.List;

/** فواتير الشراء المحفوظة، بصورها. */
public final class PurchasesScreen extends Screen {

    public PurchasesScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "فواتير الشراء";
    }

    @Override
    public String subtitle() {
        int n = purchases().size();
        return ArabicText.digits(n) + " " + ArabicText.plural(n, "فاتورة", "فاتورتين", "فواتير", "فاتورة");
    }

    @Override
    public int navIndex() {
        return 3;
    }

    private List<Purchase> purchases() {
        return store.purchasesBetween(0, Long.MAX_VALUE / 2);
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);
        List<Purchase> all = purchases();
        if (all.isEmpty()) {
            body.addView(Ui.empty(act, "مفيش فواتير شراء لسه. اعمل واحدة من تاب الأصناف."));
            return body;
        }
        for (final Purchase p : all) {
            LinearLayout card = Ui.card(act);
            card.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
            LinearLayout row = Ui.row(act);

            LinearLayout col = Ui.col(act);
            col.addView(Ui.t(act, p.supplierName.isEmpty() ? "من غير مورد" : p.supplierName,
                    13.5f, R.color.ink, true));
            String sub = ArabicDate.shortDate(p.at, null) + " · " + ArabicDate.time(p.at, null);
            if (!p.images.isEmpty()) {
                sub += " · " + ArabicText.digits(p.images.size()) + " صورة";
            }
            col.addView(Ui.t(act, sub, 10, R.color.faint, false));
            Ui.weighted(row, col, 1f);

            row.addView(Ui.t(act, Money.withCurrency(p.total), 15, R.color.ink, true));
            card.addView(row);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    show(p);
                }
            });
            body.addView(card);
        }
        return body;
    }

    private void show(Purchase p) {
        LinearLayout box = Ui.col(act);
        int pad = Ui.dp(act, 16);
        box.setPadding(pad, Ui.dp(act, 8), pad, Ui.dp(act, 4));

        for (PurchaseLine l : p.lines) {
            LinearLayout row = Ui.row(act);
            LinearLayout col = Ui.col(act);
            col.addView(Ui.t(act, l.itemName, 13, R.color.ink, true));
            col.addView(Ui.t(act, "ربح " + Money.format(l.unitMargin) + " للقطعة", 10, R.color.faint, false));
            Ui.weighted(row, col, 1f);
            row.addView(Ui.t(act, ArabicText.digits(l.qty) + " × " + Money.format(l.unitCost),
                    12, R.color.muted, true));
            row.addView(Ui.gap(act, 10));
            row.addView(Ui.t(act, Money.format(l.unitPrice), 12, R.color.green, true));
            box.addView(row);
            box.addView(Ui.divider(act));
        }
        TextView total = Ui.t(act, "الإجمالي " + Money.withCurrency(p.total), 13, R.color.ink, true);
        box.addView(total);

        box.addView(PhotoStrip.saved(act, p.images));
        if (p.images.isEmpty()) {
            box.addView(Ui.t(act, "الفاتورة دي من غير صور.", 10.5f, R.color.faint, false));
        }

        new AlertDialog.Builder(act)
                .setTitle(p.supplierName.isEmpty() ? "فاتورة شراء" : p.supplierName)
                .setView(box)
                .setPositiveButton("تمام", null)
                .show();
    }
}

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
import com.a2.canteen.core.Voucher;

import java.util.List;

/** البونات: المبلغ والغرض والشخص والصورة. */
public final class VouchersScreen extends Screen {

    public VouchersScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "البونات";
    }

    @Override
    public String subtitle() {
        List<Voucher> all = vouchers();
        long total = 0;
        for (Voucher v : all) total += v.amount;
        return ArabicText.digits(all.size()) + " بون · " + Money.withCurrency(total);
    }

    @Override
    public String actionLabel() {
        return "بون جديد";
    }

    @Override
    public void onAction() {
        Dialogs.voucher(act);
    }

    @Override
    public int navIndex() {
        return 4;
    }

    private List<Voucher> vouchers() {
        return store.vouchersBetween(0, Long.MAX_VALUE / 2);
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);
        List<Voucher> all = vouchers();
        if (all.isEmpty()) {
            body.addView(Ui.empty(act, "مفيش بونات لسه."));
            return body;
        }
        for (final Voucher v : all) {
            LinearLayout card = Ui.card(act);
            card.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
            LinearLayout row = Ui.row(act);

            LinearLayout col = Ui.col(act);
            col.addView(Ui.t(act, v.purpose.isEmpty() ? "بون" : v.purpose, 13.5f, R.color.ink, true));
            String sub = (v.person.isEmpty() ? "" : v.person + " · ")
                    + ArabicDate.shortDate(v.at, null) + " " + ArabicDate.time(v.at, null);
            if (!v.images.isEmpty()) {
                sub += " · " + ArabicText.digits(v.images.size()) + " صورة";
            }
            col.addView(Ui.t(act, sub, 10, R.color.faint, false));
            Ui.weighted(row, col, 1f);

            row.addView(Ui.t(act, "-" + Money.format(v.amount), 14.5f, R.color.red, true));
            card.addView(row);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v2) {
                    show(v);
                }
            });
            body.addView(card);
        }
        return body;
    }

    private void show(Voucher v) {
        LinearLayout box = Ui.col(act);
        int pad = Ui.dp(act, 16);
        box.setPadding(pad, Ui.dp(act, 8), pad, Ui.dp(act, 4));
        box.addView(Ui.t(act, "المبلغ: " + Money.withCurrency(v.amount), 13, R.color.ink, true));
        box.addView(Ui.t(act, "الغرض: " + v.purpose, 12, R.color.muted, false));
        box.addView(Ui.t(act, "الشخص: " + v.person, 12, R.color.muted, false));
        box.addView(Ui.t(act, ArabicDate.full(v.at, null) + " · " + ArabicDate.time(v.at, null),
                11, R.color.faint, false));
        if (v.images.isEmpty()) {
            TextView none = Ui.t(act, "البون ده من غير صورة.", 10.5f, R.color.faint, false);
            box.addView(none);
        } else {
            box.addView(PhotoStrip.saved(act, v.images));
        }
        new AlertDialog.Builder(act).setTitle("بون").setView(box).setPositiveButton("تمام", null).show();
    }
}

package com.a2.alkanten.ui;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.ArabicDate;
import com.a2.alkanten.core.Money;
import com.a2.alkanten.core.Sale;
import com.a2.alkanten.data.Store;

import java.util.List;

/** الخزنة والمحفظة: الأرصدة وكل حركة. */
public final class DrawerScreen extends Screen {

    public DrawerScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "الخزنة";
    }

    @Override
    public IconView.Kind rightIcon() {
        return IconView.Kind.SAFE;
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);

        LinearLayout row = Ui.row(act);
        row.addView(balanceCard("الكاش في الدرج", store.cashBalance(), R.color.blue,
                IconView.Kind.CASH), weight());
        row.addView(Ui.gap(act, 10));
        row.addView(balanceCard("المحفظة", store.walletBalance(), R.color.green,
                IconView.Kind.WALLET), weight());
        Ui.margin(row, 0, 0, 0, 12);
        body.addView(row);

        LinearLayout actions = Ui.row(act);
        actions.addView(smallAction("مصروف", IconView.Kind.COINS, new Runnable() {
            public void run() {
                ExpensesScreen.add(act);
            }
        }), weight());
        actions.addView(Ui.gap(act, 8));
        actions.addView(smallAction("بون", IconView.Kind.RECEIPT, new Runnable() {
            public void run() {
                VouchersScreen.add(act);
            }
        }), weight());
        actions.addView(Ui.gap(act, 8));
        actions.addView(smallAction("إقفال اليوم", IconView.Kind.CHECK, new Runnable() {
            public void run() {
                act.push(new ClosingScreen(act));
            }
        }), weight());
        Ui.margin(actions, 0, 0, 0, 14);
        body.addView(actions);

        body.addView(Ui.section(act, "آخر الحركات"));
        List<Store.Movement> moves = store.movements(40);
        if (moves.isEmpty()) {
            body.addView(Ui.empty(act, "مفيش حركات لسه."));
            return body;
        }
        for (Store.Movement m : moves) {
            body.addView(movementRow(m));
        }
        return body;
    }

    private LinearLayout.LayoutParams weight() {
        return new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
    }

    private View balanceCard(String label, long amount, int colorRes, IconView.Kind icon) {
        LinearLayout c = Ui.col(act);
        c.setBackground(Ui.round(act, colorRes, 18));
        c.setPadding(Ui.dp(act, 14), Ui.dp(act, 14), Ui.dp(act, 14), Ui.dp(act, 14));
        c.setElevation(Ui.dp(act, 2));
        c.addView(IconView.of(act, icon, 0xCCFFFFFF, 24));
        TextView l = Ui.white(act, label, 12, true);
        l.setPadding(0, Ui.dp(act, 8), 0, 0);
        c.addView(l);
        c.addView(Ui.white(act, Money.format(amount), 23, true));
        c.addView(Ui.white(act, "جنيه", 11, false));
        return c;
    }

    private View smallAction(String label, IconView.Kind icon, final Runnable action) {
        LinearLayout box = Ui.col(act);
        box.setBackground(Ui.round(act, R.color.surface, 14));
        box.setGravity(Gravity.CENTER);
        box.setPadding(0, Ui.dp(act, 12), 0, Ui.dp(act, 10));
        box.setElevation(Ui.dp(act, 1));
        box.addView(IconView.of(act, icon, Ui.color(act, R.color.primary), 24));
        TextView t = Ui.t(act, label, 11.5f, R.color.ink, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, Ui.dp(act, 6), 0, 0);
        box.addView(t);
        box.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                action.run();
            }
        });
        return box;
    }

    private View movementRow(Store.Movement m) {
        LinearLayout card = Ui.card(act);
        card.setPadding(Ui.dp(act, 12), Ui.dp(act, 9), Ui.dp(act, 12), Ui.dp(act, 9));
        LinearLayout row = Ui.row(act);
        LinearLayout mid = Ui.col(act);
        mid.addView(Ui.t(act, m.title.isEmpty() ? m.kind : m.title, 13, R.color.ink, true));
        mid.addView(Ui.t(act, m.kind, 10.5f, R.color.primary, true));
        mid.addView(Ui.t(act, ArabicDate.shortDate(m.at, null) + " · " + ArabicDate.time(m.at, null)
                        + " · " + (Sale.WALLET.equals(m.method) ? "محفظة" : "كاش"),
                10.5f, R.color.faint, false));
        Ui.weighted(row, mid, 1f);
        row.addView(Ui.t(act, (m.amount >= 0 ? "+" : "-") + Money.format(Math.abs(m.amount)),
                14, m.amount >= 0 ? R.color.green : R.color.red, true));
        card.addView(row);
        return card;
    }
}

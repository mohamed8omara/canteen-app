package com.a2.alkanten.ui;

import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.ArabicDate;
import com.a2.alkanten.core.Closing;
import com.a2.alkanten.core.Ledger;
import com.a2.alkanten.core.Money;

/** إقفال اليوم: أرقام اليوم والرصيد النهائي. */
public final class ClosingScreen extends Screen {

    public ClosingScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "إقفال اليوم";
    }

    @Override
    public IconView.Kind rightIcon() {
        return IconView.Kind.CHECK;
    }

    private long todayStart() {
        return ArabicDate.startOfDay(System.currentTimeMillis(), null);
    }

    @Override
    public View buildBody() {
        long start = todayStart();
        long end = ArabicDate.endOfDay(System.currentTimeMillis(), null);
        Closing done = store.closingForDay(start);

        LinearLayout body = Ui.col(act);

        if (done != null) {
            LinearLayout check = Ui.col(act);
            check.setGravity(Gravity.CENTER);
            FrameLayout circle = new FrameLayout(act);
            circle.setBackground(Ui.round(act, R.color.green, 34));
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.dp(act, 40), Ui.dp(act, 40));
            lp.gravity = Gravity.CENTER;
            circle.addView(IconView.of(act, IconView.Kind.CHECK, 0xFFFFFFFF, 40), lp);
            check.addView(circle, new LinearLayout.LayoutParams(Ui.dp(act, 68), Ui.dp(act, 68)));
            TextView ok = Ui.t(act, "تم إقفال اليوم بنجاح", 18, R.color.green, true);
            ok.setGravity(Gravity.CENTER);
            ok.setPadding(0, Ui.dp(act, 10), 0, 0);
            check.addView(ok);
            TextView date = Ui.t(act, ArabicDate.full(done.at, null), 13, R.color.ink, true);
            date.setGravity(Gravity.CENTER);
            date.setPadding(0, Ui.dp(act, 4), 0, Ui.dp(act, 14));
            check.addView(date);
            body.addView(check);

            body.addView(dayCard(done.cashSales, done.walletSales, done.creditSales,
                    done.totalSales, done.profit));
            body.addView(balanceCard(done.cashBalance, done.walletBalance));
            body.addView(history());
            return body;
        }

        Ledger.Summary sum = store.summary(start, end);
        LinearLayout head = Ui.card(act);
        head.setGravity(Gravity.CENTER);
        TextView title = Ui.t(act, "مراجعة أرقام النهارده", 15, R.color.ink, true);
        title.setGravity(Gravity.CENTER);
        head.addView(title);
        TextView date = Ui.t(act, ArabicDate.full(System.currentTimeMillis(), null), 12,
                R.color.muted, false);
        date.setGravity(Gravity.CENTER);
        head.addView(date);
        body.addView(head);

        body.addView(dayCard(sum.cashSales, sum.walletSales, sum.creditSales, sum.sales, sum.profit));
        body.addView(balanceCard(store.cashBalance(), store.walletBalance()));

        TextView note = Ui.t(act, "بعد الإقفال بنحفظ صورة من أرقام اليوم وأرصدة الخزنة والمحفظة.",
                11.5f, R.color.muted, false);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, Ui.dp(act, 8), 0, 0);
        body.addView(note);
        body.addView(history());
        return body;
    }

    /** آخر أيام مقفولة — عشان محمد يشوف الأرقام بتتحرك يوم بيوم. */
    private View history() {
        java.util.List<Closing> past = store.closings(6);
        if (past.isEmpty()) return Ui.vgap(act, 1);
        LinearLayout box = Ui.col(act);
        box.addView(Ui.section(act, "آخر الإقفالات"));
        for (Closing k : past) {
            LinearLayout card = Ui.card(act);
            card.setPadding(Ui.dp(act, 12), Ui.dp(act, 9), Ui.dp(act, 12), Ui.dp(act, 9));
            LinearLayout row = Ui.row(act);
            LinearLayout mid = Ui.col(act);
            mid.addView(Ui.t(act, ArabicDate.dayMonthYear(k.at, null), 13, R.color.ink, true));
            mid.addView(Ui.t(act, "مبيعات " + Money.withCurrency(k.totalSales)
                    + " · ربح " + Money.withCurrency(k.profit), 10.5f, R.color.faint, false));
            Ui.weighted(row, mid, 1f);
            row.addView(Ui.t(act, "درج " + Money.format(k.cashBalance), 12, R.color.blue, true));
            card.addView(row);
            box.addView(card);
        }
        return box;
    }

    private View dayCard(long cash, long wallet, long credit, long total, long profit) {
        LinearLayout card = Ui.card(act);
        card.addView(row("مبيعات نقدية", cash, R.color.ink, false));
        card.addView(Ui.divider(act));
        card.addView(row("مبيعات محفظة", wallet, R.color.ink, false));
        card.addView(Ui.divider(act));
        card.addView(row("إجمالي المبيعات", total, R.color.ink, true));
        if (credit != 0) {
            card.addView(Ui.divider(act));
            card.addView(row("مبيعات آجلة", credit, R.color.muted, false));
        }
        card.addView(Ui.divider(act));
        card.addView(row("أرباح اليوم", profit, R.color.green, true));
        return card;
    }

    private View row(String label, long amount, int colorRes, boolean bold) {
        LinearLayout r = Ui.row(act);
        r.setPadding(0, Ui.dp(act, 6), 0, Ui.dp(act, 6));
        r.addView(Ui.t(act, label, bold ? 14 : 13, R.color.ink, bold));
        r.addView(Ui.spacer(act));
        r.addView(Ui.t(act, Money.withCurrency(amount), bold ? 15 : 13.5f, colorRes, true));
        return r;
    }

    private View balanceCard(long cash, long wallet) {
        LinearLayout card = Ui.card(act);
        TextView title = Ui.t(act, "الرصيد النهائي", 13, R.color.ink, true);
        title.setGravity(Gravity.CENTER);
        card.addView(title);

        LinearLayout row = Ui.row(act);
        row.addView(box("الكاش", cash, IconView.Kind.CASH), weight());
        row.addView(Ui.gap(act, 10));
        row.addView(box("المحفظة", wallet, IconView.Kind.WALLET), weight());
        Ui.margin(row, 0, 10, 0, 0);
        card.addView(row);
        return card;
    }

    private LinearLayout.LayoutParams weight() {
        return new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
    }

    private View box(String label, long amount, IconView.Kind icon) {
        LinearLayout b = Ui.col(act);
        b.setBackground(Ui.round(act, R.color.field, 14));
        b.setGravity(Gravity.CENTER);
        b.setPadding(Ui.dp(act, 8), Ui.dp(act, 12), Ui.dp(act, 8), Ui.dp(act, 12));
        b.addView(IconView.of(act, icon, Ui.color(act, R.color.primary), 22));
        TextView l = Ui.t(act, label, 12, R.color.ink, true);
        l.setGravity(Gravity.CENTER);
        l.setPadding(0, Ui.dp(act, 6), 0, 0);
        b.addView(l);
        TextView v = Ui.t(act, Money.withCurrency(amount), 15, R.color.green, true);
        v.setGravity(Gravity.CENTER);
        b.addView(v);
        return b;
    }

    @Override
    public View bottomBar() {
        long start = todayStart();
        LinearLayout bar = Ui.row(act);
        if (store.closingForDay(start) != null) {
            LinearLayout report = Ui.iconButton(act, IconView.Kind.CHART, "عرض التقرير التفصيلي", R.color.primary);
            report.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    act.push(new ReportsScreen(act));
                }
            });
            Ui.weighted(bar, report, 1f);
        } else {
            LinearLayout close = Ui.iconButton(act, IconView.Kind.CHECK, "تأكيد إقفال اليوم", R.color.green);
            close.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirm();
                }
            });
            Ui.weighted(bar, close, 1f);
        }
        return bar;
    }

    private void confirm() {
        final long start = todayStart();
        final long end = ArabicDate.endOfDay(System.currentTimeMillis(), null);
        final Ledger.Summary sum = store.summary(start, end);
        Dialogs.confirm(act, "تأكيد إقفال اليوم",
                "هيتحفظ إقفال النهارده:\n"
                        + "المبيعات " + Money.withCurrency(sum.sales)
                        + " · الأرباح " + Money.withCurrency(sum.profit) + "\n"
                        + "الدرج " + Money.withCurrency(store.cashBalance())
                        + " · المحفظة " + Money.withCurrency(store.walletBalance())
                        + "\n\nبعد الإقفال تقدر تعرض تقرير اليوم من نفس الشاشة.",
                new Dialogs.OnYes() {
                    @Override
                    public void onYes() {
                        save(start, end, sum);
                    }
                });
    }

    private void save(long start, long end, Ledger.Summary sum) {
        Closing c = new Closing();
        c.at = System.currentTimeMillis();
        c.dayStart = start;
        c.dayEnd = end;
        c.cashSales = sum.cashSales;
        c.walletSales = sum.walletSales;
        c.creditSales = sum.creditSales;
        c.totalSales = sum.sales;
        c.profit = sum.profit;
        c.expenses = sum.expenses;
        c.vouchers = sum.vouchers;
        c.cashBalance = store.cashBalance();
        c.walletBalance = store.walletBalance();
        store.saveClosing(c);
        act.toast("تم إقفال اليوم");
        refresh();
    }
}

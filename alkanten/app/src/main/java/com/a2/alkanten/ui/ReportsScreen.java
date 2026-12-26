package com.a2.alkanten.ui;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.ArabicDate;
import com.a2.alkanten.core.ArabicText;
import com.a2.alkanten.core.Ledger;
import com.a2.alkanten.core.Money;
import com.a2.alkanten.data.PdfExport;

import java.util.Calendar;
import java.util.List;

/** التقارير والإحصائيات: اليوم / الشهر / السنة. */
public final class ReportsScreen extends Screen {

    private static final int TODAY = 0;
    private static final int MONTH = 1;
    private static final int YEAR = 2;

    private final int period;

    public ReportsScreen(MainActivity act) {
        this(act, TODAY);
    }

    public ReportsScreen(MainActivity act, int period) {
        super(act);
        this.period = period;
    }

    @Override
    public String title() {
        return "التقارير والإحصائيات";
    }

    @Override
    public IconView.Kind rightIcon() {
        return IconView.Kind.CHART;
    }

    private long[] range() {
        long now = System.currentTimeMillis();
        if (period == MONTH) {
            return new long[]{ArabicDate.startOfMonth(now, null), now};
        }
        if (period == YEAR) {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(now);
            c.set(Calendar.DAY_OF_YEAR, 1);
            c.set(Calendar.HOUR_OF_DAY, 0);
            c.set(Calendar.MINUTE, 0);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            return new long[]{c.getTimeInMillis(), now};
        }
        return new long[]{ArabicDate.startOfDay(now, null), ArabicDate.endOfDay(now, null)};
    }

    @Override
    public View buildBody() {
        long[] r = range();
        long from = r[0];
        long to = r[1];

        LinearLayout body = Ui.col(act);
        body.addView(tabs());

        Ledger.Summary sum = store.summary(from, to);

        LinearLayout profitCard = Ui.card(act);
        TextView title = Ui.t(act, "أرباح " + label() + ": " + Money.withCurrency(sum.profit),
                17, R.color.green, true);
        title.setGravity(Gravity.CENTER);
        profitCard.addView(title);
        body.addView(profitCard);

        // المبيعات بتتقسم لـ: تكلفة البضاعة + مصروفات وبونات + أرباح.
        LinearLayout chartCard = Ui.card(act);
        LinearLayout row = Ui.row(act);
        PieChart pie = new PieChart(act);
        long outgoings = sum.expenses + sum.vouchers;
        pie.set(sum.cost, outgoings, sum.profit);
        row.addView(pie, new LinearLayout.LayoutParams(Ui.dp(act, 150), Ui.dp(act, 150)));
        row.addView(Ui.gap(act, 10));
        LinearLayout legend = Ui.col(act);
        legend.addView(legendRow("تكلفة البضاعة", R.color.blue, sum.cost));
        legend.addView(legendRow("مصروفات وبونات", R.color.orange, outgoings));
        legend.addView(legendRow("أرباح", R.color.green, sum.profit));
        Ui.weighted(row, legend, 1f);
        chartCard.addView(row);
        body.addView(chartCard);

        LinearLayout numbers = Ui.card(act);
        numbers.addView(numberRow("إجمالي المبيعات", sum.sales, R.color.ink));
        numbers.addView(numberRow("مبيعات كاش", sum.cashSales, R.color.ink));
        numbers.addView(numberRow("مبيعات محفظة", sum.walletSales, R.color.ink));
        numbers.addView(numberRow("مبيعات آجلة", sum.creditSales, R.color.ink));
        numbers.addView(numberRow("تكلفة البضاعة", sum.cost, R.color.muted));
        numbers.addView(numberRow("المصروفات", sum.expenses, R.color.red));
        numbers.addView(numberRow("البونات", sum.vouchers, R.color.red));
        numbers.addView(numberRow("المشتريات", sum.purchases, R.color.muted));
        body.addView(numbers);

        body.addView(Ui.section(act, "الحسابات دلوقتي"));
        LinearLayout accounts = Ui.card(act);
        accounts.addView(numberRow("اللي على العملاء (تقريشة)", store.totalOwed(), R.color.red));
        accounts.addView(numberRow("اللي للموردين", store.totalSupplierDue(), R.color.red));
        accounts.addView(numberRow("رصيد الدرج", store.cashBalance(), R.color.ink));
        accounts.addView(numberRow("رصيد المحفظة", store.walletBalance(), R.color.ink));
        body.addView(accounts);

        body.addView(Ui.section(act, "أكثر الأصناف مبيعاً"));
        List<Ledger.ItemProfit> top = store.topItems(from, to, 5);
        if (top.isEmpty()) {
            body.addView(Ui.empty(act, "مفيش مبيعات في الفترة دي."));
        } else {
            long max = 1;
            for (Ledger.ItemProfit p : top) max = Math.max(max, p.qty);
            LinearLayout card = Ui.card(act);
            for (Ledger.ItemProfit p : top) card.addView(bar(p, max));
            body.addView(card);
        }
        return body;
    }

    private String label() {
        return period == MONTH ? "الشهر" : (period == YEAR ? "السنة" : "اليوم");
    }

    private View tabs() {
        LinearLayout box = Ui.row(act);
        box.setBackground(Ui.round(act, R.color.field, 12));
        box.setPadding(Ui.dp(act, 4), Ui.dp(act, 4), Ui.dp(act, 4), Ui.dp(act, 4));
        box.addView(tab("اليوم", TODAY), weight());
        box.addView(Ui.gap(act, 6));
        box.addView(tab("الشهر", MONTH), weight());
        box.addView(Ui.gap(act, 6));
        box.addView(tab("السنة", YEAR), weight());
        Ui.margin(box, 0, 0, 0, 12);
        return box;
    }

    private LinearLayout.LayoutParams weight() {
        return new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
    }

    private View tab(String text, final int which) {
        boolean active = period == which;
        TextView v = Ui.t(act, text, 13, active ? R.color.white : R.color.muted, true);
        v.setGravity(Gravity.CENTER);
        v.setPadding(0, Ui.dp(act, 9), 0, Ui.dp(act, 9));
        if (active) {
            v.setBackground(Ui.round(act, R.color.primary, 10));
        }
        v.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                act.replace(new ReportsScreen(act, which));
            }
        });
        return v;
    }

    private View legendRow(String label, int colorRes, long amount) {
        LinearLayout row = Ui.row(act);
        row.setPadding(0, Ui.dp(act, 5), 0, Ui.dp(act, 5));
        View dot = new View(act);
        dot.setBackground(Ui.round(act, colorRes, 6));
        dot.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 12), Ui.dp(act, 12)));
        row.addView(dot);
        TextView l = Ui.t(act, "  " + label, 12, R.color.ink, true);
        Ui.weighted(row, l, 1f);
        row.addView(Ui.t(act, Money.format(amount), 12, R.color.muted, true));
        return row;
    }

    private View numberRow(String label, long amount, int colorRes) {
        LinearLayout row = Ui.row(act);
        row.setPadding(0, Ui.dp(act, 6), 0, Ui.dp(act, 6));
        row.addView(Ui.t(act, label, 12.5f, R.color.muted, false));
        row.addView(Ui.spacer(act));
        row.addView(Ui.t(act, Money.withCurrency(amount), 13, colorRes, true));
        return row;
    }

    private View bar(Ledger.ItemProfit p, long max) {
        LinearLayout box = Ui.col(act);
        box.setPadding(0, Ui.dp(act, 6), 0, Ui.dp(act, 6));
        LinearLayout top = Ui.row(act);
        top.addView(Ui.t(act, p.name, 12.5f, R.color.ink, true));
        top.addView(Ui.spacer(act));
        top.addView(Ui.t(act, ArabicText.digits(p.qty) + " قطعة", 11, R.color.muted, true));
        box.addView(top);

        LinearLayout track = Ui.row(act);
        track.setBackground(Ui.round(act, R.color.field, 6));
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(act, 10));
        track.setLayoutParams(tp);
        View fill = new View(act);
        fill.setBackground(Ui.round(act, R.color.primary, 6));
        float ratio = Math.max(0.06f, Math.min(1f, p.qty / (float) max));
        track.addView(fill, new LinearLayout.LayoutParams(0, Ui.dp(act, 10), ratio));
        track.addView(new View(act), new LinearLayout.LayoutParams(0, Ui.dp(act, 10), 1f - ratio));
        Ui.margin(track, 0, 4, 0, 0);
        box.addView(track);
        return box;
    }

    @Override
    public View bottomBar() {
        LinearLayout bar = Ui.row(act);
        LinearLayout share = Ui.iconButton(act, IconView.Kind.SHARE, "مشاركة التقرير", R.color.primary_light);
        ((TextView) share.getChildAt(1)).setTextColor(Ui.color(act, R.color.primary));
        share.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                long[] r = range();
                Ledger.Summary s = store.summary(r[0], r[1]);
                StringBuilder text = new StringBuilder();
                text.append("الكانتين — تقرير ").append(label()).append("\n");
                text.append("المبيعات: ").append(Money.withCurrency(s.sales)).append("\n");
                text.append("كاش: ").append(Money.withCurrency(s.cashSales))
                        .append(" · محفظة: ").append(Money.withCurrency(s.walletSales)).append("\n");
                text.append("آجل: ").append(Money.withCurrency(s.creditSales)).append("\n");
                text.append("الأرباح: ").append(Money.withCurrency(s.profit)).append("\n");
                text.append("المصروفات: ").append(Money.withCurrency(s.expenses)).append("\n");
                text.append("البونات: ").append(Money.withCurrency(s.vouchers)).append("\n");
                text.append("رصيد الدرج: ").append(Money.withCurrency(store.cashBalance())).append("\n");
                text.append("رصيد المحفظة: ").append(Money.withCurrency(store.walletBalance()));
                act.shareText("تقرير الكانتين", text.toString());
            }
        });
        LinearLayout pdf = Ui.iconButton(act, IconView.Kind.RECEIPT, "تصدير PDF", R.color.primary);
        pdf.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialogs.period(act, store.cycleStartDay(), new Dialogs.OnPeriod() {
                    @Override
                    public void onPeriod(long from, long to, String label) {
                        java.io.File file = PdfExport.accountsReport(act, store, from, to, label);
                        if (file == null) {
                            act.toast("مش قادر أطلّع الملف");
                            return;
                        }
                        PdfExport.share(act, file);
                    }
                });
            }
        });
        Ui.weighted(bar, share, 1f);
        bar.addView(Ui.gap(act, 8));
        Ui.weighted(bar, pdf, 1f);
        return bar;
    }
}

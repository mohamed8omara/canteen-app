package com.a2.canteen.ui;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.canteen.MainActivity;
import com.a2.canteen.R;
import com.a2.canteen.core.ArabicDate;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.core.Cycle;
import com.a2.canteen.core.Ledger;
import com.a2.canteen.core.Money;

import java.util.ArrayList;
import java.util.List;

/** التقارير: الدورة الحالية، الشهر، أو فترة، وأرباح الأصناف. */
public final class ReportsScreen extends Screen {

    private int mode = 0; // 0 = الدورة، 1 = الشهر، 2 = فترة
    private long customFrom;
    private long customTo;

    public ReportsScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "التقارير";
    }

    @Override
    public String subtitle() {
        long now = System.currentTimeMillis();
        int startDay = store.cycleStartDay();
        if (mode == 1) {
            return "شهر " + ArabicDate.shortDate(ArabicDate.startOfMonth(now, null), null);
        }
        if (mode == 2) {
            if (customFrom == 0) return "اختار الفترة";
            return ArabicDate.shortDate(customFrom, null) + " → " + ArabicDate.shortDate(customTo, null);
        }
        return "دورة " + ArabicDate.shortDate(Cycle.startOfCycle(now, startDay, null), null)
                + " → " + ArabicDate.shortDate(Cycle.endOfCycle(now, startDay, null), null);
    }

    @Override
    public String actionLabel() {
        return "فترة";
    }

    @Override
    public void onAction() {
        Dialogs.rangePicker(act, new Dialogs.RangePick() {
            @Override
            public void onRange(long from, long to) {
                mode = 2;
                customFrom = from;
                customTo = to;
                refresh();
            }
        });
    }

    @Override
    public int navIndex() {
        return 4;
    }

    private long[] range() {
        long now = System.currentTimeMillis();
        int startDay = store.cycleStartDay();
        if (mode == 1) {
            long start = ArabicDate.startOfMonth(now, null);
            return new long[]{start, ArabicDate.addDays(start, 31, null)};
        }
        if (mode == 2 && customFrom != 0) {
            return new long[]{customFrom, customTo};
        }
        return new long[]{Cycle.startOfCycle(now, startDay, null), Cycle.endOfCycle(now, startDay, null)};
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);

        LinearLayout segments = Ui.row(act);
        segments.setPadding(0, 0, 0, Ui.dp(act, 10));
        String[] labels = {"الدورة الحالية", "الشهر ده", "فترة"};
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            TextView seg = Ui.t(act, labels[i], 11.5f,
                    mode == i ? R.color.surface : R.color.green, true);
            seg.setGravity(Gravity.CENTER);
            seg.setPadding(Ui.dp(act, 4), Ui.dp(act, 8), Ui.dp(act, 4), Ui.dp(act, 8));
            if (mode == i) {
                seg.setBackground(Ui.round(act, R.color.green, 12));
            } else {
                seg.setBackground(Ui.outlined(act, R.color.surface, 12, R.color.green));
            }
            seg.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    mode = index;
                    refresh();
                }
            });
            Ui.weighted(segments, seg, 1f);
            if (i < labels.length - 1) segments.addView(Ui.gap(act, 8));
        }
        body.addView(segments);

        long[] r = range();
        Ledger.Summary sum = store.summary(r[0], r[1]);

        LinearLayout row1 = Ui.row(act);
        row1.setPadding(0, 0, 0, Ui.dp(act, 9));
        row1.addView(smallCard("مبيعات", Money.format(sum.sales), R.color.ink));
        row1.addView(Ui.gap(act, 10));
        row1.addView(smallCard("أرباح", Money.format(sum.profit), R.color.green));
        body.addView(row1);

        LinearLayout row2 = Ui.row(act);
        row2.setPadding(0, 0, 0, Ui.dp(act, 9));
        row2.addView(smallCard("مصروفات", Money.format(sum.expenses), R.color.red));
        row2.addView(Ui.gap(act, 10));
        row2.addView(smallCard("بون", Money.format(sum.vouchers), R.color.red));
        body.addView(row2);

        // أرباح الأصناف
        List<Ledger.ItemProfit> profits = Ledger.profitByItem(store.saleLines(r[0], r[1]));
        body.addView(Ui.section(act, "أعلى ٤ أصناف ربحًا"));

        LinearLayout head = Ui.row(act);
        head.setPadding(Ui.dp(act, 14), 0, Ui.dp(act, 14), Ui.dp(act, 6));
        Ui.weighted(head, Ui.t(act, "الصنف", 10.5f, R.color.muted, true), 1f);
        head.addView(col("اتباع"));
        head.addView(col("مبيعات"));
        head.addView(col("ربح"));
        body.addView(head);

        if (profits.isEmpty()) {
            body.addView(Ui.empty(act, "مفيش مبيعات في الفترة دي."));
        } else {
            List<Ledger.ItemProfit> top = new ArrayList<>(profits.subList(0, Math.min(4, profits.size())));
            for (Ledger.ItemProfit p : top) {
                LinearLayout card = Ui.card(act);
                card.setPadding(Ui.dp(act, 14), Ui.dp(act, 9), Ui.dp(act, 14), Ui.dp(act, 9));
                LinearLayout row = Ui.row(act);
                Ui.weighted(row, Ui.t(act, p.name, 12.5f, R.color.ink, true), 1f);
                row.addView(value(ArabicText.digits(p.qty), R.color.muted));
                row.addView(value(Money.format(p.sales), R.color.muted));
                row.addView(value(Money.format(p.profit), R.color.green));
                card.addView(row);
                body.addView(card);
            }
        }
        TextView vouchers = Ui.button(act, "كل البونات", false);
        vouchers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.push(new VouchersScreen(act));
            }
        });
        LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        vp.topMargin = Ui.dp(act, 10);
        vouchers.setLayoutParams(vp);
        body.addView(vouchers);

        body.addView(Ui.t(act, "المجاميع فوق لكل الأصناف (" + ArabicText.digits(profits.size())
                + " " + ArabicText.plural(profits.size(), "صنف", "صنفين", "أصناف", "صنف")
                + ")، والقايمة دي أعلى ٤ بس.", 10, R.color.faint, false));
        return body;
    }

    private View smallCard(String label, String value, int colorRes) {
        LinearLayout card = Ui.card(act);
        card.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
        card.addView(Ui.t(act, label, 11, R.color.muted, true));
        card.addView(Ui.t(act, value, 19, colorRes, true));
        card.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return card;
    }

    private TextView col(String text) {
        TextView v = Ui.t(act, text, 10.5f, R.color.muted, true);
        v.setGravity(Gravity.CENTER);
        v.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 62),
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return v;
    }

    private TextView value(String text, int colorRes) {
        TextView v = Ui.t(act, text, 12.5f, colorRes, true);
        v.setGravity(Gravity.CENTER);
        v.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 62),
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return v;
    }
}

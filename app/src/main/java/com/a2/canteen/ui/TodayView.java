package com.a2.canteen.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.a2.canteen.R;
import com.a2.canteen.core.ArabicDate;
import com.a2.canteen.core.Expense;
import com.a2.canteen.core.Money;
import com.a2.canteen.core.Report;
import com.a2.canteen.core.Sale;
import com.a2.canteen.data.Db;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Today at a glance: money in, money out, and every operation of the day. */
public class TodayView extends LinearLayout implements Refreshable {

    public interface Host {
        void onDataChanged();

        void toast(CharSequence message, CharSequence actionLabel, Runnable action);
    }

    private final Db db;
    private final Palette p;
    private final Host host;

    private TextView dateLine;
    private TextView incomeValue;
    private TextView expenseValue;
    private TextView netValue;
    private LinearLayout opsList;

    public TodayView(Context c, Db db, Palette p, Host host) {
        super(c);
        this.db = db;
        this.p = p;
        this.host = host;
        setOrientation(VERTICAL);
        setLayoutParams(new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        build();
    }

    private Context ctx() {
        return getContext();
    }

    private String str(int id, Object... args) {
        return args.length == 0 ? ctx().getString(id) : ctx().getString(id, args);
    }

    private void build() {
        ScrollView scroll = new ScrollView(ctx());
        scroll.setFillViewport(true);
        scroll.setLayoutParams(new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout body = Ui.column(ctx());
        body.setPadding(Ui.dp(ctx(), 16), Ui.dp(ctx(), 8), Ui.dp(ctx(), 16), Ui.dp(ctx(), 12));

        dateLine = Ui.text(ctx(), "", 13, p.textMuted);
        dateLine.setPadding(0, 0, 0, Ui.dp(ctx(), 10));
        body.addView(dateLine);

        LinearLayout stats = Ui.row(ctx());
        stats.setLayoutParams(Ui.lpMatchWrap());
        incomeValue = statCard(stats, R.string.today_income, p.income);
        expenseValue = statCard(stats, R.string.today_expense, p.expense);
        netValue = statCard(stats, R.string.today_net, p.primary);
        body.addView(stats);

        body.addView(Ui.spacer(ctx(), 14));

        LinearLayout header = Ui.row(ctx());
        TextView title = Ui.bold(ctx(), str(R.string.today_ops), 16, p.text);
        title.setLayoutParams(Ui.lpWeight(1));
        header.addView(title);
        TextView addExpense = Ui.bold(ctx(), str(R.string.add_expense), 13, p.primary);
        addExpense.setPadding(Ui.dp(ctx(), 10), Ui.dp(ctx(), 6), Ui.dp(ctx(), 10), Ui.dp(ctx(), 6));
        addExpense.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                ExpenseDialog.show(ctx(), p, db, new ExpenseDialog.Done() {
                    @Override
                    public void onSaved(long amount) {
                        host.onDataChanged();
                        refresh();
                        host.toast(str(R.string.expense_done, Money.withCurrency(amount)), null, null);
                    }
                });
            }
        });
        header.addView(addExpense);
        body.addView(header);
        body.addView(Ui.spacer(ctx(), 6));

        opsList = Ui.column(ctx());
        body.addView(opsList);

        scroll.addView(body);
        addView(scroll);
    }

    private TextView statCard(LinearLayout parent, int labelId, int valueColor) {
        LinearLayout card = Ui.card(ctx(), p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(Ui.dp(ctx(), 3), 0, Ui.dp(ctx(), 3), 0);
        card.setLayoutParams(lp);
        TextView label = Ui.text(ctx(), str(labelId), 11.5f, p.textMuted);
        label.setSingleLine(true);
        card.addView(label);
        TextView value = Ui.bold(ctx(), Money.withCurrency(0), 16, valueColor);
        value.setPadding(0, Ui.dp(ctx(), 4), 0, 0);
        card.addView(value);
        parent.addView(card);
        return value;
    }

    @Override
    public void refresh() {
        long now = System.currentTimeMillis();
        long from = ArabicDate.startOfDay(now, null);
        long to = ArabicDate.endOfDay(now, null);
        List<Sale> sales = db.salesBetween(from, to, null);
        List<Expense> expenses = db.expensesBetween(from, to);
        Report.Result r = Report.build(sales, expenses, null);

        dateLine.setText(ArabicDate.full(now, null));
        incomeValue.setText(Money.withCurrency(r.income));
        expenseValue.setText(Money.withCurrency(r.expense));
        netValue.setText(Money.withCurrency(r.net()));
        netValue.setTextColor(r.net() < 0 ? p.expense : p.income);

        opsList.removeAllViews();
        if (sales.isEmpty() && expenses.isEmpty()) {
            TextView empty = Ui.text(ctx(), str(R.string.no_ops), 14, p.textMuted);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, Ui.dp(ctx(), 24), 0, 0);
            opsList.addView(empty);
            return;
        }
        List<Op> ops = new ArrayList<>();
        for (Sale s : sales) ops.add(Op.sale(s));
        for (Expense e : expenses) ops.add(Op.expense(e));
        Collections.sort(ops, new Comparator<Op>() {
            @Override
            public int compare(Op a, Op b) {
                return Long.compare(b.ts, a.ts);
            }
        });
        for (Op op : ops) {
            opsList.addView(opRow(op));
        }
    }

    private View opRow(final Op op) {
        LinearLayout row = Ui.row(ctx());
        row.setBackground(Ui.round(ctx(), p.surface, 14));
        row.setPadding(Ui.dp(ctx(), 12), Ui.dp(ctx(), 10), Ui.dp(ctx(), 12), Ui.dp(ctx(), 10));
        LinearLayout.LayoutParams lp = Ui.lpMatchWrap();
        lp.bottomMargin = Ui.dp(ctx(), 6);
        row.setLayoutParams(lp);

        TextView time = Ui.text(ctx(), ArabicDate.time(op.ts, null), 12, p.textMuted);
        time.setWidth(Ui.dp(ctx(), 62));
        row.addView(time);

        LinearLayout texts = Ui.column(ctx());
        texts.setLayoutParams(Ui.lpWeight(1));
        texts.addView(Ui.text(ctx(), op.title, 15, p.text));
        if (!op.subtitle.isEmpty()) {
            texts.addView(Ui.text(ctx(), op.subtitle, 12, p.textMuted));
        }
        row.addView(texts);

        TextView amount = Ui.bold(ctx(), Money.signed(op.amount), 15, op.income ? p.income : p.expense);
        row.addView(amount);

        row.setOnLongClickListener(new OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                confirmDelete(op);
                return true;
            }
        });
        return row;
    }

    private void confirmDelete(final Op op) {
        new AlertDialog.Builder(ctx())
                .setTitle(R.string.delete_op_title)
                .setMessage(op.deleteMessage)
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (op.income) db.deleteSale(op.id);
                        else db.deleteExpense(op.id);
                        host.onDataChanged();
                        refresh();
                        host.toast(str(R.string.deleted), null, null);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private static final class Op {
        long id;
        long ts;
        long amount;
        boolean income;
        String title;
        String subtitle;
        String deleteMessage;

        static Op sale(Sale s) {
            Op o = new Op();
            o.id = s.id;
            o.ts = s.at;
            o.amount = s.total;
            o.income = true;
            o.title = s.itemName + " \u00D7 " + Money.qty(s.qty);
            o.subtitle = Money.withCurrency(s.unitPrice) + " للواحد";
            o.deleteMessage = s.itemName + " \u00D7 " + Money.qty(s.qty) + " — " + Money.withCurrency(s.total);
            return o;
        }

        static Op expense(Expense e) {
            Op o = new Op();
            o.id = e.id;
            o.ts = e.at;
            o.amount = -e.amount;
            o.income = false;
            o.title = e.note.isEmpty() ? "مصروف" : e.note;
            o.subtitle = "مصروف";
            o.deleteMessage = "مصروف " + Money.withCurrency(e.amount) + (e.note.isEmpty() ? "" : " — " + e.note);
            return o;
        }
    }
}

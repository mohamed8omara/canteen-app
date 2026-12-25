package com.a2.canteen.ui;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.a2.canteen.R;
import com.a2.canteen.core.ArabicDate;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.core.Expense;
import com.a2.canteen.core.Item;
import com.a2.canteen.core.Money;
import com.a2.canteen.core.Report;
import com.a2.canteen.core.Sale;
import com.a2.canteen.data.Db;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/** Money over any date range, optionally for one item. */
public class ReportView extends LinearLayout implements Refreshable {

    private final Db db;
    private final Palette p;

    private long from;
    private long to;
    private Long filter;

    private TextView fromButton;
    private TextView toButton;
    private TextView filterButton;
    private TextView incomeValue;
    private TextView expenseValue;
    private TextView netValue;
    private TextView unitsLine;
    private TextView noteLine;
    private LinearLayout expenseRow;
    private LinearLayout netRow;
    private LinearLayout rowsBox;

    public ReportView(Context c, Db db, Palette p) {
        super(c);
        this.db = db;
        this.p = p;
        long now = System.currentTimeMillis();
        this.from = ArabicDate.startOfMonth(now, null);
        this.to = ArabicDate.endOfDay(now, null);
        this.filter = null;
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
        body.setPadding(Ui.dp(ctx(), 16), Ui.dp(ctx(), 8), Ui.dp(ctx(), 16), Ui.dp(ctx(), 16));

        LinearLayout presets = Ui.row(ctx());
        TextView todayChip = chip(str(R.string.today));
        todayChip.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                long now = System.currentTimeMillis();
                from = ArabicDate.startOfDay(now, null);
                to = ArabicDate.endOfDay(now, null);
                refresh();
            }
        });
        TextView monthChip = chip(str(R.string.this_month));
        monthChip.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                long now = System.currentTimeMillis();
                from = ArabicDate.startOfMonth(now, null);
                to = ArabicDate.endOfDay(now, null);
                refresh();
            }
        });
        LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chipLp.setMargins(0, 0, Ui.dp(ctx(), 8), 0);
        presets.addView(todayChip, chipLp);
        presets.addView(monthChip, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        body.addView(presets);
        body.addView(Ui.spacer(ctx(), 10));

        LinearLayout range = Ui.row(ctx());
        fromButton = rangeButton();
        toButton = rangeButton();
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        half.setMargins(0, 0, Ui.dp(ctx(), 6), 0);
        fromButton.setLayoutParams(half);
        toButton.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        range.addView(fromButton);
        range.addView(toButton);
        body.addView(range);

        body.addView(Ui.spacer(ctx(), 8));
        filterButton = rangeButton();
        filterButton.setLayoutParams(Ui.lpMatchWrap());
        filterButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                pickItem();
            }
        });
        body.addView(filterButton);

        body.addView(Ui.spacer(ctx(), 12));

        LinearLayout totals = Ui.card(ctx(), p);
        totals.setLayoutParams(Ui.lpMatchWrap());
        LinearLayout incomeRow = totalRow(totals, R.string.report_income);
        incomeValue = (TextView) incomeRow.getChildAt(0);
        expenseRow = totalRow(totals, R.string.report_expense);
        expenseValue = (TextView) expenseRow.getChildAt(0);
        totals.addView(Ui.divider(ctx(), p));
        netRow = totalRow(totals, R.string.report_net);
        netValue = (TextView) netRow.getChildAt(0);
        unitsLine = Ui.text(ctx(), "", 12, p.textMuted);
        unitsLine.setPadding(0, Ui.dp(ctx(), 8), 0, 0);
        totals.addView(unitsLine);
        noteLine = Ui.text(ctx(), "", 11.5f, p.textMuted);
        noteLine.setPadding(0, Ui.dp(ctx(), 6), 0, 0);
        noteLine.setVisibility(GONE);
        totals.addView(noteLine);
        body.addView(totals);

        body.addView(Ui.spacer(ctx(), 16));
        TextView breakdownTitle = Ui.bold(ctx(), str(R.string.report_breakdown), 16, p.text);
        body.addView(breakdownTitle);
        body.addView(Ui.spacer(ctx(), 8));
        rowsBox = Ui.column(ctx());
        body.addView(rowsBox);

        scroll.addView(body);
        addView(scroll);
    }

    private TextView chip(String label) {
        TextView t = Ui.bold(ctx(), label, 13, p.primary);
        t.setBackground(Ui.roundStroke(ctx(), 0x00000000, p.primary, 20, 1f));
        t.setPadding(Ui.dp(ctx(), 14), Ui.dp(ctx(), 7), Ui.dp(ctx(), 14), Ui.dp(ctx(), 7));
        t.setClickable(true);
        return t;
    }

    private TextView rangeButton() {
        TextView t = Ui.text(ctx(), "", 14, p.text);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.round(ctx(), p.surface, 12));
        t.setPadding(Ui.dp(ctx(), 10), Ui.dp(ctx(), 11), Ui.dp(ctx(), 10), Ui.dp(ctx(), 11));
        t.setClickable(true);
        return t;
    }

    /** Row with the value on one side of the card and its label on the other. */
    private LinearLayout totalRow(LinearLayout parent, int labelId) {
        LinearLayout row = Ui.row(ctx());
        row.setLayoutParams(Ui.lpMatchWrap());
        TextView value = Ui.bold(ctx(), Money.withCurrency(0), 17, p.text);
        value.setLayoutParams(Ui.lpWeight(1));
        row.addView(value);
        TextView label = Ui.text(ctx(), str(labelId), 13, p.textMuted);
        row.addView(label);
        parent.addView(row);
        return row;
    }

    private void pickItem() {
        final List<Item> items = db.items();
        final String[] labels = new String[items.size() + 1];
        labels[0] = str(R.string.all_items);
        for (int i = 0; i < items.size(); i++) {
            labels[i + 1] = items.get(i).name + " — " + Money.withCurrency(items.get(i).price);
        }
        new AlertDialog.Builder(ctx())
                .setTitle(R.string.col_item)
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        filter = which == 0 ? null : items.get(which - 1).id;
                        refresh();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void pickDate(final boolean isFrom) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(isFrom ? from : to);
        DatePickerDialog dialog = new DatePickerDialog(ctx(), new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int day) {
                Calendar picked = Calendar.getInstance();
                picked.clear();
                picked.set(year, month, day, 0, 0, 0);
                long value = picked.getTimeInMillis();
                if (isFrom) {
                    from = ArabicDate.startOfDay(value, null);
                    if (from > to) to = ArabicDate.endOfDay(value, null);
                } else {
                    to = ArabicDate.endOfDay(value, null);
                    if (to < from) from = ArabicDate.startOfDay(value, null);
                }
                refresh();
            }
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    @Override
    public void refresh() {
        fromButton.setText(str(R.string.from_date, ArabicDate.shortDate(from, null)));
        toButton.setText(str(R.string.to_date, ArabicDate.shortDate(to, null)));
        fromButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                pickDate(true);
            }
        });
        toButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                pickDate(false);
            }
        });

        String filterLabel = str(R.string.all_items);
        if (filter != null) {
            Item item = db.item(filter);
            filterLabel = item == null ? str(R.string.all_items) : item.name;
        }
        filterButton.setText(filterLabel + " \u25BE");

        List<Sale> sales = db.salesBetween(from, to, filter);
        List<Expense> expenses = filter == null ? db.expensesBetween(from, to) : new ArrayList<Expense>();
        Report.Result r = Report.build(sales, expenses, filter);

        incomeValue.setText(Money.withCurrency(r.income));
        expenseValue.setText(Money.withCurrency(r.expense));
        netValue.setText(Money.withCurrency(r.net()));
        netValue.setTextColor(r.net() < 0 ? p.expense : p.income);
        expenseRow.setVisibility(filter == null ? VISIBLE : GONE);
        netRow.setVisibility(filter == null ? VISIBLE : GONE);
        unitsLine.setText(str(R.string.report_units, ArabicText.digits(r.unitsSold),
                ArabicText.plural((int) r.unitsSold, "قطعة", "قطعتين", "قطع", "قطعة")));
        noteLine.setVisibility(filter == null ? GONE : VISIBLE);
        if (filter != null) {
            noteLine.setText("المصروف والصافي بيظهروا لما تختار «" + str(R.string.all_items) + "»");
        }

        rowsBox.removeAllViews();
        if (r.rows.isEmpty()) {
            TextView empty = Ui.text(ctx(), str(R.string.no_sales_in_range), 14, p.textMuted);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, Ui.dp(ctx(), 20), 0, 0);
            rowsBox.addView(empty);
            return;
        }
        for (Report.Row row : r.rows) {
            rowsBox.addView(breakdownRow(row));
        }
    }

    private View breakdownRow(Report.Row row) {
        LinearLayout box = Ui.row(ctx());
        box.setBackground(Ui.round(ctx(), p.surface, 14));
        box.setPadding(Ui.dp(ctx(), 12), Ui.dp(ctx(), 11), Ui.dp(ctx(), 12), Ui.dp(ctx(), 11));
        LinearLayout.LayoutParams lp = Ui.lpMatchWrap();
        lp.bottomMargin = Ui.dp(ctx(), 6);
        box.setLayoutParams(lp);

        TextView name = Ui.text(ctx(), row.name, 15, p.text);
        name.setLayoutParams(Ui.lpWeight(1));
        box.addView(name);

        TextView qty = Ui.text(ctx(), Money.qty((int) row.qty), 13, p.textMuted);
        qty.setPadding(0, 0, Ui.dp(ctx(), 12), 0);
        box.addView(qty);

        box.addView(Ui.bold(ctx(), Money.withCurrency(row.total), 15, p.text));
        return box;
    }
}

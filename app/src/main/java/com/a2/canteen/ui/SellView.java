package com.a2.canteen.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.a2.canteen.R;
import com.a2.canteen.core.ArabicDate;
import com.a2.canteen.core.Item;
import com.a2.canteen.core.Money;
import com.a2.canteen.core.Report;
import com.a2.canteen.data.Db;

import java.util.ArrayList;
import java.util.List;

/** The till: tap an item and the sale is recorded. */
public class SellView extends LinearLayout implements Refreshable {

    public interface Host {
        void onDataChanged();

        void toast(CharSequence message, CharSequence actionLabel, Runnable action);

        void openItems();
    }

    private final Db db;
    private final Palette p;
    private final Host host;

    private TextView todayLine;
    private EditText search;
    private LinearLayout list;
    private LinearLayout emptyBox;
    private List<Item> items = new ArrayList<>();

    public SellView(Context c, Db db, Palette p, Host host) {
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

    private void build() {
        todayLine = Ui.text(ctx(), "", 13, p.textMuted);
        todayLine.setPadding(Ui.dp(ctx(), 18), Ui.dp(ctx(), 6), Ui.dp(ctx(), 18), 0);
        addView(todayLine);

        search = new EditText(ctx());
        search.setHint(R.string.search_hint);
        search.setHintTextColor(p.textMuted);
        search.setTextColor(p.text);
        search.setTextSize(15);
        search.setSingleLine(true);
        search.setBackground(Ui.round(ctx(), p.surface, 14));
        search.setPadding(Ui.dp(ctx(), 14), Ui.dp(ctx(), 10), Ui.dp(ctx(), 14), Ui.dp(ctx(), 10));
        LinearLayout.LayoutParams slp = Ui.lpMatchWrap();
        slp.setMargins(Ui.dp(ctx(), 16), Ui.dp(ctx(), 10), Ui.dp(ctx(), 16), Ui.dp(ctx(), 6));
        search.setLayoutParams(slp);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {}

            @Override
            public void afterTextChanged(Editable s) {
                fillList();
            }
        });
        addView(search);

        ScrollView scroll = new ScrollView(ctx());
        scroll.setFillViewport(true);
        scroll.setLayoutParams(new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout body = Ui.column(ctx());
        body.setPadding(Ui.dp(ctx(), 16), Ui.dp(ctx(), 4), Ui.dp(ctx(), 16), Ui.dp(ctx(), 8));

        list = Ui.column(ctx());
        body.addView(list);

        emptyBox = Ui.column(ctx());
        emptyBox.setGravity(Gravity.CENTER_HORIZONTAL);
        emptyBox.setPadding(Ui.dp(ctx(), 8), Ui.dp(ctx(), 28), Ui.dp(ctx(), 8), Ui.dp(ctx(), 8));
        TextView emptyTitle = Ui.bold(ctx(), getString(R.string.empty_items_title), 18, p.text);
        emptyTitle.setGravity(Gravity.CENTER);
        emptyBox.addView(emptyTitle);
        TextView emptyBody = Ui.text(ctx(), getString(R.string.empty_items_body), 14, p.textMuted);
        emptyBody.setGravity(Gravity.CENTER);
        emptyBody.setPadding(0, Ui.dp(ctx(), 8), 0, Ui.dp(ctx(), 16));
        emptyBox.addView(emptyBody);
        TextView addFirst = Ui.button(ctx(), p, getString(R.string.add_first_item), p.primary, p.onPrimary);
        addFirst.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                host.openItems();
            }
        });
        emptyBox.addView(addFirst);
        body.addView(emptyBox);

        scroll.addView(body);
        addView(scroll);

        LinearLayout actions = Ui.row(ctx());
        LinearLayout.LayoutParams alp = Ui.lpMatchWrap();
        alp.setMargins(Ui.dp(ctx(), 16), Ui.dp(ctx(), 4), Ui.dp(ctx(), 16), Ui.dp(ctx(), 12));
        actions.setLayoutParams(alp);

        TextView expense = Ui.outlineButton(ctx(), p, getString(R.string.add_expense));
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        elp.setMargins(0, 0, Ui.dp(ctx(), 6), 0);
        expense.setLayoutParams(elp);
        expense.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                ExpenseDialog.show(ctx(), p, db, new ExpenseDialog.Done() {
                    @Override
                    public void onSaved(long amount) {
                        host.onDataChanged();
                        refresh();
                        host.toast(getString(R.string.expense_done, Money.withCurrency(amount)), null, null);
                    }
                });
            }
        });
        actions.addView(expense);

        TextView addItem = Ui.outlineButton(ctx(), p, getString(R.string.add_item));
        addItem.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        addItem.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                host.openItems();
            }
        });
        actions.addView(addItem);
        addView(actions);
    }

    private String getString(int id, Object... args) {
        return args.length == 0 ? ctx().getString(id) : ctx().getString(id, args);
    }

    @Override
    public void refresh() {
        items = db.items();
        long now = System.currentTimeMillis();
        List<com.a2.canteen.core.Sale> sales = db.salesBetween(ArabicDate.startOfDay(now, null), ArabicDate.endOfDay(now, null), null);
        Report.Result today = Report.build(sales, new ArrayList<com.a2.canteen.core.Expense>(), null);
        todayLine.setText(getString(R.string.today_income_line, Money.withCurrency(today.income)));
        fillList();
    }

    private void fillList() {
        list.removeAllViews();
        boolean any = !items.isEmpty();
        emptyBox.setVisibility(any ? GONE : VISIBLE);
        if (!any) {
            search.setVisibility(GONE);
            return;
        }
        search.setVisibility(VISIBLE);
        String query = search.getText().toString().trim();
        String needle = com.a2.canteen.core.ArabicText.toLatinDigits(query).toLowerCase();
        int shown = 0;
        for (Item item : items) {
            String haystack = com.a2.canteen.core.ArabicText.toLatinDigits(item.name).toLowerCase();
            if (!needle.isEmpty() && !haystack.contains(needle)) continue;
            list.addView(itemRow(item));
            shown++;
        }
        if (shown == 0) {
            TextView none = Ui.text(ctx(), getString(R.string.no_match), 14, p.textMuted);
            none.setGravity(Gravity.CENTER);
            none.setPadding(0, Ui.dp(ctx(), 24), 0, 0);
            list.addView(none);
        }
    }

    private View itemRow(final Item item) {
        LinearLayout row = Ui.row(ctx());
        row.setBackground(Ui.round(ctx(), p.surface, 16));
        row.setPadding(Ui.dp(ctx(), 14), Ui.dp(ctx(), 12), Ui.dp(ctx(), 14), Ui.dp(ctx(), 12));
        LinearLayout.LayoutParams lp = Ui.lpMatchWrap();
        lp.bottomMargin = Ui.dp(ctx(), 8);
        row.setLayoutParams(lp);

        LinearLayout texts = Ui.column(ctx());
        texts.setLayoutParams(Ui.lpWeight(1));
        texts.addView(Ui.bold(ctx(), item.name, 17, p.text));
        texts.addView(Ui.text(ctx(), Money.withCurrency(item.price), 14, p.textMuted));
        row.addView(texts);

        TextView plus = Ui.bold(ctx(), "\uFF0B", 20, p.onPrimary);
        plus.setGravity(Gravity.CENTER);
        plus.setBackground(Ui.round(ctx(), p.primary, 24));
        int size = Ui.dp(ctx(), 44);
        plus.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        plus.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                record(item, 1);
            }
        });
        row.addView(plus);

        row.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                askQuantity(item);
            }
        });
        return row;
    }

    private void askQuantity(final Item item) {
        LinearLayout box = Ui.column(ctx());
        int pad = Ui.dp(ctx(), 20);
        box.setPadding(pad, Ui.dp(ctx(), 12), pad, 0);
        box.addView(Ui.bold(ctx(), item.name, 19, p.text));
        box.addView(Ui.text(ctx(), Money.withCurrency(item.price) + " للواحد", 14, p.textMuted));
        box.addView(Ui.spacer(ctx(), 16));

        final int[] qty = {1};
        LinearLayout stepper = Ui.row(ctx());
        TextView minus = stepButton("\u2212");
        final TextView value = Ui.bold(ctx(), Money.qty(1), 24, p.text);
        value.setGravity(Gravity.CENTER);
        value.setLayoutParams(Ui.lpWeight(1));
        TextView plus = stepButton("\uFF0B");
        stepper.addView(minus);
        stepper.addView(value);
        stepper.addView(plus);
        box.addView(stepper);

        box.addView(Ui.spacer(ctx(), 12));
        final TextView total = Ui.bold(ctx(), Money.withCurrency(item.price), 19, p.primary);
        total.setGravity(Gravity.CENTER);
        box.addView(total);

        final Runnable update = new Runnable() {
            @Override
            public void run() {
                value.setText(Money.qty(qty[0]));
                total.setText(Money.withCurrency(item.price * qty[0]));
            }
        };
        minus.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (qty[0] > 1) {
                    qty[0]--;
                    update.run();
                }
            }
        });
        plus.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (qty[0] < 999) {
                    qty[0]++;
                    update.run();
                }
            }
        });

        new AlertDialog.Builder(ctx())
                .setView(box)
                .setPositiveButton(R.string.confirm_sale, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        record(item, qty[0]);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private TextView stepButton(String glyph) {
        TextView t = Ui.bold(ctx(), glyph, 22, p.primary);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.roundStroke(ctx(), 0x00000000, p.primary, 24, 1.5f));
        int size = Ui.dp(ctx(), 52);
        t.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        t.setClickable(true);
        return t;
    }

    private void record(final Item item, final int qty) {
        final long id = db.addSale(item.id, item.name, qty, item.price, System.currentTimeMillis());
        host.onDataChanged();
        refresh();
        String msg = getString(R.string.sale_done, Money.qty(qty), item.name, Money.withCurrency(item.price * qty));
        host.toast(msg, getString(R.string.undo), new Runnable() {
            @Override
            public void run() {
                db.deleteSale(id);
                host.onDataChanged();
                refresh();
            }
        });
    }
}

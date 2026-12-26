package com.a2.canteen.ui;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.a2.canteen.MainActivity;
import com.a2.canteen.R;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.core.Customer;
import com.a2.canteen.core.Item;
import com.a2.canteen.core.Money;
import com.a2.canteen.core.MoneyRules;
import com.a2.canteen.core.SaleLine;

import java.util.List;

/** شاشة البيع: الزبون فوق، الأصناف في النص، والسلة تحت. */
public final class SaleScreen extends Screen {

    private String query = "";
    private LinearLayout itemsBox;

    public SaleScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "بيعة جديدة";
    }

    @Override
    public String subtitle() {
        return "دوس على الصنف يزيد واحد";
    }

    @Override
    public String actionLabel() {
        return act.saleCustomerId == 0 ? "اختار زبون" : "تغيير الزبون";
    }

    @Override
    public void onAction() {
        Dialogs.pickCustomer(act, "البيعة على مين؟", new Dialogs.CustomerPick() {
            @Override
            public void onPick(Customer customer) {
                if (customer == null) {
                    act.saleCustomerId = 0;
                    act.saleCustomerName = "";
                } else {
                    act.saleCustomerId = customer.id;
                    act.saleCustomerName = customer.name;
                }
                refresh();
            }
        });
    }

    @Override
    public int navIndex() {
        return 1;
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);
        body.addView(customerCard());

        EditText search = Ui.textField(act, "دوّر على صنف");
        search.setText(query);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sp.bottomMargin = Ui.dp(act, 9);
        search.setLayoutParams(sp);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s.toString().trim();
                fillItems();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        body.addView(search);

        itemsBox = Ui.col(act);
        body.addView(itemsBox);
        fillItems();
        return body;
    }

    private View customerCard() {
        LinearLayout card = Ui.card(act);
        card.setPadding(Ui.dp(act, 14), Ui.dp(act, 11), Ui.dp(act, 14), Ui.dp(act, 11));
        LinearLayout row = Ui.row(act);

        if (act.saleCustomerId == 0) {
            LinearLayout col = Ui.col(act);
            col.addView(Ui.t(act, "بيع نقدي", 14, R.color.ink, true));
            col.addView(Ui.t(act, "دوس هنا لو البيعة على زبون (تقريشة)", 10.5f, R.color.faint, false));
            Ui.weighted(row, col, 1f);
            row.addView(Ui.pill(act, "نقدي", false));
        } else {
            LinearLayout col = Ui.col(act);
            col.addView(Ui.t(act, act.saleCustomerName, 14, R.color.ink, true));
            Customer c = store.customer(act.saleCustomerId);
            if (c != null) {
                String sub = ArabicText.toLatinDigits(c.phone);
                if (c.wallet) sub = (sub.isEmpty() ? "" : sub + " · ") + "محفظة";
                col.addView(Ui.t(act, sub, 10.5f, R.color.faint, false));
            }
            Ui.weighted(row, col, 1f);
            long balance = store.customerBalance(act.saleCustomerId);
            row.addView(Ui.pill(act, balance > 0 ? "عليه " + Money.format(balance)
                    : (balance < 0 ? "ليه " + Money.format(-balance) : "حسابه مساوي"), balance <= 0));
        }

        row.addView(Ui.gap(act, 10));
        row.addView(Ui.circle(act, act.saleCustomerId == 0 ? "ن" : act.saleCustomerName.substring(0, 1),
                act.saleCustomerId == 0));
        card.addView(row);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onAction();
            }
        });
        return card;
    }

    private void fillItems() {
        if (itemsBox == null) return;
        itemsBox.removeAllViews();
        List<Item> items = store.items();
        int shown = 0;
        for (Item it : items) {
            if (!query.isEmpty() && !it.name.contains(query)) continue;
            shown++;
            itemsBox.addView(itemRow(it));
        }
        if (shown == 0) {
            itemsBox.addView(Ui.empty(act, items.isEmpty()
                    ? "مفيش أصناف لسه. ضيف أصنافك من تاب الأصناف."
                    : "مفيش صنف بالاسم ده."));
        }
    }

    private View itemRow(final Item item) {
        LinearLayout card = Ui.card(act);
        card.setPadding(Ui.dp(act, 12), Ui.dp(act, 9), Ui.dp(act, 12), Ui.dp(act, 9));
        LinearLayout row = Ui.row(act);

        LinearLayout col = Ui.col(act);
        col.addView(Ui.t(act, item.name, 13, R.color.ink, true));
        col.addView(Ui.t(act, "متبقي " + ArabicText.digits(item.stock), 10, R.color.faint, false));
        Ui.weighted(row, col, 1f);

        int qty = act.cart.qtyOf(item.id);
        if (qty > 0) {
            row.addView(Ui.pill(act, "×" + ArabicText.digits(qty), false));
            row.addView(Ui.gap(act, 8));
        }
        row.addView(Ui.t(act, Money.format(item.price), 15, R.color.ink, true));
        row.addView(Ui.gap(act, 10));

        TextView plus = Ui.t(act, "＋", 17, R.color.surface, true);
        plus.setGravity(Gravity.CENTER);
        plus.setBackground(Ui.round(act, R.color.green, 20));
        plus.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 36), Ui.dp(act, 36)));
        row.addView(plus);

        card.addView(row);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.cart.add(item);
                refresh();
            }
        });
        card.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                act.cart.removeOne(item.id);
                refresh();
                return true;
            }
        });
        return card;
    }

    @Override
    public View bottomBar() {
        LinearLayout bar = Ui.row(act);
        bar.setBackground(Ui.round(act, R.color.dark, 18));
        bar.setPadding(Ui.dp(act, 14), Ui.dp(act, 11), Ui.dp(act, 14), Ui.dp(act, 11));

        LinearLayout left = Ui.col(act);
        TextView count = Ui.t(act, ArabicText.digits(act.cart.units()) + " قطع · "
                + ArabicText.digits(act.cart.kinds()) + " "
                + ArabicText.plural(act.cart.kinds(), "صنف", "صنفين", "أصناف", "صنف"),
                10.5f, R.color.dark_text, false);
        count.setAlpha(0.75f);
        left.addView(count);
        left.addView(Ui.t(act, Money.format(act.cart.total()) + " ج.م", 18, R.color.dark_text, true));
        Ui.weighted(bar, left, 1f);

        TextView done = Ui.t(act, "تم", 14, R.color.surface, true);
        done.setGravity(Gravity.CENTER);
        done.setBackground(Ui.round(act, R.color.green, 14));
        done.setPadding(Ui.dp(act, 26), Ui.dp(act, 11), Ui.dp(act, 26), Ui.dp(act, 11));
        if (act.cart.isEmpty()) done.setAlpha(0.45f);
        done.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                commit();
            }
        });
        bar.addView(done);
        return bar;
    }

    private void commit() {
        if (act.cart.isEmpty()) {
            Toast.makeText(act, "السلة فاضية", Toast.LENGTH_SHORT).show();
            return;
        }
        // سؤال ١: البيع النقدي مسموح زي التقريشة.
        if (act.saleCustomerId == 0 && !MoneyRules.ALLOW_CASH_SALES) {
            Toast.makeText(act, "البيع لازم يكون على زبون", Toast.LENGTH_SHORT).show();
            return;
        }
        long total = act.cart.total();
        List<SaleLine> lines = act.cart.lines();
        store.recordSale(act.saleCustomerId, act.saleCustomerName, lines);
        act.cart.clear();
        Toast.makeText(act, "اتسجلت بيعة " + Money.withCurrency(total), Toast.LENGTH_SHORT).show();
        if (act.saleCustomerId == 0) {
            act.open(new HomeScreen(act));
        } else {
            refresh();
        }
    }
}

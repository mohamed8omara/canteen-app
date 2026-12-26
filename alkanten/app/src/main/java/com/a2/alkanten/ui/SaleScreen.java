package com.a2.alkanten.ui;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.ArabicText;
import com.a2.alkanten.core.Customer;
import com.a2.alkanten.core.Item;
import com.a2.alkanten.core.Money;
import com.a2.alkanten.core.Sale;
import com.a2.alkanten.core.SaleLine;

import java.util.List;

/** عملية بيع جديدة: بحث، أصناف بعدّاد، وسلة تحت. */
public final class SaleScreen extends Screen {

    private String query = "";
    private LinearLayout itemsBox;

    public SaleScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "عملية بيع جديدة";
    }

    @Override
    public IconView.Kind rightIcon() {
        return IconView.Kind.CART;
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);

        if (act.saleCustomerId != 0) {
            Customer cu = store.customer(act.saleCustomerId);
            if (cu != null) {
                LinearLayout who = Ui.row(act);
                who.setBackground(Ui.round(act, R.color.blue_soft, 12));
                who.setPadding(Ui.dp(act, 12), Ui.dp(act, 8), Ui.dp(act, 12), Ui.dp(act, 8));
                who.addView(IconView.of(act, IconView.Kind.PEOPLE, Ui.color(act, R.color.primary), 18));
                TextView n = Ui.t(act, "البيعة على: " + cu.name, 12.5f, R.color.primary, true);
                n.setPadding(Ui.dp(act, 8), 0, 0, 0);
                Ui.weighted(who, n, 1f);
                TextView clear = Ui.t(act, "إلغاء", 11.5f, R.color.red, true);
                clear.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        act.saleCustomerId = 0;
                        act.saleCustomerName = "";
                        refresh();
                    }
                });
                who.addView(clear);
                Ui.margin(who, 0, 0, 0, 10);
                body.addView(who);
            }
        }

        // البحث
        LinearLayout searchBox = Ui.row(act);
        searchBox.setBackground(Ui.round(act, R.color.surface, 14));
        searchBox.setPadding(Ui.dp(act, 12), Ui.dp(act, 2), Ui.dp(act, 12), Ui.dp(act, 2));
        searchBox.setElevation(Ui.dp(act, 1));
        searchBox.addView(IconView.of(act, IconView.Kind.SEARCH, Ui.color(act, R.color.faint), 20));
        EditText search = Ui.textField(act, "ابحث عن صنف...");
        search.setBackground(null);
        search.setText(query);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void onTextChanged(CharSequence s, int a, int b, int c) {
                query = s.toString().trim();
                fillItems();
            }

            public void afterTextChanged(Editable s) {
            }
        });
        Ui.weighted(searchBox, search, 1f);
        Ui.margin(searchBox, 0, 0, 0, 12);
        body.addView(searchBox);

        itemsBox = Ui.col(act);
        body.addView(itemsBox);
        fillItems();
        return body;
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
                    ? "مفيش أصناف لسه. ضيف أصنافك من شاشة الأصناف."
                    : "مفيش صنف بالاسم ده."));
        }
    }

    private View itemRow(final Item item) {
        LinearLayout card = Ui.card(act);
        card.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));

        LinearLayout row = Ui.row(act);

        // صورة الصنف (حرف أول مؤقتًا)
        TextView pic = Ui.t(act, item.name.isEmpty() ? "؟" : item.name.substring(0, 1),
                20, R.color.primary, true);
        pic.setGravity(Gravity.CENTER);
        pic.setBackground(Ui.round(act, R.color.blue_soft, 14));
        pic.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 54), Ui.dp(act, 54)));
        row.addView(pic);

        LinearLayout mid = Ui.col(act);
        mid.setPadding(Ui.dp(act, 10), 0, Ui.dp(act, 10), 0);
        TextView name = Ui.t(act, item.name, 14, R.color.ink, true);
        mid.addView(name);
        TextView price = Ui.t(act, Money.format(item.price) + " ج.م", 15, R.color.red, true);
        price.setPadding(0, Ui.dp(act, 2), 0, 0);
        mid.addView(price);
        TextView stock = Ui.t(act, "المخزون: " + ArabicText.digits(item.stock), 10.5f, R.color.faint, false);
        mid.addView(stock);
        Ui.weighted(row, mid, 1f);

        row.addView(stepper(item), new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        card.addView(row);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.cart.add(item);
                refresh();
            }
        });
        return card;
    }

    private View stepper(final Item item) {
        LinearLayout box = Ui.row(act);
        box.setBackground(Ui.round(act, R.color.field, 12));
        box.setPadding(Ui.dp(act, 3), Ui.dp(act, 3), Ui.dp(act, 3), Ui.dp(act, 3));

        View minus = stepButton(IconView.Kind.MINUS, R.color.blue);
        minus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.cart.removeOne(item.id);
                refresh();
            }
        });
        box.addView(minus);

        TextView qty = Ui.t(act, ArabicText.digits(act.cart.qtyOf(item.id)), 15, R.color.ink, true);
        qty.setGravity(Gravity.CENTER);
        qty.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 34), Ui.dp(act, 30)));
        box.addView(qty);

        View plus = stepButton(IconView.Kind.PLUS, R.color.blue);
        plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.cart.add(item);
                refresh();
            }
        });
        box.addView(plus);
        return box;
    }

    private View stepButton(IconView.Kind kind, int colorRes) {
        android.widget.FrameLayout f = new android.widget.FrameLayout(act);
        f.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 30), Ui.dp(act, 30)));
        f.setBackground(Ui.round(act, R.color.surface, 9));
        android.widget.FrameLayout.LayoutParams lp =
                new android.widget.FrameLayout.LayoutParams(Ui.dp(act, 16), Ui.dp(act, 16));
        lp.gravity = Gravity.CENTER;
        f.addView(IconView.of(act, kind, Ui.color(act, colorRes), 16), lp);
        f.setClickable(true);
        return f;
    }

    @Override
    public View bottomBar() {
        LinearLayout bar = Ui.col(act);

        LinearLayout total = Ui.row(act);
        total.setBackground(Ui.round(act, R.color.surface, 14));
        total.setPadding(Ui.dp(act, 14), Ui.dp(act, 12), Ui.dp(act, 14), Ui.dp(act, 12));
        total.setElevation(Ui.dp(act, 1));
        TextView label = Ui.t(act, "الإجمالي", 15, R.color.ink, true);
        total.addView(label);
        total.addView(Ui.spacer(act));
        TextView amount = Ui.t(act, Money.format(act.cart.total()) + " ج.م", 20, R.color.red, true);
        total.addView(amount);
        Ui.margin(total, 0, 0, 0, 8);
        bar.addView(total);

        LinearLayout buttons = Ui.row(act);
        LinearLayout credit = Ui.iconButton(act, IconView.Kind.PERSON_ADD, "آجل للعميل", R.color.primary);
        credit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                creditSale();
            }
        });
        LinearLayout pay = Ui.iconButton(act, IconView.Kind.CASH, "دفع وإنهاء", R.color.green);
        pay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                paySale();
            }
        });
        Ui.weighted(buttons, credit, 1f);
        buttons.addView(Ui.gap(act, 8));
        Ui.weighted(buttons, pay, 1f);
        bar.addView(buttons);
        return bar;
    }

    private void paySale() {
        if (act.cart.isEmpty()) {
            act.toast("السلة فاضية");
            return;
        }
        Dialogs.method(act, "دفع " + Money.withCurrency(act.cart.total()) + " — إزاي؟", new Dialogs.OnMethod() {
            @Override
            public void onMethod(String method) {
                commit(method, 0, "");
            }
        });
    }

    private void creditSale() {
        if (act.cart.isEmpty()) {
            act.toast("السلة فاضية");
            return;
        }
        if (act.saleCustomerId != 0) {
            commit(Sale.CREDIT, act.saleCustomerId, act.saleCustomerName);
            return;
        }
        Dialogs.pickCustomer(act, "البيعة على مين؟", new Dialogs.OnCustomer() {
            @Override
            public void onCustomer(Customer customer) {
                commit(Sale.CREDIT, customer.id, customer.name);
            }
        });
    }

    private void commit(String method, long customerId, String customerName) {
        long total = act.cart.total();
        List<SaleLine> lines = act.cart.lines();
        store.recordSale(customerId, customerName, method, lines);
        act.cart.clear();
        act.saleCustomerId = 0;
        act.saleCustomerName = "";
        act.toast("اتسجلت بيعة " + Money.withCurrency(total));
        act.open(new HomeScreen(act));
    }
}

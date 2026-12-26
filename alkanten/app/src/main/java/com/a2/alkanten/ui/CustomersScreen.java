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
import com.a2.alkanten.core.Money;

import java.util.List;

/** العملاء والتقريشة. */
public final class CustomersScreen extends Screen {

    private String query = "";
    private LinearLayout listBox;

    public CustomersScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "العملاء";
    }

    @Override
    public IconView.Kind rightIcon() {
        return IconView.Kind.CHART;
    }

    @Override
    public void onRightIcon() {
        act.push(new ReportsScreen(act));
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);

        LinearLayout searchBox = Ui.row(act);
        searchBox.setBackground(Ui.round(act, R.color.surface, 14));
        searchBox.setPadding(Ui.dp(act, 12), Ui.dp(act, 2), Ui.dp(act, 12), Ui.dp(act, 2));
        searchBox.setElevation(Ui.dp(act, 1));
        searchBox.addView(IconView.of(act, IconView.Kind.SEARCH, Ui.color(act, R.color.faint), 20));
        EditText search = Ui.textField(act, "ابحث عن عميل...");
        search.setBackground(null);
        search.setText(query);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void onTextChanged(CharSequence s, int a, int b, int c) {
                query = s.toString().trim();
                fill();
            }

            public void afterTextChanged(Editable s) {
            }
        });
        Ui.weighted(searchBox, search, 1f);
        Ui.margin(searchBox, 0, 0, 0, 12);
        body.addView(searchBox);

        LinearLayout add = Ui.iconButton(act, IconView.Kind.PERSON_ADD, "إضافة عميل جديد", R.color.primary);
        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CustomerForm.show(act, null);
            }
        });
        Ui.margin(add, 0, 0, 0, 12);
        body.addView(add);

        listBox = Ui.col(act);
        body.addView(listBox);
        fill();
        return body;
    }

    private void fill() {
        if (listBox == null) return;
        listBox.removeAllViews();
        List<Customer> list = store.customers();
        int shown = 0;
        for (Customer cu : list) {
            if (!ArabicText.matches(cu.name, query) && !ArabicText.matches(cu.phone, query)) continue;
            shown++;
            listBox.addView(row(cu));
        }
        if (shown == 0) {
            listBox.addView(Ui.empty(act, list.isEmpty()
                    ? "مفيش عملاء لسه. ضيف أول عميل." : "مفيش عميل بالاسم ده."));
        }
    }

    private View row(final Customer cu) {
        LinearLayout card = Ui.card(act);
        card.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
        LinearLayout row = Ui.row(act);

        android.widget.FrameLayout avatar = Ui.circle(act, 46, R.color.primary);
        android.widget.FrameLayout.LayoutParams lp =
                new android.widget.FrameLayout.LayoutParams(Ui.dp(act, 26), Ui.dp(act, 26));
        lp.gravity = Gravity.CENTER;
        avatar.addView(IconView.of(act, IconView.Kind.PEOPLE, 0xFFFFFFFF, 26), lp);
        row.addView(avatar);

        LinearLayout mid = Ui.col(act);
        mid.setPadding(Ui.dp(act, 10), 0, Ui.dp(act, 6), 0);
        mid.addView(Ui.t(act, cu.name, 14, R.color.ink, true));
        TextView phone = Ui.t(act, cu.phone.isEmpty() ? "بدون رقم" : ArabicText.toLatinDigits(cu.phone),
                11.5f, R.color.muted, false);
        phone.setPadding(0, Ui.dp(act, 2), 0, 0);
        mid.addView(phone);

        long balance = store.customerBalance(cu.id);
        LinearLayout line = Ui.row(act);
        line.setPadding(0, Ui.dp(act, 4), 0, 0);
        if (balance > 0) {
            line.addView(Ui.t(act, "المستحق: " + Money.withCurrency(balance), 12.5f, R.color.red, true));
        } else if (balance < 0) {
            line.addView(Ui.pill(act, "دائن", R.color.green, R.color.green_soft));
            TextView c = Ui.t(act, " " + Money.withCurrency(-balance), 12.5f, R.color.green, true);
            line.addView(c);
        } else {
            line.addView(Ui.t(act, "المستحق: " + Money.withCurrency(0), 12.5f, R.color.muted, true));
        }
        mid.addView(line);
        Ui.weighted(row, mid, 1f);

        row.addView(IconView.of(act, IconView.Kind.BACK, Ui.color(act, R.color.faint), 18));
        card.addView(row);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.push(new CustomerScreen(act, cu.id));
            }
        });
        return card;
    }
}

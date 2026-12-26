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
import com.a2.alkanten.core.Item;
import com.a2.alkanten.core.Money;

import java.util.List;

/** الأصناف: السعر والمخزون. */
public final class ItemsScreen extends Screen {

    private String query = "";
    private LinearLayout listBox;

    public ItemsScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "الأصناف";
    }

    @Override
    public IconView.Kind rightIcon() {
        return IconView.Kind.PLUS;
    }

    @Override
    public void onRightIcon() {
        ItemForm.show(act, null);
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);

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
                fill();
            }

            public void afterTextChanged(Editable s) {
            }
        });
        Ui.weighted(searchBox, search, 1f);
        Ui.margin(searchBox, 0, 0, 0, 12);
        body.addView(searchBox);

        listBox = Ui.col(act);
        body.addView(listBox);
        fill();
        return body;
    }

    private void fill() {
        if (listBox == null) return;
        listBox.removeAllViews();
        List<Item> items = store.items();
        int shown = 0;
        for (Item it : items) {
            if (!ArabicText.matches(it.name, query)) continue;
            shown++;
            listBox.addView(row(it));
        }
        if (shown == 0) {
            listBox.addView(Ui.empty(act, items.isEmpty()
                    ? "مفيش أصناف لسه. ضيف أول صنف عشان تبدأ تبيع." : "مفيش صنف بالاسم ده."));
            if (items.isEmpty()) {
                LinearLayout add = Ui.iconButton(act, IconView.Kind.PLUS, "إضافة صنف", R.color.primary);
                add.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ItemForm.show(act, null);
                    }
                });
                Ui.margin(add, 0, 0, 0, 10);
                listBox.addView(add);
            }
        }
    }

    private View row(final Item it) {
        LinearLayout card = Ui.card(act);
        card.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
        LinearLayout row = Ui.row(act);

        TextView pic = Ui.t(act, it.name.isEmpty() ? "؟" : it.name.substring(0, 1), 19,
                R.color.primary, true);
        pic.setGravity(Gravity.CENTER);
        pic.setBackground(Ui.round(act, R.color.blue_soft, 14));
        pic.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 50), Ui.dp(act, 50)));
        row.addView(pic);

        LinearLayout mid = Ui.col(act);
        mid.setPadding(Ui.dp(act, 10), 0, Ui.dp(act, 10), 0);
        mid.addView(Ui.t(act, it.name, 14, R.color.ink, true));
        TextView sub = Ui.t(act, "شراء " + Money.format(it.cost) + " · ربح " + Money.format(it.margin),
                11, R.color.muted, false);
        sub.setPadding(0, Ui.dp(act, 2), 0, 0);
        mid.addView(sub);
        mid.addView(Ui.t(act, "متبقي " + ArabicText.digits(it.stock) + " قطعة", 11,
                it.stock <= 0 ? R.color.red : R.color.faint, false));
        Ui.weighted(row, mid, 1f);

        LinearLayout prices = Ui.col(act);
        prices.setGravity(Gravity.CENTER);
        TextView price = Ui.t(act, Money.format(it.price), 16, R.color.red, true);
        price.setGravity(Gravity.CENTER);
        prices.addView(price);
        prices.addView(Ui.t(act, "ج.م", 10, R.color.muted, true));
        row.addView(prices);

        card.addView(row);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.push(new ItemScreen(act, it.id));
            }
        });
        return card;
    }
}

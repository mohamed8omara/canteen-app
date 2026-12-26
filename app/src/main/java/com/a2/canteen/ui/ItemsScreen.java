package com.a2.canteen.ui;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.canteen.MainActivity;
import com.a2.canteen.R;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.core.Item;
import com.a2.canteen.core.Money;

import java.util.List;

/** الأصناف: سعر الشراء والربح وسعر البيع والكمية، ومن هنا فاتورة الشراء. */
public final class ItemsScreen extends Screen {

    public ItemsScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "الأصناف";
    }

    @Override
    public String subtitle() {
        int n = store.items().size();
        return ArabicText.digits(n) + " " + ArabicText.plural(n, "صنف", "صنفين", "أصناف", "صنف");
    }

    @Override
    public String actionLabel() {
        return "صنف جديد";
    }

    @Override
    public void onAction() {
        Dialogs.itemForm(act, null);
    }

    @Override
    public int navIndex() {
        return 3;
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);

        LinearLayout invoiceRow = Ui.row(act);
        invoiceRow.setPadding(0, 0, 0, Ui.dp(act, 10));
        TextView purchase = Ui.button(act, "فاتورة شراء", true);
        TextView history = Ui.button(act, "فواتير الشراء", false);
        purchase.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.open(new PurchaseScreen(act));
            }
        });
        history.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.push(new PurchasesScreen(act));
            }
        });
        Ui.weighted(invoiceRow, purchase, 1f);
        invoiceRow.addView(Ui.gap(act, 10));
        Ui.weighted(invoiceRow, history, 1f);
        body.addView(invoiceRow);

        TextView suppliers = Ui.button(act, "الموردين", false);
        suppliers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.push(new SuppliersScreen(act));
            }
        });
        LinearLayout.LayoutParams supParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        supParams.bottomMargin = Ui.dp(act, 10);
        suppliers.setLayoutParams(supParams);
        body.addView(suppliers);

        List<Item> items = store.items();
        if (items.isEmpty()) {
            body.addView(Ui.empty(act, "مفيش أصناف لسه. ضيف صنف من «صنف جديد»."));
            return body;
        }
        for (final Item it : items) {
            LinearLayout card = Ui.card(act);
            card.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
            LinearLayout row = Ui.row(act);

            LinearLayout col = Ui.col(act);
            col.addView(Ui.t(act, it.name, 13.5f, R.color.ink, true));
            col.addView(Ui.t(act, "شراء " + Money.format(it.cost) + " · ربح "
                    + Money.format(it.margin) + " · متبقي " + ArabicText.digits(it.stock),
                    10, R.color.faint, false));
            Ui.weighted(row, col, 1f);

            row.addView(Ui.t(act, Money.format(it.price), 16, R.color.green, true));
            row.addView(Ui.gap(act, 8));
            row.addView(Ui.pill(act, ArabicText.digits(it.stock) + " قطعة", it.stock > 5));

            card.addView(row);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Dialogs.itemForm(act, it);
                }
            });
            body.addView(card);
        }
        return body;
    }
}

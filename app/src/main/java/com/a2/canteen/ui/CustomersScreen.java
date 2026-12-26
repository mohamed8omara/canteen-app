package com.a2.canteen.ui;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.canteen.MainActivity;
import com.a2.canteen.R;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.core.Customer;
import com.a2.canteen.core.Money;

import java.util.List;

/** قايمة الزباين وإجمالي اللي على كل واحد. */
public final class CustomersScreen extends Screen {

    public CustomersScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "الزباين";
    }

    @Override
    public String subtitle() {
        long owed = store.totalOwed();
        return owed >= 0 ? "اللي عليهم " + Money.withCurrency(owed)
                : "لهم عندك " + Money.withCurrency(-owed);
    }

    @Override
    public String actionLabel() {
        return "زبون جديد";
    }

    @Override
    public void onAction() {
        Dialogs.customerForm(act, null);
    }

    @Override
    public int navIndex() {
        return 2;
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);
        List<Customer> customers = store.customers();
        if (customers.isEmpty()) {
            body.addView(Ui.empty(act, "مفيش زباين لسه. ضيف أول زبون من «زبون جديد»."));
            return body;
        }
        for (final Customer c : customers) {
            LinearLayout card = Ui.card(act);
            card.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
            LinearLayout row = Ui.row(act);

            row.addView(Ui.circle(act, c.initial(), false));
            row.addView(Ui.gap(act, 10));

            LinearLayout col = Ui.col(act);
            col.addView(Ui.t(act, c.name, 13.5f, R.color.ink, true));
            String sub = ArabicText.toLatinDigits(c.phone);
            if (c.wallet) sub = (sub.isEmpty() ? "" : sub + " · ") + "محفظة";
            if (sub.isEmpty()) sub = "من غير رقم";
            col.addView(Ui.t(act, sub, 10, R.color.faint, false));
            Ui.weighted(row, col, 1f);

            long balance = store.customerBalance(c.id);
            String amount = balance > 0 ? Money.format(balance)
                    : (balance < 0 ? "+" + Money.format(-balance) : "٠");
            int color = balance > 0 ? R.color.red : (balance < 0 ? R.color.green : R.color.muted);
            row.addView(Ui.t(act, amount, 15, color, true));

            card.addView(row);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    act.push(new CustomerScreen(act, c.id));
                }
            });
            body.addView(card);
        }
        return body;
    }
}

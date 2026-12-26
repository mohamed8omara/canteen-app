package com.a2.alkanten.ui;

import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.ArabicDate;
import com.a2.alkanten.core.Expense;
import com.a2.alkanten.core.Money;
import com.a2.alkanten.core.Sale;

import java.util.List;

/** المصروفات: خروج فلوس من الخزنة أو المحفظة. */
public final class ExpensesScreen extends Screen {

    public ExpensesScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "المصروفات";
    }

    @Override
    public IconView.Kind rightIcon() {
        return IconView.Kind.PLUS;
    }

    @Override
    public void onRightIcon() {
        add(act);
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);

        LinearLayout addButton = Ui.iconButton(act, IconView.Kind.COINS, "تسجيل مصروف", R.color.primary);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                add(act);
            }
        });
        Ui.margin(addButton, 0, 0, 0, 12);
        body.addView(addButton);

        List<Expense> list = store.expensesBetween(0, Long.MAX_VALUE / 4);
        long total = 0;
        for (Expense e : list) total += e.amount;
        LinearLayout sum = Ui.card(act);
        sum.addView(Ui.t(act, "إجمالي المصروفات", 12, R.color.muted, true));
        sum.addView(Ui.t(act, Money.withCurrency(total), 20, R.color.red, true));
        body.addView(sum);

        if (list.isEmpty()) {
            body.addView(Ui.empty(act, "مفيش مصروفات مسجلة."));
            return body;
        }
        for (Expense e : list) {
            LinearLayout card = Ui.card(act);
            card.setPadding(Ui.dp(act, 12), Ui.dp(act, 9), Ui.dp(act, 12), Ui.dp(act, 9));
            LinearLayout row = Ui.row(act);
            LinearLayout mid = Ui.col(act);
            mid.addView(Ui.t(act, e.note.isEmpty() ? "مصروف" : e.note, 13, R.color.ink, true));
            mid.addView(Ui.t(act, ArabicDate.shortDate(e.at, null) + " · "
                    + (Sale.WALLET.equals(e.method) ? "محفظة" : "كاش"), 10.5f, R.color.faint, false));
            Ui.weighted(row, mid, 1f);
            row.addView(Ui.t(act, "-" + Money.format(e.amount), 14, R.color.red, true));
            card.addView(row);
            body.addView(card);
        }
        return body;
    }

    public static void add(final MainActivity act) {
        final EditText amount = Dialogs.number(act, "مثال: 150", "");
        final EditText note = Dialogs.textField(act, "مثال: كهربا", "");
        Dialogs.formValid(act, "مصروف جديد",
                new View[]{Dialogs.labelled(act, "المبلغ", amount),
                        Dialogs.labelled(act, "المصروف على إيه؟", note)}, "حفظ", new Dialogs.Submit() {
            @Override
            public boolean onSubmit() {
                final Long value = Money.parse(amount.getText().toString());
                if (value == null || value <= 0) {
                    act.toast("اكتب مبلغ صحيح");
                    return false;
                }
                final String what = note.getText().toString().trim();
                Dialogs.method(act, "المصروف خرج إزاي؟", new Dialogs.OnMethod() {
                    @Override
                    public void onMethod(String method) {
                        act.store.recordExpense(value, what.isEmpty() ? "مصروف" : what, method);
                        act.toast("اتسجل مصروف " + Money.withCurrency(value));
                        act.render();
                    }
                });
                return true;
            }
        });
    }
}

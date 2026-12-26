package com.a2.canteen.ui;

import android.view.View;
import android.widget.LinearLayout;

import com.a2.canteen.MainActivity;
import com.a2.canteen.R;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.core.Supplier;

import java.util.List;

/** الموردين: إضافة وتعديل وحذف. */
public final class SuppliersScreen extends Screen {

    public SuppliersScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "الموردين";
    }

    @Override
    public String subtitle() {
        int n = store.suppliers().size();
        return ArabicText.digits(n) + " " + ArabicText.plural(n, "مورد", "موردين", "موردين", "مورد");
    }

    @Override
    public String actionLabel() {
        return "مورد جديد";
    }

    @Override
    public void onAction() {
        Dialogs.supplierForm(act);
    }

    @Override
    public int navIndex() {
        return 3;
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);
        List<Supplier> suppliers = store.suppliers();
        if (suppliers.isEmpty()) {
            body.addView(Ui.empty(act, "مفيش موردين لسه. ضيف أول مورد من «مورد جديد»."));
            return body;
        }
        for (final Supplier s : suppliers) {
            LinearLayout card = Ui.card(act);
            card.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
            LinearLayout row = Ui.row(act);
            LinearLayout col = Ui.col(act);
            col.addView(Ui.t(act, s.name, 13.5f, R.color.ink, true));
            col.addView(Ui.t(act, s.phone.isEmpty() ? "من غير رقم" : ArabicText.toLatinDigits(s.phone),
                    10, R.color.faint, false));
            Ui.weighted(row, col, 1f);
            row.addView(Ui.pill(act, "تعديل", false));
            card.addView(row);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Dialogs.supplierForm(act, s);
                }
            });
            body.addView(card);
        }
        return body;
    }
}

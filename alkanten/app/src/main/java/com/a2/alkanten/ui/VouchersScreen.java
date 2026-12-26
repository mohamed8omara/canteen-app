package com.a2.alkanten.ui;

import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.ArabicDate;
import com.a2.alkanten.core.ArabicText;
import com.a2.alkanten.core.Money;
import com.a2.alkanten.core.Sale;
import com.a2.alkanten.core.Voucher;

import java.util.List;

/** البونات: سحب نقدي بغرض واسم شخص وصورة. */
public final class VouchersScreen extends Screen {

    public VouchersScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "البونات";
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

        LinearLayout addButton = Ui.iconButton(act, IconView.Kind.RECEIPT, "بون سحب جديد", R.color.primary);
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                add(act);
            }
        });
        Ui.margin(addButton, 0, 0, 0, 12);
        body.addView(addButton);

        List<Voucher> list = store.vouchersBetween(0, Long.MAX_VALUE / 4);
        if (list.isEmpty()) {
            body.addView(Ui.empty(act, "مفيش بونات مسجلة."));
            return body;
        }
        for (Voucher v : list) {
            LinearLayout card = Ui.card(act);
            card.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
            LinearLayout row = Ui.row(act);
            LinearLayout mid = Ui.col(act);
            mid.addView(Ui.t(act, v.purpose.isEmpty() ? "بون" : v.purpose, 13, R.color.ink, true));
            mid.addView(Ui.t(act, (v.person.isEmpty() ? "" : v.person + " · ")
                    + ArabicDate.shortDate(v.at, null) + " · "
                    + (Sale.WALLET.equals(v.method) ? "محفظة" : "كاش"), 10.5f, R.color.faint, false));
            if (!v.images.isEmpty()) {
                mid.addView(Ui.t(act, ArabicText.digits(v.images.size()) + " صورة", 10.5f,
                        R.color.primary, true));
            }
            Ui.weighted(row, mid, 1f);
            row.addView(Ui.t(act, "-" + Money.format(v.amount), 14, R.color.red, true));
            card.addView(row);
            body.addView(card);
        }
        return body;
    }

    public static void add(final MainActivity act) {
        final EditText amount = Dialogs.number(act, "مبلغ البون", "");
        final EditText purpose = Dialogs.textField(act, "الغرض من السحب", "");
        final EditText person = Dialogs.textField(act, "اسم الشخص المستلم", "");
        Dialogs.form(act, "بون سحب", new View[]{amount, purpose, person}, "حفظ", new Dialogs.OnYes() {
            @Override
            public void onYes() {
                final Long value = Money.parse(amount.getText().toString());
                if (value == null || value <= 0) {
                    act.toast("اكتب مبلغ صحيح");
                    return;
                }
                final String p = purpose.getText().toString().trim();
                final String who = person.getText().toString().trim();
                Dialogs.method(act, "البون خرج إزاي؟", new Dialogs.OnMethod() {
                    @Override
                    public void onMethod(String method) {
                        final long id = act.store.recordVoucher(value, p, who, method);
                        act.toast("اتسجل بون " + Money.withCurrency(value));
                        act.addPhotoFromCamera(new MainActivity.PhotoResult() {
                            @Override
                            public void onPhoto(String path) {
                                act.store.addVoucherImage(id, path);
                                act.render();
                            }
                        });
                        act.render();
                    }
                });
            }
        });
    }
}

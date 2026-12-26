package com.a2.alkanten.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.ArabicDate;
import com.a2.alkanten.core.ArabicText;
import com.a2.alkanten.core.Money;
import com.a2.alkanten.core.Sale;
import com.a2.alkanten.core.Voucher;

import java.util.List;

/**
 * البونات: سحب نقدي بغرض واسم شخص وصورة.
 * الصورة شرط قبل الصرف — مفيش بون بيتسجل من غير صورة.
 */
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
        Ui.margin(addButton, 0, 0, 0, 6);
        body.addView(addButton);

        TextView hint = Ui.t(act, "البون لازم يتصوّر قبل ما الفلوس تخرج من الخزنة.", 11, R.color.muted, false);
        hint.setGravity(android.view.Gravity.CENTER);
        Ui.margin(hint, 0, 0, 0, 12);
        body.addView(hint);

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
            final List<String> shots = v.images;
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Dialogs.photos(act, "صور البون", shots);
                }
            });
            body.addView(card);
        }
        return body;
    }

    /** البيانات → طريقة الصرف → تصوير البون → وبعدها بس يتسجل الخروج. */
    public static void add(final MainActivity act) {
        final EditText amount = Dialogs.number(act, "مثال: 200", "");
        final EditText purpose = Dialogs.textField(act, "مثال: سلفة", "");
        final EditText person = Dialogs.textField(act, "مثال: محمود", "");
        Dialogs.formValid(act, "بون سحب",
                new View[]{Dialogs.labelled(act, "مبلغ البون", amount),
                        Dialogs.labelled(act, "الغرض من السحب", purpose),
                        Dialogs.labelled(act, "اسم الشخص المستلم", person)},
                "التالي", new Dialogs.Submit() {
            @Override
            public boolean onSubmit() {
                final Long value = Money.parse(amount.getText().toString());
                if (value == null || value <= 0) {
                    act.toast("اكتب مبلغ صحيح");
                    return false;
                }
                final String p = purpose.getText().toString().trim();
                final String who = person.getText().toString().trim();
                if (who.isEmpty()) {
                    act.toast("اكتب اسم اللي هياخد البون");
                    return false;
                }
                Dialogs.method(act, "البون خرج إزاي؟", new Dialogs.OnMethod() {
                    @Override
                    public void onMethod(String method) {
                        shoot(act, value, p, who, method);
                    }
                });
                return true;
            }
        });
    }

    private static void shoot(final MainActivity act, final long value, final String purpose,
                              final String person, final String method) {
        act.addPhotoFromCamera(new MainActivity.PhotoResult() {
            @Override
            public void onPhoto(String path) {
                if (path == null) {
                    askAgain(act, value, purpose, person, method);
                    return;
                }
                save(act, value, purpose, person, method, path);
            }
        });
    }

    private static void shootGallery(final MainActivity act, final long value, final String purpose,
                                     final String person, final String method) {
        act.addPhotoFromGallery(new MainActivity.PhotoResult() {
            @Override
            public void onPhoto(String path) {
                if (path == null) {
                    askAgain(act, value, purpose, person, method);
                    return;
                }
                save(act, value, purpose, person, method, path);
            }
        });
    }

    private static void save(MainActivity act, long value, String purpose, String person,
                             String method, String path) {
        long id = act.store.recordVoucher(value, purpose, person, method);
        act.store.addVoucherImage(id, path);
        act.toast("اتسجل بون " + Money.withCurrency(value));
        act.render();
    }

    private static void askAgain(final MainActivity act, final long value, final String purpose,
                                 final String person, final String method) {
        new AlertDialog.Builder(act)
                .setTitle("لازم تصوّر البون")
                .setMessage("الصورة شرط قبل الصرف. مفيش صورة = مفيش بون ومفيش خروج فلوس من الخزنة.")
                .setPositiveButton("صوّر دلوقتي", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        shoot(act, value, purpose, person, method);
                    }
                })
                .setNeutralButton("من المعرض", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        shootGallery(act, value, purpose, person, method);
                    }
                })
                .setNegativeButton("إلغاء البون", null)
                .show();
    }
}

package com.a2.alkanten.ui;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.ArabicText;
import com.a2.alkanten.core.Item;
import com.a2.alkanten.core.Money;

/** تفاصيل الصنف زي التصميم: صورة، أسعار، والربح المتوقع. */
public final class ItemScreen extends Screen {

    private final long itemId;

    public ItemScreen(MainActivity act, long itemId) {
        super(act);
        this.itemId = itemId;
    }

    @Override
    public String title() {
        return "تفاصيل الصنف";
    }

    @Override
    public IconView.Kind rightIcon() {
        return IconView.Kind.BOX;
    }

    @Override
    public View buildBody() {
        final Item it = store.item(itemId);
        LinearLayout body = Ui.col(act);
        if (it == null) {
            body.addView(Ui.empty(act, "الصنف مش موجود."));
            return body;
        }

        LinearLayout card = Ui.card(act);
        LinearLayout top = Ui.row(act);
        TextView pic = Ui.t(act, it.name.isEmpty() ? "؟" : it.name.substring(0, 1), 34,
                R.color.primary, true);
        pic.setGravity(Gravity.CENTER);
        pic.setBackground(Ui.round(act, R.color.blue_soft, 20));
        pic.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 96), Ui.dp(act, 96)));
        top.addView(pic);

        LinearLayout info = Ui.col(act);
        info.setPadding(Ui.dp(act, 14), 0, 0, 0);
        info.addView(Ui.t(act, it.name, 19, R.color.ink, true));
        TextView status = Ui.pill(act, it.stock > 0 ? "متوفر" : "خلص",
                it.stock > 0 ? R.color.white : R.color.white,
                it.stock > 0 ? R.color.green : R.color.red);
        LinearLayout statusRow = Ui.row(act);
        statusRow.setPadding(0, Ui.dp(act, 8), 0, 0);
        statusRow.addView(status);
        info.addView(statusRow);
        info.addView(Ui.t(act, "المخزون: " + ArabicText.digits(it.stock) + " قطعة", 12,
                R.color.muted, false));
        Ui.weighted(top, info, 1f);
        card.addView(top);
        body.addView(card);

        LinearLayout stats = Ui.row(act);
        stats.addView(statBox("سعر البيع", it.price, R.color.red), weight());
        stats.addView(Ui.gap(act, 8));
        stats.addView(statBox("ربح القطعة", it.margin, R.color.green), weight());
        stats.addView(Ui.gap(act, 8));
        stats.addView(statBox("سعر الشراء", it.cost, R.color.blue), weight());
        Ui.margin(stats, 0, 0, 0, 12);
        body.addView(stats);

        LinearLayout expected = Ui.col(act);
        expected.setBackground(Ui.round(act, R.color.primary_light, 16));
        expected.setGravity(Gravity.CENTER);
        expected.setPadding(Ui.dp(act, 14), Ui.dp(act, 14), Ui.dp(act, 14), Ui.dp(act, 14));
        TextView title = Ui.t(act, "إجمالي الربح المتوقع للمخزون", 13, R.color.ink, true);
        title.setGravity(Gravity.CENTER);
        expected.addView(title);
        TextView amount = Ui.t(act, Money.withCurrency(it.expectedProfit()), 26, R.color.green, true);
        amount.setGravity(Gravity.CENTER);
        expected.addView(amount);
        TextView detail = Ui.t(act, "(" + ArabicText.digits(Math.max(0, it.stock)) + " قطعة × "
                + Money.format(it.margin) + " جنيه)", 11.5f, R.color.muted, false);
        detail.setGravity(Gravity.CENTER);
        expected.addView(detail);
        body.addView(expected);
        return body;
    }

    private LinearLayout.LayoutParams weight() {
        return new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
    }

    private View statBox(String label, long amount, int colorRes) {
        LinearLayout box = Ui.col(act);
        box.setBackground(Ui.round(act, R.color.surface, 14));
        box.setGravity(Gravity.CENTER);
        box.setPadding(Ui.dp(act, 8), Ui.dp(act, 12), Ui.dp(act, 8), Ui.dp(act, 12));
        box.setElevation(Ui.dp(act, 1));
        TextView l = Ui.t(act, label, 11.5f, R.color.muted, true);
        l.setGravity(Gravity.CENTER);
        box.addView(l);
        TextView v = Ui.t(act, Money.format(amount) + " ج.م", 17, colorRes, true);
        v.setGravity(Gravity.CENTER);
        box.addView(v);
        return box;
    }

    @Override
    public View bottomBar() {
        LinearLayout bar = Ui.row(act);
        LinearLayout edit = Ui.iconButton(act, IconView.Kind.EDIT, "تعديل", R.color.primary);
        edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ItemForm.show(act, store.item(itemId));
            }
        });
        LinearLayout delete = Ui.iconButton(act, IconView.Kind.TRASH, "حذف", R.color.red);
        delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialogs.confirm(act, "حذف الصنف", "الصنف هيتشال من القائمة. الحركات القديمة بتفضل زي ما هي.",
                        new Dialogs.OnYes() {
                            @Override
                            public void onYes() {
                                store.archiveItem(itemId);
                                act.pop();
                            }
                        });
            }
        });
        Ui.weighted(bar, edit, 1f);
        bar.addView(Ui.gap(act, 8));
        Ui.weighted(bar, delete, 1f);
        return bar;
    }
}

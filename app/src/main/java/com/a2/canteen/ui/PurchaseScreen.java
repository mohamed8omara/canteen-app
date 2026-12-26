package com.a2.canteen.ui;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.a2.canteen.MainActivity;
import com.a2.canteen.R;
import com.a2.canteen.core.ArabicDate;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.core.Money;
import com.a2.canteen.core.MoneyRules;
import com.a2.canteen.core.PurchaseLine;
import com.a2.canteen.data.Photos;

import java.util.List;

/** فاتورة الشراء: المورد، البنود (عدد + شراء + ربح = بيع)، والإجمالي. */
public final class PurchaseScreen extends Screen {

    public PurchaseScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "فاتورة شراء";
    }

    @Override
    public String subtitle() {
        return ArabicDate.full(System.currentTimeMillis(), null);
    }

    @Override
    public String actionLabel() {
        return "إلغاء";
    }

    @Override
    public void onAction() {
        for (String path : act.purchasePhotoDraft) Photos.delete(path);
        act.purchasePhotoDraft.clear();
        act.purchaseDraft.clear();
        act.open(new ItemsScreen(act));
    }

    @Override
    public int navIndex() {
        return 3;
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);

        // المورد
        LinearLayout supplierCard = Ui.card(act);
        LinearLayout srow = Ui.row(act);
        srow.addView(Ui.t(act, "المورد", 11.5f, R.color.muted, true));
        srow.addView(Ui.spacer(act));
        String name = act.purchaseSupplierName == null || act.purchaseSupplierName.isEmpty()
                ? "اختار المورد" : act.purchaseSupplierName;
        srow.addView(Ui.t(act, name, 13.5f,
                act.purchaseSupplierId == 0 ? R.color.faint : R.color.ink, true));
        supplierCard.addView(srow);
        supplierCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialogs.pickSupplier(act);
            }
        });
        body.addView(supplierCard);

        // عناوين الأعمدة
        LinearLayout head = Ui.row(act);
        head.setPadding(Ui.dp(act, 14), 0, Ui.dp(act, 14), Ui.dp(act, 6));
        Ui.weighted(head, Ui.t(act, "الصنف", 10.5f, R.color.muted, true), 1f);
        head.addView(col("العدد"));
        head.addView(col("الشراء"));
        head.addView(col("البيع"));
        body.addView(head);

        List<PurchaseLine> lines = act.purchaseDraft;
        if (lines.isEmpty()) {
            body.addView(Ui.empty(act, "مفيش بنود. دوس «ضيف بند»."));
        } else {
            for (final PurchaseLine l : lines) {
                LinearLayout card = Ui.card(act);
                card.setPadding(Ui.dp(act, 14), Ui.dp(act, 10), Ui.dp(act, 14), Ui.dp(act, 10));
                LinearLayout row = Ui.row(act);

                LinearLayout col = Ui.col(act);
                col.addView(Ui.t(act, l.itemName, 13, R.color.ink, true));
                col.addView(Ui.t(act, "ربح " + Money.format(l.unitMargin) + " للقطعة",
                        10, R.color.faint, false));
                Ui.weighted(row, col, 1f);
                row.addView(value(ArabicText.digits(l.qty), R.color.ink));
                row.addView(value(Money.format(l.unitCost), R.color.muted));
                row.addView(value(Money.format(l.unitPrice), R.color.green));

                card.addView(row);
                card.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        act.purchaseDraft.remove(l);
                        refresh();
                        return true;
                    }
                });
                body.addView(card);
            }
        }

        // الإجمالي
        long total = 0;
        for (PurchaseLine l : lines) total += l.total();
        LinearLayout totalCard = Ui.card(act);
        LinearLayout trow = Ui.row(act);
        trow.addView(Ui.t(act, "إجمالي الفاتورة", 11.5f, R.color.muted, true));
        trow.addView(Ui.spacer(act));
        trow.addView(Ui.t(act, Money.withCurrency(total), 18, R.color.ink, true));
        totalCard.addView(trow);
        body.addView(totalCard);

        body.addView(Ui.t(act, "سعر البيع = الشراء + الربح، وبيتحدّث سعر الصنف على طول بعد الحفظ.",
                10, R.color.faint, false));

        LinearLayout photoCard = Ui.card(act);
        LinearLayout photoHost = Ui.col(act);
        photoCard.addView(photoHost);
        PhotoStrip.mount(act, photoHost, act.purchasePhotoDraft, true, null);
        body.addView(photoCard);
        return body;
    }

    private TextView col(String text) {
        TextView v = Ui.t(act, text, 10.5f, R.color.muted, true);
        v.setGravity(Gravity.CENTER);
        v.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 62),
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return v;
    }

    private TextView value(String text, int colorRes) {
        TextView v = Ui.t(act, text, 13, colorRes, true);
        v.setGravity(Gravity.CENTER);
        v.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 62),
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return v;
    }

    @Override
    public View bottomBar() {
        LinearLayout bar = Ui.row(act);
        TextView save = Ui.button(act, "حفظ الفاتورة", true);
        TextView add = Ui.button(act, "ضيف بند", false);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                save();
            }
        });
        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialogs.purchaseLine(act);
            }
        });
        Ui.weighted(bar, save, 1f);
        bar.addView(Ui.gap(act, 10));
        Ui.weighted(bar, add, 1f);
        return bar;
    }

    private void save() {
        if (act.purchaseDraft.isEmpty()) {
            Toast.makeText(act, "ضيف بند الأول", Toast.LENGTH_SHORT).show();
            return;
        }
        // سؤال ٥: كل فاتورة لازم صورة. الحفظ من غير صورة مسموح بس بعد تأكيد.
        if (MoneyRules.PHOTO_REQUIRED && act.purchasePhotoDraft.isEmpty()) {
            Dialogs.photoWarning(act, "الفاتورة من غير صورة", new Runnable() {
                @Override
                public void run() {
                    saveNow();
                }
            }, new Runnable() {
                @Override
                public void run() {
                    act.addPhotoFromCamera(new MainActivity.PhotoResult() {
                        @Override
                        public void onPhoto(String path) {
                            act.purchasePhotoDraft.add(path);
                            refresh();
                        }
                    });
                }
            });
            return;
        }
        saveNow();
    }

    private void saveNow() {
        // فاتورة الشراء لازم مورد + بند واحد على الأقل.
        if (MoneyRules.PURCHASE_REQUIRES_INVOICE && act.purchaseSupplierId == 0) {
            Toast.makeText(act, "اختار المورد الأول", Toast.LENGTH_SHORT).show();
            return;
        }
        long total = 0;
        for (PurchaseLine l : act.purchaseDraft) total += l.total();
        long purchaseId = store.recordPurchase(act.purchaseSupplierId, act.purchaseSupplierName,
                act.purchaseDraft);
        for (String path : act.purchasePhotoDraft) {
            store.addPurchaseImage(purchaseId, path);
        }
        act.purchasePhotoDraft.clear();
        act.purchaseDraft.clear();
        Toast.makeText(act, "اتحفظت الفاتورة " + Money.withCurrency(total), Toast.LENGTH_SHORT).show();
        act.open(new ItemsScreen(act));
    }
}

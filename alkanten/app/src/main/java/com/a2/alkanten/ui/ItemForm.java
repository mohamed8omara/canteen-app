package com.a2.alkanten.ui;

import android.view.View;
import android.widget.EditText;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.Item;
import com.a2.alkanten.core.Money;
import com.a2.alkanten.core.MoneyRules;

/** إضافة أو تعديل صنف. سعر البيع = الشراء + الربح. */
public final class ItemForm {

    private ItemForm() {}

    public static void show(final MainActivity act, final Item existing) {
        final EditText name = Dialogs.textField(act, "اسم الصنف", existing == null ? "" : existing.name);
        final EditText cost = Dialogs.number(act, "سعر الشراء للقطعة",
                existing == null ? "" : Money.format(existing.cost));
        final EditText margin = Dialogs.number(act, "الربح للقطعة",
                existing == null ? "" : Money.format(existing.margin));
        final EditText stock = Dialogs.number(act, "المخزون (عدد القطع)",
                existing == null ? "" : String.valueOf(existing.stock));

        View[] fields = new View[]{name, cost, margin, stock};
        Dialogs.form(act, existing == null ? "صنف جديد" : "تعديل " + existing.name, fields, "حفظ",
                new Dialogs.OnYes() {
                    @Override
                    public void onYes() {
                        String n = name.getText().toString().trim();
                        if (n.isEmpty()) {
                            act.toast("اكتب اسم الصنف");
                            return;
                        }
                        long c = parse(cost.getText().toString());
                        long m = parse(margin.getText().toString());
                        int s = (int) Math.max(0, parseInt(stock.getText().toString()));
                        long id = existing == null ? 0 : existing.id;

                        if (MoneyRules.PREVENT_DUPLICATE_ITEMS) {
                            Item same = act.store.itemByName(n, id);
                            if (same != null) {
                                act.toast("فيه صنف اسمه «" + n + "» بالفعل");
                                return;
                            }
                        }
                        Item item = new Item(id, n, c, m, Item.priceFor(c, m), s, true);
                        act.store.saveItem(item);
                        act.render();
                    }
                });
    }

    private static long parse(String text) {
        Long v = Money.parse(text);
        return v == null ? 0 : v;
    }

    private static long parseInt(String text) {
        try {
            return Long.parseLong(com.a2.alkanten.core.ArabicText.toLatinDigits(text).trim());
        } catch (Exception e) {
            return 0;
        }
    }
}

package com.a2.alkanten.ui;

import android.view.View;
import android.widget.EditText;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.core.ArabicText;
import com.a2.alkanten.core.Item;
import com.a2.alkanten.core.Money;
import com.a2.alkanten.core.MoneyRules;

/** إضافة أو تعديل صنف. سعر البيع = الشراء + الربح. */
public final class ItemForm {

    private ItemForm() {}

    public static void show(final MainActivity act, final Item existing) {
        final EditText name = Dialogs.textField(act, "مثال: شيبس", existing == null ? "" : existing.name);
        // الصفر بيظهر فاضي عشان الكتابة تبقى أسهل من مسح رقم موجود.
        final EditText cost = Dialogs.number(act, "مثال: 10",
                existing == null || existing.cost == 0 ? "" : Money.format(existing.cost));
        final EditText margin = Dialogs.number(act, "مثال: 2",
                existing == null || existing.margin == 0 ? "" : Money.format(existing.margin));
        final EditText stock = Dialogs.number(act, "مثال: 24",
                existing == null || existing.stock == 0 ? "" : ArabicText.digits(existing.stock));

        View[] fields = new View[]{
                Dialogs.labelled(act, "اسم الصنف", name),
                Dialogs.labelled(act, "سعر الشراء للقطعة", cost),
                Dialogs.labelled(act, "الربح للقطعة", margin),
                Dialogs.labelled(act, "المخزون (عدد القطع)", stock)};
        Dialogs.formValid(act, existing == null ? "صنف جديد" : "تعديل " + existing.name, fields, "حفظ",
                new Dialogs.Submit() {
                    @Override
                    public boolean onSubmit() {
                        String n = name.getText().toString().trim();
                        if (n.isEmpty()) {
                            act.toast("اكتب اسم الصنف");
                            return false;
                        }
                        Long c = Money.parse(cost.getText().toString());
                        if (c == null) {
                            act.toast("اكتب سعر الشراء بالأرقام");
                            return false;
                        }
                        Long m = Money.parse(margin.getText().toString());
                        if (m == null) {
                            act.toast("اكتب الربح بالأرقام");
                            return false;
                        }
                        String st = ArabicText.toLatinDigits(stock.getText().toString()).trim();
                        int s = 0;
                        if (!st.isEmpty()) {
                            try {
                                s = Integer.parseInt(st);
                            } catch (NumberFormatException e) {
                                act.toast("المخزون لازم يكون عدد صحيح");
                                return false;
                            }
                        }
                        if (s < 0) s = 0;
                        long id = existing == null ? 0 : existing.id;

                        if (MoneyRules.PREVENT_DUPLICATE_ITEMS) {
                            Item same = act.store.itemByName(n, id);
                            if (same != null) {
                                act.toast("فيه صنف اسمه «" + n + "» بالفعل");
                                return false;
                            }
                        }
                        Item item = new Item(id, n, c, m, Item.priceFor(c, m), s, true);
                        act.store.saveItem(item);
                        act.render();
                        return true;
                    }
                });
    }
}

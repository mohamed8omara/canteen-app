package com.a2.alkanten.ui;

import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.Customer;

/** إضافة أو تعديل عميل. */
public final class CustomerForm {

    private CustomerForm() {}

    public static void show(final MainActivity act, final Customer existing) {
        final EditText name = Dialogs.textField(act, "مثال: أحمد", existing == null ? "" : existing.name);
        final EditText phone = Dialogs.textField(act, "01xxxxxxxxx", existing == null ? "" : existing.phone);
        final CheckBox wallet = new CheckBox(act);
        wallet.setText("عليه محفظة إلكترونية");
        wallet.setTextColor(Ui.color(act, R.color.ink));
        wallet.setChecked(existing != null && existing.wallet);

        Dialogs.formValid(act, existing == null ? "عميل جديد" : "تعديل العميل",
                new View[]{Dialogs.labelled(act, "اسم العميل", name),
                        Dialogs.labelled(act, "رقم الموبايل", phone), wallet}, "حفظ", new Dialogs.Submit() {
                    @Override
                    public boolean onSubmit() {
                        String n = name.getText().toString().trim();
                        if (n.isEmpty()) {
                            act.toast("اكتب اسم العميل");
                            return false;
                        }
                        Customer cu = existing == null
                                ? new Customer(0, n, phone.getText().toString().trim(), wallet.isChecked(), true)
                                : new Customer(existing.id, n, phone.getText().toString().trim(),
                                wallet.isChecked(), true);
                        act.store.saveCustomer(cu);
                        act.render();
                        return true;
                    }
                });
    }
}

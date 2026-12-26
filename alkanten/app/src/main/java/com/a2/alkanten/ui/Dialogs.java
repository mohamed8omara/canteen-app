package com.a2.alkanten.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.Customer;
import com.a2.alkanten.core.Item;
import com.a2.alkanten.core.Money;
import com.a2.alkanten.core.Sale;
import com.a2.alkanten.core.Supplier;

import java.util.ArrayList;
import java.util.List;

/** حوارات مشتركة بين الشاشات. */
public final class Dialogs {

    public interface OnMethod {
        void onMethod(String method);
    }

    public interface OnCustomer {
        void onCustomer(Customer customer);
    }

    public interface OnItem {
        void onItem(Item item);
    }

    public interface OnSupplier {
        void onSupplier(Supplier supplier);
    }

    public interface OnYes {
        void onYes();
    }

    public interface OnText {
        void onText(String text);
    }

    private Dialogs() {}

    public static void alert(Context c, String title, String message) {
        new AlertDialog.Builder(c)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("تم", null)
                .show();
    }

    public static void confirm(Context c, String title, String message, final OnYes yes) {
        new AlertDialog.Builder(c)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton("إلغاء", null)
                .setPositiveButton("متابعة", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        yes.onYes();
                    }
                })
                .show();
    }

    /** كاش ولا محفظة. */
    public static void method(Context c, String title, final OnMethod cb) {
        new AlertDialog.Builder(c)
                .setTitle(title)
                .setItems(new String[]{"كاش (الخزنة)", "محفظة إلكترونية"}, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        cb.onMethod(which == 0 ? Sale.CASH : Sale.WALLET);
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    public static void pickCustomer(MainActivity act, String title, final OnCustomer cb) {
        final List<Customer> list = act.store.customers();
        if (list.isEmpty()) {
            alert(act, "مفيش عملاء", "ضيف عميل الأول من شاشة العملاء.");
            return;
        }
        String[] labels = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            Customer cu = list.get(i);
            long b = act.store.customerBalance(cu.id);
            String tail = b > 0 ? " — عليه " + Money.format(b) : (b < 0 ? " — له " + Money.format(-b) : "");
            labels[i] = cu.name + tail;
        }
        new AlertDialog.Builder(act)
                .setTitle(title)
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        cb.onCustomer(list.get(which));
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    public static void pickItem(MainActivity act, String title, final OnItem cb) {
        final List<Item> list = act.store.items();
        if (list.isEmpty()) {
            alert(act, "مفيش أصناف", "ضيف صنف الأول من شاشة الأصناف.");
            return;
        }
        String[] labels = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            Item it = list.get(i);
            labels[i] = it.name + " — شراء " + Money.format(it.cost) + " · بيع " + Money.format(it.price);
        }
        new AlertDialog.Builder(act)
                .setTitle(title)
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        cb.onItem(list.get(which));
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    public static void pickSupplier(MainActivity act, String title, final OnSupplier cb) {
        final List<Supplier> list = act.store.suppliers();
        if (list.isEmpty()) {
            alert(act, "مفيش موردين", "ضيف مورد الأول من تبويب الموردين.");
            return;
        }
        String[] labels = new String[list.size()];
        for (int i = 0; i < list.size(); i++) labels[i] = list.get(i).name;
        new AlertDialog.Builder(act)
                .setTitle(title)
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        cb.onSupplier(list.get(which));
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    /** حوار فيه حقول، وزر حفظ. */
    public static void form(Context c, String title, View[] fields, String positive, final OnYes save) {
        LinearLayout box = Ui.col(c);
        box.setPadding(Ui.dp(c, 18), Ui.dp(c, 10), Ui.dp(c, 18), Ui.dp(c, 4));
        for (View v : fields) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            p.bottomMargin = Ui.dp(c, 8);
            box.addView(v, p);
        }
        ScrollView scroll = new ScrollView(c);
        scroll.addView(box);
        new AlertDialog.Builder(c)
                .setTitle(title)
                .setView(scroll)
                .setNegativeButton("إلغاء", null)
                .setPositiveButton(positive, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        save.onYes();
                    }
                })
                .show();
    }

    public static void text(Context c, String title, String hint, String value, final OnText cb) {
        final EditText e = Ui.textField(c, hint);
        e.setText(value == null ? "" : value);
        form(c, title, new View[]{e}, "حفظ", new OnYes() {
            @Override
            public void onYes() {
                cb.onText(e.getText().toString().trim());
            }
        });
    }

    public static EditText number(Context c, String hint, String value) {
        EditText e = Ui.numberField(c, hint);
        e.setText(value == null ? "" : value);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        return e;
    }

    public static EditText textField(Context c, String hint, String value) {
        EditText e = Ui.textField(c, hint);
        e.setText(value == null ? "" : value);
        return e;
    }

    public static TextView label(Context c, String text) {
        TextView v = Ui.t(c, text, 12, R.color.muted, true);
        v.setPadding(0, Ui.dp(c, 2), 0, Ui.dp(c, 2));
        return v;
    }

    public static List<String> names(List<?> list) {
        List<String> out = new ArrayList<>();
        for (Object o : list) out.add(String.valueOf(o));
        return out;
    }
}

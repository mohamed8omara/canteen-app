package com.a2.alkanten.ui;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.widget.ImageView;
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
import com.a2.alkanten.core.ArabicDate;
import com.a2.alkanten.core.Customer;
import com.a2.alkanten.core.Cycle;
import com.a2.alkanten.core.Item;
import com.a2.alkanten.core.Money;
import com.a2.alkanten.core.Sale;
import com.a2.alkanten.core.Supplier;
import com.a2.alkanten.data.Photos;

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

    /** الفترة اللي المستخدم بيختارها قبل ما نطلّع كشف أو تقرير. */
    public interface OnPeriod {
        void onPeriod(long from, long to, String label);
    }

    /** الشهر الحالي / الشهر اللي فات / دورة التقريشة / كل الفترة. */
    public static void period(Context c, int cycleStartDay, final OnPeriod cb) {
        final long now = System.currentTimeMillis();
        final String[] labels = {
                "الشهر الحالي",
                "الشهر اللي فات",
                "دورة التقريشة الحالية",
                "كل الفترة من الأول",
        };
        new AlertDialog.Builder(c)
                .setTitle("كشف الفترة")
                .setItems(labels, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        long from;
                        long to;
                        if (which == 0) {
                            from = ArabicDate.startOfMonth(now, null);
                            to = ArabicDate.endOfDay(now, null);
                        } else if (which == 1) {
                            long prev = ArabicDate.startOfMonth(now, null) - 1;
                            from = ArabicDate.startOfMonth(prev, null);
                            to = ArabicDate.endOfMonth(prev, null);
                        } else if (which == 2) {
                            from = Cycle.startOfCycle(now, cycleStartDay, null);
                            to = ArabicDate.endOfDay(now, null);
                        } else {
                            from = Long.MIN_VALUE / 4;
                            to = Long.MAX_VALUE / 4;
                        }
                        cb.onPeriod(from, to, labels[which]);
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    /** حفظ بفحص: لو رجّع false الحوار بيفضل مفتوح والبيانات مش بتضيع. */
    public interface Submit {
        boolean onSubmit();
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

    public static void pickCustomer(final MainActivity act, String title, final OnCustomer cb) {
        final List<Customer> list = act.store.customers();
        if (list.isEmpty()) {
            new AlertDialog.Builder(act)
                    .setTitle("مفيش عملاء لسه")
                    .setMessage("ضيف عميل جديد دلوقتي وبعدها نكمّل البيعة.")
                    .setPositiveButton("إضافة عميل", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            CustomerForm.show(act, null);
                        }
                    })
                    .setNegativeButton("إلغاء", null)
                    .show();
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

    /**
     * خانة بعنوان ظاهر فوقها. العنوان بيفضل باين بعد الكتابة،
     * والـ hint بيبقى مثال بس.
     */
    public static View labelled(Context c, String label, View field) {
        LinearLayout box = Ui.col(c);
        TextView l = Ui.t(c, label, 12, R.color.muted, true);
        l.setPadding(Ui.dp(c, 2), 0, Ui.dp(c, 2), Ui.dp(c, 4));
        box.addView(l);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.bottomMargin = Ui.dp(c, 10);
        box.addView(field, p);
        return box;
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

    /**
     * حوار حفظ بفحص: الزر مش بيقفل الحوار غير لما onSubmit ترجّع true.
     * كل النماذج اللي فيها أرقام أو أسماء إجبارية بتستخدم دي.
     */
    public static AlertDialog formValid(Context c, String title, View[] fields, String positive,
                                        final Submit submit) {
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
        final AlertDialog dialog = new AlertDialog.Builder(c)
                .setTitle(title)
                .setView(scroll)
                .setNegativeButton("إلغاء", null)
                .setPositiveButton(positive, null)
                .create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (submit.onSubmit()) dialog.dismiss();
                    }
                });
            }
        });
        dialog.show();
        return dialog;
    }

    /** يعرض صور الحركة (فاتورة شراء أو بون) بالحجم الكامل. */
    public static void photos(Context c, String title, List<String> paths) {
        if (paths == null || paths.isEmpty()) {
            alert(c, title, "مفيش صور متسجلة على الحركة دي.");
            return;
        }
        LinearLayout box = Ui.col(c);
        box.setPadding(Ui.dp(c, 10), Ui.dp(c, 8), Ui.dp(c, 10), Ui.dp(c, 8));
        for (String path : paths) {
            Bitmap bmp = Photos.load(path, 1400);
            if (bmp == null) {
                TextView miss = Ui.t(c, "الصورة مش موجودة على الجهاز", 12, R.color.red, false);
                miss.setPadding(0, Ui.dp(c, 6), 0, Ui.dp(c, 6));
                box.addView(miss);
                continue;
            }
            ImageView iv = new ImageView(c);
            iv.setAdjustViewBounds(true);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setImageBitmap(bmp);
            iv.setPadding(0, 0, 0, Ui.dp(c, 10));
            box.addView(iv);
        }
        ScrollView scroll = new ScrollView(c);
        scroll.addView(box);
        new AlertDialog.Builder(c)
                .setTitle(title)
                .setView(scroll)
                .setPositiveButton("تم", null)
                .show();
    }

    public static List<String> names(List<?> list) {
        List<String> out = new ArrayList<>();
        for (Object o : list) out.add(String.valueOf(o));
        return out;
    }
}

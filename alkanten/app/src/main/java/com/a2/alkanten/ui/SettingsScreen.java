package com.a2.alkanten.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.net.Uri;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.alkanten.BuildInfo;
import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.ArabicText;
import com.a2.alkanten.data.Backup;
import com.a2.alkanten.data.OldImport;
import com.a2.alkanten.data.Store;
import com.a2.alkanten.updater.Updater;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** الإعدادات: الدورة، الخط، النسخ الاحتياطي، استيراد القديم، والتحديث. */
public final class SettingsScreen extends Screen {

    private static final String[] SIZES = {"صغير", "عادي", "كبير", "كبير جداً"};
    private static final float[] VALUES = {0.9f, 1f, 1.15f, 1.3f};

    public SettingsScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "الإعدادات";
    }

    @Override
    public IconView.Kind rightIcon() {
        return IconView.Kind.GEAR;
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);

        body.addView(Ui.section(act, "التقريشة والحسابات"));
        body.addView(item("يوم بداية التقريشة",
                "الدورة تبدأ يوم " + ArabicText.digits(store.cycleStartDay()),
                IconView.Kind.CALENDAR, new Runnable() {
                    public void run() {
                        cycleDay();
                    }
                }));

        body.addView(Ui.section(act, "الشكل"));
        float scale = store.getFloat(Store.KEY_FONT_SCALE, 1f);
        int current = 1;
        for (int i = 0; i < VALUES.length; i++) {
            if (Math.abs(VALUES[i] - scale) < 0.01f) current = i;
        }
        body.addView(item("حجم الخط", SIZES[current], IconView.Kind.EDIT, new Runnable() {
            public void run() {
                fontScale();
            }
        }));

        body.addView(Ui.section(act, "البيانات"));
        body.addView(item("نسخة احتياطية", "احفظ نسخة من كل البيانات", IconView.Kind.SAVE,
                new Runnable() {
                    public void run() {
                        exportBackup();
                    }
                }));
        body.addView(item("استعادة نسخة", "ترجّع البيانات من ملف", IconView.Kind.RECEIPT,
                new Runnable() {
                    public void run() {
                        restoreBackup();
                    }
                }));
        body.addView(item("استيراد بيانات الكانتين القديم", "من ملف قاعدة البيانات",
                IconView.Kind.CLIPBOARD, new Runnable() {
                    public void run() {
                        importOld();
                    }
                }));

        body.addView(Ui.section(act, "التطبيق"));
        body.addView(item("تحديث التطبيق", "النسخة الحالية " + BuildInfo.VERSION_NAME,
                IconView.Kind.CHART, new Runnable() {
                    public void run() {
                        Updater.checkNow(act);
                    }
                }));
        body.addView(item("عن التطبيق", "الكانتين | AL KANTEN", IconView.Kind.SHOP,
                new Runnable() {
                    public void run() {
                        Dialogs.alert(act, "الكانتين | AL KANTEN",
                                "نسخة " + BuildInfo.VERSION_NAME + "\n"
                                        + "إدارة المبيعات والمخزون والعملاء والحسابات.\n"
                                        + "البيانات محفوظة على الجهاز — اعمل نسخة احتياطية كل فترة.");
                    }
                }));
        return body;
    }

    private View item(String title, String subtitle, IconView.Kind icon, final Runnable action) {
        LinearLayout card = Ui.card(act);
        card.setPadding(Ui.dp(act, 12), Ui.dp(act, 11), Ui.dp(act, 12), Ui.dp(act, 11));
        LinearLayout row = Ui.row(act);
        LinearLayout mid = Ui.col(act);
        mid.addView(Ui.t(act, title, 13.5f, R.color.ink, true));
        mid.addView(Ui.t(act, subtitle, 11, R.color.muted, false));
        Ui.weighted(row, mid, 1f);
        row.addView(IconView.of(act, icon, Ui.color(act, R.color.primary), 20));
        card.addView(row);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                action.run();
            }
        });
        return card;
    }

    private void cycleDay() {
        final EditText day = Dialogs.number(act, "مثال: 18",
                String.valueOf(store.cycleStartDay()));
        Dialogs.formValid(act, "يوم بداية التقريشة",
                new View[]{Dialogs.labelled(act, "اليوم (1-28)", day)}, "حفظ", new Dialogs.Submit() {
            @Override
            public boolean onSubmit() {
                int v;
                try {
                    v = Integer.parseInt(ArabicText.toLatinDigits(day.getText().toString()).trim());
                } catch (Exception e) {
                    act.toast("رقم غير صحيح");
                    return false;
                }
                if (v < 1 || v > 28) {
                    act.toast("اختار يوم من 1 لـ 28");
                    return false;
                }
                store.setInt(Store.KEY_CYCLE_START, v);
                act.toast("اتحفظ يوم البداية");
                act.render();
                return true;
            }
        });
    }

    private void fontScale() {
        final float scale = store.getFloat(Store.KEY_FONT_SCALE, 1f);
        int current = 1;
        for (int i = 0; i < VALUES.length; i++) {
            if (Math.abs(VALUES[i] - scale) < 0.01f) current = i;
        }
        new android.app.AlertDialog.Builder(act)
                .setTitle("حجم الخط")
                .setSingleChoiceItems(SIZES, current, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int which) {
                        store.setFloat(Store.KEY_FONT_SCALE, VALUES[which]);
                        d.dismiss();
                        act.reloadFontScale();
                    }
                })
                .show();
    }

    private void exportBackup() {
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date());
        act.saveFile("alkanten-" + stamp + ".db", "application/octet-stream",
                new MainActivity.FileResult() {
                    @Override
                    public void onFile(Uri uri) {
                        String error = Backup.export(act, store, uri);
                        Dialogs.alert(act, error == null ? "تم" : "مشكلة",
                                error == null ? "اتحفظت النسخة الاحتياطية." : error);
                    }
                });
    }

    private void restoreBackup() {
        Dialogs.confirm(act, "استعادة نسخة",
                "الاستعادة بتستبدل البيانات الحالية كلها. خد نسخة من الحالية الأول.",
                new Dialogs.OnYes() {
                    @Override
                    public void onYes() {
                        act.openFile("*/*", new MainActivity.FileResult() {
                            @Override
                            public void onFile(Uri uri) {
                                String error = Backup.restore(act, store, uri);
                                if (error == null) {
                                    act.reloadFontScale();
                                    Dialogs.alert(act, "تم", "رجعت البيانات من النسخة الاحتياطية.");
                                } else {
                                    Dialogs.alert(act, "مشكلة", error);
                                }
                            }
                        });
                    }
                });
    }

    private void importOld() {
        if (store.hasData()) {
            Dialogs.confirm(act, "استيراد فوق البيانات",
                    "فيه بيانات متسجلة بالفعل. الاستيراد بيضيف بيانات القديم فوقها "
                            + "(مش بيمسح حاجة). تحب تكمّل؟",
                    new Dialogs.OnYes() {
                        @Override
                        public void onYes() {
                            doImportOld();
                        }
                    });
            return;
        }
        doImportOld();
    }

    private void doImportOld() {
        final Uri auto = OldImport.findDownloadsUri(act);
        if (auto != null) {
            askPaidThenImport(auto, "لقيت نسخة الكانتين القديم في التنزيلات.");
            return;
        }
        Dialogs.alert(act, "استيراد بيانات الكانتين القديم",
                "أندرويد بيمنع التطبيق يقرا ملفات تطبيق تاني، فالنسخة لازم تيجي من بره.\n\n"
                        + "من التطبيق القديم: الإعدادات ← نسخة احتياطية، وبعدين اختار الملف هنا.\n"
                        + "أو حط الملف في مجلد التنزيلات باسم canteen_v2.db.");
        act.openFile("*/*", new MainActivity.FileResult() {
            @Override
            public void onFile(Uri uri) {
                askPaidThenImport(uri, "هيتم استيراد الملف اللي اخترته.");
            }
        });
    }

    /** قبل الاستيراد: الفواتير القديمة مدفوعة ولا لسه عليها؟ */
    private void askPaidThenImport(final Uri uri, String message) {
        final CheckBox paid = new CheckBox(act);
        paid.setText("الفواتير القديمة مدفوعة");
        paid.setTextColor(Ui.color(act, R.color.ink));
        paid.setChecked(true);

        TextView hint = Ui.t(act,
                "لو العلامة موجودة: مستحق الموردين يبدأ من صفر، وفلوس الفواتير القديمة بتتحسب خارجة من الخزنة وقتها.\n"
                        + "لو محمد لسه عليه فلوس لموردين من فواتير قديمة، يشيل العلامة عشان المستحق يبان.",
                11.5f, R.color.muted, false);

        LinearLayout box = Ui.col(act);
        box.setPadding(Ui.dp(act, 18), Ui.dp(act, 6), Ui.dp(act, 18), Ui.dp(act, 6));
        TextView msg = Ui.t(act, message, 12.5f, R.color.ink, false);
        msg.setPadding(0, 0, 0, Ui.dp(act, 6));
        box.addView(msg);

        TextView warn = Ui.t(act, "مفيش رجوع بعد الاستيراد — اعمل نسخة احتياطية الأول.",
                12, R.color.red, true);
        warn.setPadding(0, 0, 0, Ui.dp(act, 8));
        box.addView(warn);
        box.addView(paid);
        box.addView(hint);

        new AlertDialog.Builder(act)
                .setTitle("استيراد بيانات القديم")
                .setView(box)
                .setPositiveButton("استورد", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        String result = OldImport.importFromUri(act, store, uri, paid.isChecked());
                        Dialogs.alert(act, "الاستيراد", result);
                        act.render();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }
}

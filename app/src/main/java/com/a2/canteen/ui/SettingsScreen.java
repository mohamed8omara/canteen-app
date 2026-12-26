package com.a2.canteen.ui;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.canteen.BuildInfo;
import com.a2.canteen.MainActivity;
import com.a2.canteen.R;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.updater.Updater;

/** الإعدادات: يوم بداية الدورة، مقاس الخط، والتحديث. */
public final class SettingsScreen extends Screen {

    public SettingsScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "الإعدادات";
    }

    @Override
    public String subtitle() {
        return "نسخة " + ArabicText.digits(BuildInfo.VERSION_NAME);
    }

    @Override
    public int navIndex() {
        return 0;
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);

        LinearLayout cycle = Ui.card(act);
        LinearLayout row = Ui.row(act);
        LinearLayout col = Ui.col(act);
        col.addView(Ui.t(act, "يوم بداية الدورة", 13, R.color.ink, true));
        col.addView(Ui.t(act, "الشهر بيبدأ يوم " + ArabicText.digits(store.cycleStartDay())
                + " في الشهر", 10.5f, R.color.faint, false));
        Ui.weighted(row, col, 1f);
        row.addView(Ui.pill(act, "تغيير", false));
        cycle.addView(row);
        cycle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialogs.cycleStartDay(act);
            }
        });
        body.addView(cycle);

        LinearLayout font = Ui.card(act);
        LinearLayout frow = Ui.row(act);
        LinearLayout fcol = Ui.col(act);
        fcol.addView(Ui.t(act, "مقاس الخط", 13, R.color.ink, true));
        float scale = store.getFloat(com.a2.canteen.data.Store.KEY_FONT_SCALE, 1f);
        String size = scale <= 0.95f ? "صغير" : (scale <= 1.05f ? "عادي" : (scale <= 1.18f ? "كبير" : "أكبر"));
        fcol.addView(Ui.t(act, "دلوقتي: " + size, 10.5f, R.color.faint, false));
        Ui.weighted(frow, fcol, 1f);
        frow.addView(Ui.pill(act, "تغيير", false));
        font.addView(frow);
        font.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialogs.fontScale(act);
            }
        });
        body.addView(font);

        LinearLayout backup = Ui.card(act);
        LinearLayout brow = Ui.row(act);
        LinearLayout bcol = Ui.col(act);
        bcol.addView(Ui.t(act, "نسخة احتياطية", 13, R.color.ink, true));
        bcol.addView(Ui.t(act, "بتحفظ " + com.a2.canteen.data.Backup.FILE_NAME
                + " في التنزيلات — للتطبيق الجديد", 10.5f, R.color.faint, false));
        Ui.weighted(brow, bcol, 1f);
        brow.addView(Ui.pill(act, "احفظ", false));
        backup.addView(brow);
        backup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String path = com.a2.canteen.data.Backup.exportToDownloads(act, store);
                android.widget.Toast.makeText(act,
                        path == null ? "النسخة ما اتحفظتش — جرّب تاني" : "اتحفظت في " + path,
                        android.widget.Toast.LENGTH_LONG).show();
            }
        });
        body.addView(backup);

        LinearLayout update = Ui.card(act);
        LinearLayout urow = Ui.row(act);
        LinearLayout ucol = Ui.col(act);
        ucol.addView(Ui.t(act, "تحديث التطبيق", 13, R.color.ink, true));
        ucol.addView(Ui.t(act, "بيتأكد من GitHub كل يوم لما تفتح التطبيق", 10.5f, R.color.faint, false));
        Ui.weighted(urow, ucol, 1f);
        TextView check = Ui.pill(act, "دوّر دلوقتي", false);
        urow.addView(check);
        update.addView(urow);
        update.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Updater.checkNow(act);
            }
        });
        body.addView(update);

        body.addView(Ui.t(act, "البيانات كلها متخزنة على الجهاز. مفيش حساب ولا إنترنت غير للتحديث.",
                10, R.color.faint, false));
        return body;
    }
}

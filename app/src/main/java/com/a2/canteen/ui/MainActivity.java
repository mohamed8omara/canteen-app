package com.a2.canteen.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.a2.canteen.BuildInfo;
import com.a2.canteen.R;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.data.Db;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Three screens and a thin header: the whole app. */
public class MainActivity extends Activity implements SellView.Host, TodayView.Host {

    private Db db;
    private Palette p;
    private FrameLayout pageHost;
    private FrameLayout rootFrame;
    private LinearLayout bar;
    private final TextView[] tabs = new TextView[3];
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable hideBar = new Runnable() {
        @Override
        public void run() {
            bar.setVisibility(View.GONE);
            bar.removeAllViews();
        }
    };

    private SellView sellView;
    private TodayView todayView;
    private ReportView reportView;
    private int current = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        p = Palette.of(this);
        db = new Db(this);
        setContentView(buildRoot());
        show(0);
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                UpdateManager.autoCheck(MainActivity.this);
            }
        }, 1200);
    }

    private View buildRoot() {
        LinearLayout root = Ui.column(this);
        root.setBackgroundColor(p.bg);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout header = Ui.row(this);
        header.setPadding(Ui.dp(this, 18), Ui.dp(this, 10), Ui.dp(this, 18), Ui.dp(this, 4));
        TextView title = Ui.bold(this, getString(R.string.app_name), 18, p.text);
        title.setLayoutParams(Ui.lpWeight(1));
        header.addView(title);
        TextView settings = Ui.bold(this, getString(R.string.settings), 13, p.textMuted);
        settings.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
        settings.setClickable(true);
        settings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSettings();
            }
        });
        header.addView(settings);
        root.addView(header);

        rootFrame = new FrameLayout(this);
        rootFrame.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        pageHost = new FrameLayout(this);
        rootFrame.addView(pageHost, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        bar = new LinearLayout(this);
        bar.setVisibility(View.GONE);
        FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.gravity = Gravity.BOTTOM;
        barLp.setMargins(Ui.dp(this, 12), 0, Ui.dp(this, 12), Ui.dp(this, 12));
        rootFrame.addView(bar, barLp);
        root.addView(rootFrame);

        LinearLayout tabBar = Ui.row(this);
        tabBar.setBackgroundColor(p.surface);
        tabBar.setPadding(Ui.dp(this, 8), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 6));
        tabs[0] = tab(getString(R.string.tab_sell));
        tabs[1] = tab(getString(R.string.tab_today));
        tabs[2] = tab(getString(R.string.tab_report));
        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            tabs[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    show(index);
                }
            });
            tabBar.addView(tabs[i], Ui.lpWeight(1));
        }
        root.addView(tabBar);
        return root;
    }

    private TextView tab(String label) {
        TextView t = Ui.bold(this, label, 14, p.textMuted);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));
        t.setClickable(true);
        return t;
    }

    private void updateTabs() {
        for (int i = 0; i < tabs.length; i++) {
            boolean on = i == current;
            tabs[i].setTextColor(on ? p.onPrimary : p.textMuted);
            tabs[i].setBackground(on ? Ui.round(this, p.primary, 14) : null);
        }
    }

    private void show(int index) {
        if (index == current) {
            refreshCurrent();
            return;
        }
        current = index;
        pageHost.removeAllViews();
        View view;
        if (index == 0) {
            if (sellView == null) sellView = new SellView(this, db, p, this);
            view = sellView;
        } else if (index == 1) {
            if (todayView == null) todayView = new TodayView(this, db, p, this);
            view = todayView;
        } else {
            if (reportView == null) reportView = new ReportView(this, db, p);
            view = reportView;
        }
        pageHost.addView(view);
        ((Refreshable) view).refresh();
        updateTabs();
    }

    private void refreshCurrent() {
        View child = pageHost.getChildAt(0);
        if (child instanceof Refreshable) ((Refreshable) child).refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sellView != null) refreshCurrent();
    }

    @Override
    public void onDataChanged() {
        // Every screen reloads when it is shown; the visible one refreshes itself.
    }

    @Override
    public void openItems() {
        startActivity(new Intent(this, ItemsActivity.class));
    }

    @Override
    public void toast(CharSequence message, CharSequence actionLabel, final Runnable action) {
        bar.removeAllViews();
        LinearLayout row = Ui.row(this);
        row.setBackground(Ui.round(this, 0xFF1B211E, 14));
        row.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        TextView text = Ui.text(this, message, 14, 0xFFF3F6F4);
        text.setLayoutParams(Ui.lpWeight(1));
        row.addView(text);
        if (actionLabel != null) {
            TextView act = Ui.bold(this, actionLabel, 14, 0xFF8FE0B4);
            act.setPadding(Ui.dp(this, 12), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));
            act.setClickable(true);
            act.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (action != null) action.run();
                    handler.removeCallbacks(hideBar);
                    hideBar.run();
                }
            });
            row.addView(act);
        }
        bar.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        bar.setVisibility(View.VISIBLE);
        handler.removeCallbacks(hideBar);
        handler.postDelayed(hideBar, 4500);
    }

    private void showSettings() {
        LinearLayout box = Ui.column(this);
        box.setPadding(0, Ui.dp(this, 6), 0, 0);
        final AlertDialog dialog = new AlertDialog.Builder(this).setView(box).create();

        box.addView(settingsRow(getString(R.string.manage_items), new Runnable() {
            @Override
            public void run() {
                dialog.dismiss();
                openItems();
            }
        }));
        box.addView(settingsRow(getString(R.string.whats_new), new Runnable() {
            @Override
            public void run() {
                dialog.dismiss();
                showChangelog();
            }
        }));
        box.addView(settingsRow(getString(R.string.check_update), new Runnable() {
            @Override
            public void run() {
                dialog.dismiss();
                UpdateManager.check(MainActivity.this, true);
            }
        }));
        TextView version = Ui.text(this, getString(R.string.app_version,
                ArabicText.digits(BuildInfo.VERSION_NAME)), 12, p.textMuted);
        version.setPadding(Ui.dp(this, 20), Ui.dp(this, 14), Ui.dp(this, 20), Ui.dp(this, 14));
        box.addView(version);

        dialog.show();
    }

    private TextView settingsRow(String label, final Runnable action) {
        TextView t = Ui.text(this, label, 16, p.text);
        t.setPadding(Ui.dp(this, 20), Ui.dp(this, 14), Ui.dp(this, 20), Ui.dp(this, 14));
        t.setClickable(true);
        t.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                action.run();
            }
        });
        return t;
    }

    private void showChangelog() {
        String text = readAsset("CHANGELOG.md");
        if (text.isEmpty()) text = getString(R.string.update_notes_empty);
        TextView body = Ui.text(this, text, 14, p.text);
        body.setLineSpacing(Ui.dp(this, 4), 1f);
        body.setPadding(Ui.dp(this, 20), Ui.dp(this, 8), Ui.dp(this, 20), Ui.dp(this, 8));
        ScrollView scroll = new ScrollView(this);
        scroll.addView(body);
        new AlertDialog.Builder(this)
                .setTitle(R.string.changelog)
                .setView(scroll)
                .setPositiveButton(R.string.close, null)
                .show();
    }

    private String readAsset(String name) {
        try {
            InputStream in = getAssets().open(name);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
            in.close();
            return new String(out.toByteArray(), "UTF-8");
        } catch (IOException e) {
            return "";
        }
    }
}

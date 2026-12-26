package com.a2.canteen.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.canteen.R;

/** Small helpers that keep every screen looking the same. */
public final class Ui {

    /** Font size multiplier from settings. */
    public static float scale = 1f;

    private Ui() {}

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static int color(Context c, int res) {
        return c.getResources().getColor(res);
    }

    public static float sp(float base) {
        return base * scale;
    }

    public static TextView t(Context c, CharSequence s, float size, int colorRes, boolean bold) {
        TextView v = new TextView(c);
        v.setText(s);
        v.setTextSize(sp(size));
        v.setTextColor(color(c, colorRes));
        v.setLineSpacing(dp(c, 1), 1f);
        if (bold) v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return v;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static LinearLayout col(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static GradientDrawable round(Context c, int colorRes, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color(c, colorRes));
        d.setCornerRadius(dp(c, radiusDp));
        return d;
    }

    public static GradientDrawable outlined(Context c, int colorRes, float radiusDp, int strokeColorRes) {
        GradientDrawable d = round(c, colorRes, radiusDp);
        d.setStroke(dp(c, 1.5f), color(c, strokeColorRes));
        return d;
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = col(c);
        l.setBackground(round(c, R.color.surface, 16));
        l.setPadding(dp(c, 14), dp(c, 11), dp(c, 14), dp(c, 11));
        margin(l, 0, 0, 0, 9);
        return l;
    }

    public static void margin(View v, int l, int t, int r, int b) {
        ViewGroup.LayoutParams p = v.getLayoutParams();
        if (!(p instanceof ViewGroup.MarginLayoutParams)) {
            p = new LinearLayout.LayoutParams(
                    p == null ? ViewGroup.LayoutParams.WRAP_CONTENT : p.width,
                    p == null ? ViewGroup.LayoutParams.WRAP_CONTENT : p.height);
        }
        ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) p;
        Context c = v.getContext();
        m.setMargins(dp(c, l), dp(c, t), dp(c, r), dp(c, b));
        v.setLayoutParams(m);
    }

    public static void width(View v, int dpWidth) {
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(v.getContext(), dpWidth),
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    /** Adds a child with weight 1 on the horizontal axis. */
    public static void weighted(LinearLayout parent, View child, float weight) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, weight);
        parent.addView(child, p);
    }

    public static View spacer(Context c) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        return v;
    }

    public static View gap(Context c, int w) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(c, w), 1));
        return v;
    }

    public static TextView pill(Context c, String text, boolean gold) {
        TextView v = t(c, text, 10, gold ? R.color.gold : R.color.green, true);
        v.setBackground(round(c, gold ? R.color.gold_soft : R.color.green_soft, 9));
        v.setPadding(dp(c, 8), dp(c, 3), dp(c, 8), dp(c, 3));
        return v;
    }

    public static TextView button(Context c, String text, boolean solid) {
        TextView v = t(c, text, 12.5f, solid ? R.color.surface : R.color.green, true);
        if (solid) {
            v.setBackground(round(c, R.color.green, 13));
        } else {
            v.setBackground(outlined(c, R.color.surface, 13, R.color.green));
        }
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(c, 8), dp(c, 10), dp(c, 8), dp(c, 10));
        v.setClickable(true);
        return v;
    }

    public static TextView action(Context c, String text, View.OnClickListener l) {
        TextView v = t(c, text, 12, R.color.muted, true);
        v.setPadding(dp(c, 4), dp(c, 4), dp(c, 4), dp(c, 4));
        v.setOnClickListener(l);
        return v;
    }

    public static TextView section(Context c, String text) {
        TextView v = t(c, text, 12.5f, R.color.ink, true);
        margin(v, 2, 8, 2, 8);
        return v;
    }

    public static EditText field(Context c, String hint, int inputType) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setHintTextColor(color(c, R.color.faint));
        e.setTextColor(color(c, R.color.ink));
        e.setTextSize(sp(15));
        e.setInputType(inputType);
        e.setSingleLine(true);
        e.setBackground(round(c, R.color.field, 12));
        e.setPadding(dp(c, 12), dp(c, 10), dp(c, 12), dp(c, 10));
        return e;
    }

    public static EditText numberField(Context c, String hint) {
        return field(c, hint, InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
    }

    public static EditText textField(Context c, String hint) {
        return field(c, hint, InputType.TYPE_CLASS_TEXT);
    }

    public static EditText phoneField(Context c, String hint) {
        return field(c, hint, InputType.TYPE_CLASS_PHONE);
    }

    public static TextView circle(Context c, String letter, boolean gold) {
        TextView v = t(c, letter, 15, gold ? R.color.gold : R.color.green, true);
        v.setBackground(round(c, gold ? R.color.gold_soft : R.color.green_soft, 22));
        v.setGravity(Gravity.CENTER);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(c, 40), dp(c, 40)));
        return v;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(color(c, R.color.line));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 0.7f)));
        p.topMargin = dp(c, 6);
        p.bottomMargin = dp(c, 6);
        v.setLayoutParams(p);
        return v;
    }

    /** Empty-state line used when a list has nothing in it. */
    public static TextView empty(Context c, String text) {
        TextView v = t(c, text, 12, R.color.faint, false);
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(c, 14), dp(c, 22), dp(c, 14), dp(c, 22));
        v.setBackground(round(c, R.color.surface, 16));
        return v;
    }
}

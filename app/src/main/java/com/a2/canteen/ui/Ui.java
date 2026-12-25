package com.a2.canteen.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Small builders so every screen shares the same spacing and shapes. */
public final class Ui {

    private Ui() {}

    public static int dp(Context c, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, c.getResources().getDisplayMetrics()));
    }

    public static GradientDrawable round(Context c, int color, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(color);
        d.setCornerRadius(dp(c, radiusDp));
        return d;
    }

    public static GradientDrawable roundStroke(Context c, int fill, int stroke, float radiusDp, float strokeDp) {
        GradientDrawable d = round(c, fill, radiusDp);
        d.setStroke(dp(c, strokeDp), stroke);
        return d;
    }

    public static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static TextView text(Context c, CharSequence s, float sp, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        return t;
    }

    public static TextView bold(Context c, CharSequence s, float sp, int color) {
        TextView t = text(c, s, sp, color);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    /** Card container: white surface, 18dp corners, 14dp inside. */
    public static LinearLayout card(Context c, Palette p) {
        LinearLayout l = column(c);
        l.setBackground(round(c, p.surface, 18));
        int pad = dp(c, 14);
        l.setPadding(pad, pad, pad, pad);
        return l;
    }

    /** Filled pill button. */
    public static TextView button(Context c, Palette p, CharSequence label, int fill, int labelColor) {
        TextView t = bold(c, label, 15, labelColor);
        t.setGravity(Gravity.CENTER);
        t.setBackground(round(c, fill, 14));
        int padH = dp(c, 16);
        int padV = dp(c, 12);
        t.setPadding(padH, padV, padH, padV);
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    /** Outlined button on the page background. */
    public static TextView outlineButton(Context c, Palette p, CharSequence label) {
        TextView t = bold(c, label, 15, p.primary);
        t.setGravity(Gravity.CENTER);
        t.setBackground(roundStroke(c, 0x00000000, p.primary, 14, 1.5f));
        int padH = dp(c, 16);
        int padV = dp(c, 11);
        t.setPadding(padH, padV, padH, padV);
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    public static View spacer(Context c, float heightDp) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, heightDp)));
        return v;
    }

    public static View divider(Context c, Palette p) {
        View v = new View(c);
        v.setBackgroundColor(p.divider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 0.7f)));
        v.setLayoutParams(lp);
        return v;
    }

    public static LinearLayout.LayoutParams lpMatchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public static LinearLayout.LayoutParams lpWeight(float weight) {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
    }

    public static void margins(View v, int left, int top, int right, int bottom) {
        ViewGroup.LayoutParams raw = v.getLayoutParams();
        if (raw instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) raw).setMargins(left, top, right, bottom);
            v.setLayoutParams(raw);
        }
    }
}

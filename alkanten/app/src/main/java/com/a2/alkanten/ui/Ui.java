package com.a2.alkanten.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.alkanten.R;

/** أدوات صغيرة تخلي كل الشاشات بنفس الشكل. */
public final class Ui {

    /** مضاعف حجم الخط من الإعدادات. */
    public static float scale = 1f;

    public static final String FONT = "sans-serif";
    public static final String FONT_MEDIUM = "sans-serif-medium";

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
        v.setTypeface(Typeface.create(bold ? FONT_MEDIUM : FONT, bold ? Typeface.BOLD : Typeface.NORMAL));
        return v;
    }

    public static TextView white(Context c, CharSequence s, float size, boolean bold) {
        return t(c, s, size, R.color.white, bold);
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return l;
    }

    public static LinearLayout col(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return l;
    }

    public static GradientDrawable round(Context c, int colorRes, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color(c, colorRes));
        d.setCornerRadius(dp(c, radiusDp));
        return d;
    }

    public static GradientDrawable roundColor(int color, float radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radiusPx);
        return d;
    }

    public static GradientDrawable outlined(Context c, int colorRes, float radiusDp, int strokeColorRes) {
        GradientDrawable d = round(c, colorRes, radiusDp);
        d.setStroke(dp(c, 1.2f), color(c, strokeColorRes));
        return d;
    }

    public static GradientDrawable gradient(int from, int to, float radiusPx) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{from, to});
        d.setCornerRadius(radiusPx);
        return d;
    }

    /** بطاقة بيضا بزوايا دايرة وظل خفيف. */
    public static LinearLayout card(Context c) {
        LinearLayout l = col(c);
        l.setBackground(round(c, R.color.surface, 16));
        l.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
        l.setElevation(dp(c, 1.5f));
        margin(l, 0, 0, 0, 10);
        return l;
    }

    public static void margin(View v, int l, int t, int r, int b) {
        ViewGroup.LayoutParams p = v.getLayoutParams();
        if (!(p instanceof ViewGroup.MarginLayoutParams)) {
            p = new LinearLayout.LayoutParams(
                    p == null ? ViewGroup.LayoutParams.MATCH_PARENT : p.width,
                    p == null ? ViewGroup.LayoutParams.WRAP_CONTENT : p.height);
        }
        ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) p;
        Context c = v.getContext();
        m.setMargins(dp(c, l), dp(c, t), dp(c, r), dp(c, b));
        v.setLayoutParams(m);
    }

    public static void size(View v, int wDp, int hDp) {
        Context c = v.getContext();
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(c, wDp), dp(c, hDp)));
    }

    /** يضيف عنصر بوزن ١ على المحور الأفقي. */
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

    public static View vgap(Context c, int h) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(c, h)));
        return v;
    }

    public static TextView pill(Context c, String text, int colorRes, int softRes) {
        TextView v = t(c, text, 10.5f, colorRes, true);
        v.setBackground(round(c, softRes, 10));
        v.setPadding(dp(c, 9), dp(c, 3), dp(c, 9), dp(c, 3));
        return v;
    }

    public static TextView button(Context c, String text, int bgColorRes) {
        TextView v = t(c, text, 13, R.color.white, true);
        v.setBackground(round(c, bgColorRes, 14));
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(c, 10), dp(c, 12), dp(c, 10), dp(c, 12));
        v.setClickable(true);
        return v;
    }

    public static TextView outlineButton(Context c, String text, int colorRes) {
        TextView v = t(c, text, 13, colorRes, true);
        v.setBackground(outlined(c, R.color.surface, 14, colorRes));
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(c, 10), dp(c, 12), dp(c, 10), dp(c, 12));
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
        TextView v = t(c, text, 13, R.color.ink, true);
        margin(v, 2, 10, 2, 8);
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

    /** دايرة بلون. */
    public static android.widget.FrameLayout circle(Context c, int sizeDp, int bgColorRes) {
        android.widget.FrameLayout f = new android.widget.FrameLayout(c);
        f.setBackground(round(c, bgColorRes, sizeDp / 2f));
        f.setLayoutParams(new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp)));
        return f;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(color(c, R.color.line));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(c, 0.8f)));
        p.topMargin = dp(c, 6);
        p.bottomMargin = dp(c, 6);
        v.setLayoutParams(p);
        return v;
    }

    public static TextView empty(Context c, String text) {
        TextView v = t(c, text, 12.5f, R.color.faint, false);
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(c, 16), dp(c, 24), dp(c, 16), dp(c, 24));
        v.setBackground(round(c, R.color.surface, 16));
        return v;
    }

    /** خلفية قابلة للضغط مع لون خفيف عند اللمس. */
    public static StateListDrawable pressable(Context c, int normalRes, int pressedRes, float radiusDp) {
        StateListDrawable d = new StateListDrawable();
        d.addState(new int[]{android.R.attr.state_pressed}, round(c, pressedRes, radiusDp));
        d.addState(new int[]{}, round(c, normalRes, radiusDp));
        return d;
    }

    /** زر بلون وأيقونة بيضا جنب النص. */
    public static LinearLayout iconButton(Context c, IconView.Kind kind, String text, int bgColorRes) {
        LinearLayout l = row(c);
        l.setBackground(round(c, bgColorRes, 14));
        l.setGravity(Gravity.CENTER);
        l.setPadding(dp(c, 10), dp(c, 12), dp(c, 10), dp(c, 12));
        l.setClickable(true);
        l.addView(IconView.of(c, kind, color(c, R.color.white), 18));
        TextView t = t(c, text, 13, R.color.white, true);
        t.setPadding(dp(c, 7), 0, 0, 0);
        l.addView(t);
        return l;
    }

    /** شريط عنوان أزرق زي «القائمة الرئيسية». */
    public static TextView strip(Context c, String text) {
        TextView v = t(c, text, 13.5f, R.color.white, true);
        v.setBackground(round(c, R.color.primary, 12));
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(c, 10), dp(c, 10), dp(c, 10), dp(c, 10));
        return v;
    }
}

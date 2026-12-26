package com.a2.alkanten;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.alkanten.ui.Ui;

/** شاشة البداية: مظلة الكانتين، العربية، والاسم. */
public final class SplashActivity extends Activity {

    private static final int BLUE_TOP = 0xFF0C4FBB;
    private static final int BLUE_BOTTOM = 0xFF062E74;
    private static final int RED = 0xFFE23B3B;
    private static final int GOLD = 0xFFF5B301;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackground(Ui.gradient(BLUE_TOP, BLUE_BOTTOM, 0));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        root.addView(new Art(this), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout texts = Ui.col(this);
        texts.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tp.gravity = Gravity.BOTTOM;
        tp.bottomMargin = Ui.dp(this, 54);
        texts.setLayoutParams(tp);

        TextView arabic = new TextView(this);
        arabic.setText("الكانتين");
        arabic.setTextColor(Color.WHITE);
        arabic.setTextSize(46);
        arabic.setTypeface(android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.BOLD));
        arabic.setGravity(Gravity.CENTER);
        texts.addView(arabic);

        TextView latin = new TextView(this);
        latin.setText("AL KANTEN");
        latin.setTextColor(GOLD);
        latin.setTextSize(30);
        latin.setLetterSpacing(0.12f);
        latin.setTypeface(android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.BOLD));
        latin.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 2);
        texts.addView(latin, lp);

        TextView tag = new TextView(this);
        tag.setText("إدارة شاملة للمبيعات والمخزون\nوالعملاء والحسابات");
        tag.setTextColor(0xFFE8EEFB);
        tag.setTextSize(14);
        tag.setGravity(Gravity.CENTER);
        tag.setLineSpacing(Ui.dp(this, 5), 1f);
        LinearLayout.LayoutParams tgp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tgp.topMargin = Ui.dp(this, 14);
        texts.addView(tag, tgp);

        TextView line = new TextView(this);
        line.setText("◆");
        line.setTextColor(GOLD);
        line.setTextSize(10);
        line.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lineP = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lineP.topMargin = Ui.dp(this, 18);
        texts.addView(line, lineP);

        TextView motto = new TextView(this);
        motto.setText("معك في كل لحظة");
        motto.setTextColor(Color.WHITE);
        motto.setTextSize(18);
        motto.setGravity(Gravity.CENTER);
        motto.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.BOLD));
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mp.topMargin = Ui.dp(this, 10);
        texts.addView(motto, mp);

        root.addView(texts);
        setContentView(root);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            }
        }, 1500);
    }

    /** مظلة حمرا وبيضا فوق، رفوف، وعربية مليانة. */
    private static final class Art extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();

        Art(android.content.Context c) {
            super(c);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0) return;

            p.setColor(0x22FFFFFF);
            for (int side = 0; side < 2; side++) {
                float x = side == 0 ? w * 0.03f : w * 0.83f;
                for (int i = 0; i < 5; i++) {
                    r.set(x, h * (0.18f + i * 0.055f), x + w * 0.14f, h * (0.20f + i * 0.055f));
                    canvas.drawRoundRect(r, 6, 6, p);
                }
            }

            float awnH = h * 0.10f;
            float stripeW = w / 9f;
            for (int i = 0; i < 9; i++) {
                p.setColor(i % 2 == 0 ? RED : 0xFFFFFFFF);
                r.set(i * stripeW, 0, (i + 1) * stripeW, awnH);
                canvas.drawRect(r, p);
            }
            for (int i = 0; i < 9; i++) {
                p.setColor(i % 2 == 0 ? RED : 0xFFFFFFFF);
                canvas.drawCircle(i * stripeW + stripeW / 2f, awnH, stripeW / 2f, p);
            }

            float cx = w * 0.5f;
            float cy = h * 0.42f;
            float bw = w * 0.42f;
            float bh = h * 0.14f;
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFF2B233);
            r.set(cx - bw / 2f, cy - bh / 2f, cx + bw / 2f, cy + bh / 2f);
            canvas.drawRoundRect(r, 10, 10, p);
            p.setColor(0xFF1E5FD0);
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 3; j++) {
                    float x = cx - bw / 2f + 8 + i * (bw - 16) / 4f;
                    float y = cy - bh / 2f + 8 + j * (bh - 16) / 3f;
                    r.set(x, y, x + (bw - 24) / 4f, y + (bh - 24) / 3f);
                    canvas.drawRoundRect(r, 3, 3, p);
                }
            }
            p.setColor(0xFF8E9DB4);
            r.set(cx - bw * 0.56f, cy - bh * 0.9f, cx - bw * 0.42f, cy + bh * 0.2f);
            canvas.drawRoundRect(r, 6, 6, p);
            p.setColor(0xFF5B6B85);
            canvas.drawCircle(cx - bw * 0.34f, cy + bh * 0.62f, w * 0.022f, p);
            canvas.drawCircle(cx + bw * 0.34f, cy + bh * 0.62f, w * 0.022f, p);

            p.setColor(0xFFF7D14A);
            r.set(cx - bw * 0.34f, cy - bh * 1.55f, cx - bw * 0.1f, cy - bh * 0.35f);
            canvas.drawRoundRect(r, 8, 8, p);
            p.setColor(0xFFE23B3B);
            r.set(cx - bw * 0.06f, cy - bh * 1.35f, cx + bw * 0.14f, cy - bh * 0.35f);
            canvas.drawRoundRect(r, 8, 8, p);
            p.setColor(0xFF2A2A2A);
            r.set(cx + bw * 0.18f, cy - bh * 1.75f, cx + bw * 0.3f, cy - bh * 0.35f);
            canvas.drawRoundRect(r, 8, 8, p);
            p.setColor(0xFFFFD24D);
            r.set(cx + bw * 0.3f, cy - bh * 1.15f, cx + bw * 0.4f, cy - bh * 0.35f);
            canvas.drawRoundRect(r, 8, 8, p);
        }
    }
}

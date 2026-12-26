package com.a2.alkanten.updater;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

import com.a2.alkanten.R;
import com.a2.alkanten.ui.Ui;

/** The round download indicator: ring + percentage in the middle. */
public final class ProgressRing extends View {

    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private int progress = 0;

    public ProgressRing(Context context) {
        super(context);
        track.setStyle(Paint.Style.STROKE);
        track.setStrokeWidth(Ui.dp(context, 7));
        track.setColor(Ui.color(context, R.color.line));
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeWidth(Ui.dp(context, 7));
        arc.setStrokeCap(Paint.Cap.ROUND);
        arc.setColor(Ui.color(context, R.color.green));
        label.setColor(Ui.color(context, R.color.ink));
        label.setTextAlign(Paint.Align.CENTER);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        label.setTextSize(Ui.dp(context, 20));
    }

    public void setProgress(int value) {
        progress = Math.max(0, Math.min(100, value));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float size = Math.min(getWidth(), getHeight());
        float pad = Ui.dp(getContext(), 6);
        box.set((getWidth() - size) / 2f + pad, (getHeight() - size) / 2f + pad,
                (getWidth() + size) / 2f - pad, (getHeight() + size) / 2f - pad);
        canvas.drawArc(box, 0, 360, false, track);
        canvas.drawArc(box, -90, 360f * progress / 100f, false, arc);
        String text = com.a2.alkanten.core.ArabicText.digits(progress) + "٪";
        float y = box.centerY() - (label.descent() + label.ascent()) / 2f;
        canvas.drawText(text, box.centerX(), y, label);
    }
}

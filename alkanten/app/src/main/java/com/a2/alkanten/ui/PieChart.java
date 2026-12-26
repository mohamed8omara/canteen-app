package com.a2.alkanten.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** دايرة نسب: مبيعات، مصروفات، أرباح. */
public final class PieChart extends View {

    private long sales;
    private long expenses;
    private long profit;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public PieChart(Context c) {
        super(c);
        paint.setStyle(Paint.Style.FILL);
    }

    public void set(long sales, long expenses, long profit) {
        this.sales = Math.max(0, sales);
        this.expenses = Math.max(0, expenses);
        this.profit = Math.max(0, profit);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float size = Math.min(w, h);
        float pad = size * 0.06f;
        rect.set((w - size) / 2f + pad, (h - size) / 2f + pad,
                (w + size) / 2f - pad, (h + size) / 2f - pad);

        long total = sales + expenses + profit;
        if (total <= 0) {
            paint.setColor(0xFFE3EAF3);
            canvas.drawArc(rect, 0, 360, true, paint);
            return;
        }
        float start = -90;
        float sSweep = 360f * sales / total;
        float eSweep = 360f * expenses / total;
        float pSweep = 360f - sSweep - eSweep;

        paint.setColor(0xFF1565C0);
        canvas.drawArc(rect, start, sSweep, true, paint);
        start += sSweep;
        paint.setColor(0xFFF97316);
        canvas.drawArc(rect, start, eSweep, true, paint);
        start += eSweep;
        paint.setColor(0xFF16A34A);
        canvas.drawArc(rect, start, pSweep, true, paint);
    }
}

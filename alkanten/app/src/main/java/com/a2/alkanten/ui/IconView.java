package com.a2.alkanten.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** أيقونات مرسومة بالكود — نفس شكل أيقونات التصميم بلا ملفات صور. */
public final class IconView extends View {

    public enum Kind {
        MENU, BACK, CART, PEOPLE, BOX, TRUCK, CLIPBOARD, SAFE, COINS, RECEIPT, CHART,
        WALLET, CASH, SEARCH, CALENDAR, PLUS, MINUS, CHECK, SHARE, EDIT, TRASH, SAVE,
        PERSON_ADD, SHOP, CLOSE, PHONE, STORE, GEAR
    }

    private Kind kind = Kind.CART;
    private int color = Color.WHITE;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public IconView(Context c) {
        super(c);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        fill.setStyle(Paint.Style.FILL);
    }

    public static IconView of(Context c, Kind kind, int colorInt, int sizeDp) {
        IconView v = new IconView(c);
        v.kind = kind;
        v.color = colorInt;
        int px = Ui.dp(c, sizeDp);
        v.setLayoutParams(new android.widget.LinearLayout.LayoutParams(px, px));
        return v;
    }

    public void setKind(Kind k) {
        kind = k;
        invalidate();
    }

    public void setColorInt(int c) {
        color = c;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float s = Math.min(w, h);
        float pad = s * 0.16f;
        float l = pad, t = pad, r = w - pad, b = h - pad;
        float sw = Math.max(2f, s * 0.085f);
        paint.setColor(color);
        paint.setStrokeWidth(sw);
        fill.setColor(color);

        switch (kind) {
            case MENU:
                line(canvas, l, t + s * 0.16f, r, t + s * 0.16f);
                line(canvas, l, (t + b) / 2f, r, (t + b) / 2f);
                line(canvas, l, b - s * 0.16f, r, b - s * 0.16f);
                break;
            case BACK:
                line(canvas, r - s * 0.06f, t + s * 0.05f, l + s * 0.05f, (t + b) / 2f);
                line(canvas, l + s * 0.05f, (t + b) / 2f, r - s * 0.06f, b - s * 0.05f);
                break;
            case CLOSE:
                line(canvas, l, t, r, b);
                line(canvas, r, t, l, b);
                break;
            case SEARCH:
                canvas.drawCircle(l + s * 0.3f, t + s * 0.3f, s * 0.22f, paint);
                line(canvas, l + s * 0.45f, t + s * 0.45f, r, b);
                break;
            case CART: {
                Path p = new Path();
                p.moveTo(l, t + s * 0.06f);
                p.lineTo(l + s * 0.12f, t + s * 0.06f);
                p.lineTo(l + s * 0.24f, t + s * 0.56f);
                p.lineTo(r, t + s * 0.56f);
                p.lineTo(r - s * 0.1f, t + s * 0.2f);
                p.lineTo(l + s * 0.16f, t + s * 0.2f);
                canvas.drawPath(p, paint);
                canvas.drawCircle(l + s * 0.3f, b - s * 0.02f, s * 0.075f, fill);
                canvas.drawCircle(r - s * 0.14f, b - s * 0.02f, s * 0.075f, fill);
                break;
            }
            case PEOPLE:
                canvas.drawCircle(l + s * 0.22f, t + s * 0.18f, s * 0.14f, fill);
                rect.set(l - s * 0.02f, t + s * 0.38f, l + s * 0.46f, b);
                canvas.drawRoundRect(rect, s * 0.18f, s * 0.18f, fill);
                canvas.drawCircle(r - s * 0.16f, t + s * 0.26f, s * 0.11f, fill);
                rect.set(r - s * 0.34f, t + s * 0.44f, r + s * 0.02f, b - s * 0.06f);
                canvas.drawRoundRect(rect, s * 0.14f, s * 0.14f, fill);
                break;
            case BOX: {
                Path p = new Path();
                float cx = (l + r) / 2f;
                p.moveTo(cx, t);
                p.lineTo(r, t + s * 0.18f);
                p.lineTo(r, b - s * 0.16f);
                p.lineTo(cx, b);
                p.lineTo(l, b - s * 0.16f);
                p.lineTo(l, t + s * 0.18f);
                p.close();
                canvas.drawPath(p, paint);
                line(canvas, l, t + s * 0.18f, cx, t + s * 0.36f);
                line(canvas, r, t + s * 0.18f, cx, t + s * 0.36f);
                line(canvas, cx, t + s * 0.36f, cx, b - s * 0.02f);
                break;
            }
            case TRUCK:
                rect.set(l, t + s * 0.16f, l + s * 0.52f, b - s * 0.18f);
                canvas.drawRect(rect, paint);
                rect.set(l + s * 0.52f, t + s * 0.32f, r, b - s * 0.18f);
                canvas.drawRect(rect, paint);
                canvas.drawCircle(l + s * 0.2f, b - s * 0.06f, s * 0.08f, fill);
                canvas.drawCircle(r - s * 0.18f, b - s * 0.06f, s * 0.08f, fill);
                break;
            case CLIPBOARD:
                rect.set(l + s * 0.08f, t + s * 0.06f, r - s * 0.08f, b);
                canvas.drawRoundRect(rect, s * 0.08f, s * 0.08f, paint);
                rect.set(l + s * 0.3f, t, r - s * 0.3f, t + s * 0.12f);
                canvas.drawRoundRect(rect, s * 0.04f, s * 0.04f, fill);
                line(canvas, l + s * 0.2f, t + s * 0.34f, r - s * 0.2f, t + s * 0.34f);
                line(canvas, l + s * 0.2f, t + s * 0.52f, r - s * 0.2f, t + s * 0.52f);
                line(canvas, l + s * 0.2f, t + s * 0.7f, r - s * 0.34f, t + s * 0.7f);
                break;
            case SAFE:
                rect.set(l, t + s * 0.04f, r, b - s * 0.04f);
                canvas.drawRoundRect(rect, s * 0.1f, s * 0.1f, paint);
                canvas.drawCircle((l + r) / 2f, (t + b) / 2f, s * 0.14f, paint);
                line(canvas, (l + r) / 2f, (t + b) / 2f - s * 0.14f, (l + r) / 2f, (t + b) / 2f - s * 0.26f);
                break;
            case COINS:
                rect.set(l, b - s * 0.3f, r, b);
                canvas.drawOval(rect, fill);
                rect.set(l + s * 0.04f, b - s * 0.52f, r - s * 0.04f, b - s * 0.22f);
                canvas.drawOval(rect, fill);
                rect.set(l + s * 0.08f, b - s * 0.74f, r - s * 0.08f, b - s * 0.44f);
                canvas.drawOval(rect, fill);
                break;
            case RECEIPT: {
                Path p = new Path();
                p.moveTo(l + s * 0.06f, t);
                p.lineTo(r - s * 0.06f, t);
                p.lineTo(r - s * 0.06f, b);
                p.lineTo((l + r) / 2f, b - s * 0.12f);
                p.lineTo(l + s * 0.06f, b);
                p.close();
                canvas.drawPath(p, paint);
                line(canvas, l + s * 0.2f, t + s * 0.3f, r - s * 0.2f, t + s * 0.3f);
                line(canvas, l + s * 0.2f, t + s * 0.5f, r - s * 0.2f, t + s * 0.5f);
                break;
            }
            case CHART:
                fillBar(canvas, l, b, s * 0.24f, s * 0.34f);
                fillBar(canvas, l + s * 0.3f, b, s * 0.24f, s * 0.62f);
                fillBar(canvas, l + s * 0.6f, b, s * 0.24f, s * 0.46f);
                break;
            case WALLET:
                rect.set(l, t + s * 0.14f, r, b - s * 0.08f);
                canvas.drawRoundRect(rect, s * 0.12f, s * 0.12f, paint);
                rect.set(r - s * 0.3f, t + s * 0.36f, r, t + s * 0.6f);
                canvas.drawRoundRect(rect, s * 0.08f, s * 0.08f, fill);
                break;
            case CASH:
                rect.set(l, t + s * 0.18f, r, b - s * 0.18f);
                canvas.drawRoundRect(rect, s * 0.08f, s * 0.08f, paint);
                canvas.drawCircle((l + r) / 2f, (t + b) / 2f, s * 0.12f, paint);
                break;
            case CALENDAR:
                rect.set(l, t + s * 0.12f, r, b);
                canvas.drawRoundRect(rect, s * 0.1f, s * 0.1f, paint);
                line(canvas, l, t + s * 0.34f, r, t + s * 0.34f);
                line(canvas, l + s * 0.22f, t, l + s * 0.22f, t + s * 0.16f);
                line(canvas, r - s * 0.22f, t, r - s * 0.22f, t + s * 0.16f);
                break;
            case PLUS:
                line(canvas, (l + r) / 2f, t, (l + r) / 2f, b);
                line(canvas, l, (t + b) / 2f, r, (t + b) / 2f);
                break;
            case MINUS:
                line(canvas, l, (t + b) / 2f, r, (t + b) / 2f);
                break;
            case CHECK:
                line(canvas, l, (t + b) / 2f, (l + r) / 2f - s * 0.02f, b - s * 0.02f);
                line(canvas, (l + r) / 2f - s * 0.02f, b - s * 0.02f, r, t + s * 0.02f);
                break;
            case SHARE:
                canvas.drawCircle(l + s * 0.06f, (t + b) / 2f, s * 0.11f, fill);
                canvas.drawCircle(r - s * 0.08f, t + s * 0.1f, s * 0.11f, fill);
                canvas.drawCircle(r - s * 0.08f, b - s * 0.1f, s * 0.11f, fill);
                line(canvas, l + s * 0.16f, (t + b) / 2f, r - s * 0.18f, t + s * 0.16f);
                line(canvas, l + s * 0.16f, (t + b) / 2f, r - s * 0.18f, b - s * 0.16f);
                break;
            case EDIT: {
                Path p = new Path();
                p.moveTo(l + s * 0.1f, b - s * 0.1f);
                p.lineTo(l + s * 0.2f, b - s * 0.44f);
                p.lineTo(r - s * 0.28f, t + s * 0.04f);
                p.lineTo(r - s * 0.04f, t + s * 0.28f);
                p.lineTo(l + s * 0.34f, b - s * 0.2f);
                p.close();
                canvas.drawPath(p, paint);
                break;
            }
            case TRASH:
                line(canvas, l, t + s * 0.16f, r, t + s * 0.16f);
                rect.set(l + s * 0.14f, t + s * 0.16f, r - s * 0.14f, b);
                canvas.drawRoundRect(rect, s * 0.06f, s * 0.06f, paint);
                line(canvas, l + s * 0.32f, t + s * 0.16f, l + s * 0.32f, t);
                line(canvas, r - s * 0.32f, t + s * 0.16f, r - s * 0.32f, t);
                break;
            case SAVE:
                rect.set(l, t, r, b);
                canvas.drawRoundRect(rect, s * 0.08f, s * 0.08f, paint);
                rect.set(l + s * 0.2f, t, r - s * 0.2f, t + s * 0.3f);
                canvas.drawRect(rect, paint);
                break;
            case PERSON_ADD:
                canvas.drawCircle(l + s * 0.3f, t + s * 0.2f, s * 0.15f, fill);
                rect.set(l - s * 0.02f, t + s * 0.42f, l + s * 0.62f, b);
                canvas.drawRoundRect(rect, s * 0.18f, s * 0.18f, fill);
                line(canvas, r - s * 0.1f, t + s * 0.4f, r - s * 0.1f, t + s * 0.74f);
                line(canvas, r - s * 0.28f, t + s * 0.57f, r + s * 0.08f, t + s * 0.57f);
                break;
            case SHOP:
            case STORE: {
                rect.set(l, t + s * 0.12f, r, t + s * 0.4f);
                canvas.drawRect(rect, fill);
                rect.set(l + s * 0.06f, t + s * 0.4f, r - s * 0.06f, b);
                canvas.drawRect(rect, paint);
                rect.set((l + r) / 2f - s * 0.14f, b - s * 0.3f, (l + r) / 2f + s * 0.14f, b);
                canvas.drawRect(rect, fill);
                break;
            }
            case GEAR: {
                float cx = (l + r) / 2f;
                float cy = (t + b) / 2f;
                float outer = s * 0.31f;
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * 2 * i / 8.0;
                    float x1 = (float) (cx + Math.cos(a) * outer * 0.70f);
                    float y1 = (float) (cy + Math.sin(a) * outer * 0.70f);
                    float x2 = (float) (cx + Math.cos(a) * outer * 1.05f);
                    float y2 = (float) (cy + Math.sin(a) * outer * 1.05f);
                    line(canvas, x1, y1, x2, y2);
                }
                canvas.drawCircle(cx, cy, outer * 0.70f, paint);
                canvas.drawCircle(cx, cy, outer * 0.26f, paint);
                break;
            }
            case PHONE:
                rect.set(l + s * 0.2f, t, r - s * 0.2f, b);
                canvas.drawRoundRect(rect, s * 0.12f, s * 0.12f, paint);
                canvas.drawCircle((l + r) / 2f, b - s * 0.1f, s * 0.04f, fill);
                break;
            default:
                canvas.drawCircle((l + r) / 2f, (t + b) / 2f, s * 0.3f, paint);
                break;
        }
    }

    private void line(Canvas c, float x1, float y1, float x2, float y2) {
        c.drawLine(x1, y1, x2, y2, paint);
    }

    private void fillBar(Canvas c, float x, float bottom, float w, float h) {
        rect.set(x, bottom - h, x + w, bottom);
        c.drawRoundRect(rect, w * 0.35f, w * 0.35f, fill);
    }
}

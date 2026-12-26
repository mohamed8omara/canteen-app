package com.a2.alkanten.ui;

import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.ArabicDate;
import com.a2.alkanten.core.Ledger;
import com.a2.alkanten.core.Money;

/** الرئيسية: التاريخ، أربع كروت ملوّنة، وقائمة الشاشات. */
public final class HomeScreen extends Screen {

    public HomeScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "الكانتين";
    }

    @Override
    public boolean showBack() {
        return false;
    }

    @Override
    public IconView.Kind rightIcon() {
        return IconView.Kind.SHOP;
    }

    @Override
    public IconView.Kind leftIcon() {
        return IconView.Kind.GEAR;
    }

    @Override
    public void onLeftIcon() {
        act.push(new SettingsScreen(act));
    }

    @Override
    public View buildBody() {
        final long now = System.currentTimeMillis();
        LinearLayout body = Ui.col(act);

        LinearLayout date = Ui.row(act);
        date.setBackground(Ui.round(act, R.color.surface, 14));
        date.setPadding(Ui.dp(act, 14), Ui.dp(act, 10), Ui.dp(act, 14), Ui.dp(act, 10));
        date.setElevation(Ui.dp(act, 1));
        date.addView(IconView.of(act, IconView.Kind.CALENDAR, Ui.color(act, R.color.primary), 20));
        TextView day = Ui.t(act, ArabicDate.full(now, null), 14, R.color.ink, true);
        day.setGravity(Gravity.CENTER);
        Ui.weighted(date, day, 1f);
        Ui.margin(date, 0, 0, 0, 12);
        body.addView(date);

        long cash = store.cashBalance();
        long wallet = store.walletBalance();
        long dayStart = ArabicDate.startOfDay(now, null);
        long dayEnd = ArabicDate.endOfDay(now, null);
        Ledger.Summary today = store.summary(dayStart, dayEnd);

        LinearLayout row1 = Ui.row(act);
        row1.addView(card("المحفظة", wallet, R.color.green, IconView.Kind.WALLET), weight());
        row1.addView(Ui.gap(act, 10));
        row1.addView(card("الكاش في الدرج", cash, R.color.blue, IconView.Kind.CASH), weight());
        Ui.margin(row1, 0, 0, 0, 10);
        body.addView(row1);

        LinearLayout row2 = Ui.row(act);
        row2.addView(card("أرباح اليوم", today.profit, R.color.purple, IconView.Kind.CHART), weight());
        row2.addView(Ui.gap(act, 10));
        row2.addView(card("مبيعات اليوم", today.sales, R.color.orange, IconView.Kind.CART), weight());
        Ui.margin(row2, 0, 0, 0, 14);
        body.addView(row2);

        TextView strip = Ui.strip(act, "القائمة الرئيسية");
        Ui.margin(strip, 0, 0, 0, 10);
        body.addView(strip);

        body.addView(tiles("بيع", "العملاء", "الأصناف",
                new Tile(IconView.Kind.CART, new Runnable() {
                    public void run() {
                        act.push(new SaleScreen(act));
                    }
                }),
                new Tile(IconView.Kind.PEOPLE, new Runnable() {
                    public void run() {
                        act.push(new CustomersScreen(act));
                    }
                }),
                new Tile(IconView.Kind.BOX, new Runnable() {
                    public void run() {
                        act.push(new ItemsScreen(act));
                    }
                })));

        body.addView(tiles("الموردين", "المشتريات", "الخزنة",
                new Tile(IconView.Kind.TRUCK, new Runnable() {
                    public void run() {
                        act.push(new SuppliersScreen(act, 0));
                    }
                }),
                new Tile(IconView.Kind.CLIPBOARD, new Runnable() {
                    public void run() {
                        act.push(new SuppliersScreen(act, 1));
                    }
                }),
                new Tile(IconView.Kind.SAFE, new Runnable() {
                    public void run() {
                        act.push(new DrawerScreen(act));
                    }
                })));

        body.addView(tiles("المصروفات", "البونات", "التقارير",
                new Tile(IconView.Kind.COINS, new Runnable() {
                    public void run() {
                        act.push(new ExpensesScreen(act));
                    }
                }),
                new Tile(IconView.Kind.RECEIPT, new Runnable() {
                    public void run() {
                        act.push(new VouchersScreen(act));
                    }
                }),
                new Tile(IconView.Kind.CHART, new Runnable() {
                    public void run() {
                        act.push(new ReportsScreen(act));
                    }
                })));

        return body;
    }

    private LinearLayout.LayoutParams weight() {
        return new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
    }

    private View card(String label, long amount, int colorRes, IconView.Kind icon) {
        LinearLayout c = Ui.col(act);
        c.setBackground(Ui.round(act, colorRes, 18));
        c.setPadding(Ui.dp(act, 14), Ui.dp(act, 13), Ui.dp(act, 14), Ui.dp(act, 13));
        c.setElevation(Ui.dp(act, 2));
        c.setMinimumHeight(Ui.dp(act, 116));
        c.addView(IconView.of(act, icon, 0xCCFFFFFF, 26));
        TextView l = Ui.white(act, label, 12.5f, true);
        l.setPadding(0, Ui.dp(act, 8), 0, 0);
        c.addView(l);
        TextView v = Ui.white(act, Money.format(amount), 25, true);
        v.setTypeface(Typeface.create(Ui.FONT_MEDIUM, Typeface.BOLD));
        c.addView(v);
        c.addView(Ui.white(act, "جنيه", 11, false));
        return c;
    }

    private static final class Tile {
        final IconView.Kind icon;
        final Runnable action;

        Tile(IconView.Kind icon, Runnable action) {
            this.icon = icon;
            this.action = action;
        }
    }

    private View tiles(String a, String b, String c, Tile ta, Tile tb, Tile tc) {
        LinearLayout row = Ui.row(act);
        row.addView(tile(a, ta), weight());
        row.addView(Ui.gap(act, 10));
        row.addView(tile(b, tb), weight());
        row.addView(Ui.gap(act, 10));
        row.addView(tile(c, tc), weight());
        Ui.margin(row, 0, 0, 0, 10);
        return row;
    }

    private View tile(String label, final Tile tile) {
        LinearLayout t = Ui.col(act);
        t.setBackground(Ui.round(act, R.color.surface, 16));
        t.setGravity(Gravity.CENTER);
        t.setPadding(Ui.dp(act, 6), Ui.dp(act, 14), Ui.dp(act, 6), Ui.dp(act, 12));
        t.setMinimumHeight(Ui.dp(act, 88));
        t.setElevation(Ui.dp(act, 1));
        t.addView(IconView.of(act, tile.icon, Ui.color(act, R.color.primary), 30));
        TextView l = Ui.t(act, label, 12.5f, R.color.ink, true);
        l.setGravity(Gravity.CENTER);
        l.setPadding(0, Ui.dp(act, 8), 0, 0);
        t.addView(l);
        t.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tile.action.run();
            }
        });
        return t;
    }
}

package com.a2.canteen.ui;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.canteen.MainActivity;
import com.a2.canteen.R;
import com.a2.canteen.core.ArabicDate;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.core.Cycle;
import com.a2.canteen.core.Customer;
import com.a2.canteen.core.Item;
import com.a2.canteen.core.Ledger;
import com.a2.canteen.core.Money;
import com.a2.canteen.data.Store;

import java.util.List;

/** الشاشة الرئيسية: الدرج، اللي على الزباين، مبيعات وأرباح الدورة، وآخر الحركات. */
public final class HomeScreen extends Screen {

    public HomeScreen(MainActivity act) {
        super(act);
    }

    @Override
    public String title() {
        return "الكانتين";
    }

    @Override
    public String subtitle() {
        return ArabicDate.full(System.currentTimeMillis(), null);
    }

    @Override
    public String actionLabel() {
        return "الإعدادات";
    }

    @Override
    public void onAction() {
        act.push(new SettingsScreen(act));
    }

    @Override
    public int navIndex() {
        return 0;
    }

    @Override
    public View buildBody() {
        final long now = System.currentTimeMillis();
        final int startDay = store.cycleStartDay();
        long cycleStart = Cycle.startOfCycle(now, startDay, null);
        long cycleEnd = Cycle.endOfCycle(now, startDay, null);
        long dayStart = ArabicDate.startOfDay(now, null);
        long dayEnd = ArabicDate.endOfDay(now, null);

        LinearLayout body = Ui.col(act);

        long drawerIn = store.drawerIn(dayStart, dayEnd);
        long drawerOut = store.drawerOut(dayStart, dayEnd);
        long drawer = drawerIn - drawerOut;

        // الدرج النهارده
        LinearLayout drawerCard = Ui.card(act);
        LinearLayout dTop = Ui.row(act);
        dTop.addView(Ui.t(act, "الدرج النهارده", 11.5f, R.color.muted, true));
        dTop.addView(Ui.spacer(act));
        dTop.addView(Ui.pill(act, "نقدي", false));
        drawerCard.addView(dTop);
        drawerCard.addView(bigAmount(drawer, R.color.ink));
        drawerCard.addView(Ui.t(act, "داخل " + Money.format(drawerIn) + " − خارج "
                + Money.format(drawerOut) + " = " + Money.format(drawer), 10.5f, R.color.faint, false));
        body.addView(drawerCard);

        // اللي على الزباين
        List<Customer> customers = store.customers();
        long owed = 0;
        int owing = 0;
        int credited = 0;
        for (Customer cu : customers) {
            long b = store.customerBalance(cu.id);
            owed += b;
            if (b > 0) owing++;
            else if (b < 0) credited++;
        }

        LinearLayout owedCard = Ui.card(act);
        LinearLayout oTop = Ui.row(act);
        oTop.addView(Ui.t(act, "اللي على الزباين", 11.5f, R.color.muted, true));
        oTop.addView(Ui.spacer(act));
        oTop.addView(Ui.pill(act, "دورة " + ArabicDate.shortDate(cycleStart, null), true));
        owedCard.addView(oTop);
        owedCard.addView(bigAmount(owed, owed > 0 ? R.color.red : R.color.ink));
        owedCard.addView(Ui.t(act, ArabicText.digits(owing) + " عليهم فلوس · "
                + ArabicText.digits(credited) + " ليه رصيد", 10.5f, R.color.faint, false));
        body.addView(owedCard);

        // مبيعات وأرباح الدورة
        Ledger.Summary sum = store.summary(cycleStart, cycleEnd);
        LinearLayout grid = Ui.row(act);
        grid.setPadding(0, 0, 0, Ui.dp(act, 9));
        grid.addView(smallCard("مبيعات الدورة", Money.format(sum.sales), R.color.ink));
        grid.addView(Ui.gap(act, 10));
        grid.addView(smallCard("أرباح الدورة", Money.format(sum.profit), R.color.green));
        body.addView(grid);

        // أزرار سريعة
        LinearLayout actions = Ui.row(act);
        actions.setPadding(0, 0, 0, Ui.dp(act, 4));
        TextView sale = Ui.button(act, "بيعة", true);
        TextView pay = Ui.button(act, "دفع", true);
        TextView expense = Ui.button(act, "مصروف", false);
        TextView voucher = Ui.button(act, "بون", false);
        sale.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.open(new SaleScreen(act));
            }
        });
        pay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialogs.pickCustomer(act, "مين اللي بيدفع؟", new Dialogs.CustomerPick() {
                    @Override
                    public void onPick(Customer customer) {
                        Dialogs.payment(act, customer);
                    }
                });
            }
        });
        expense.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialogs.expense(act);
            }
        });
        voucher.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialogs.voucher(act);
            }
        });
        Ui.weighted(actions, sale, 1f);
        actions.addView(Ui.gap(act, 8));
        Ui.weighted(actions, pay, 1f);
        actions.addView(Ui.gap(act, 8));
        Ui.weighted(actions, expense, 1f);
        actions.addView(Ui.gap(act, 8));
        Ui.weighted(actions, voucher, 1f);
        body.addView(actions);

        // آخر الحركات
        body.addView(Ui.section(act, "آخر الحركات"));
        List<Store.Activity> activity = store.activity(8);
        if (activity.isEmpty()) {
            body.addView(Ui.empty(act, "لسه مفيش حركات. أول بيعة هتظهر هنا."));
        } else {
            for (Store.Activity a : activity) {
                body.addView(activityRow(a, now));
            }
        }

        // قربت تخلص
        List<Item> low = store.lowStock(5);
        if (!low.isEmpty()) {
            body.addView(Ui.section(act, "قربت تخلص"));
            for (Item it : low) {
                LinearLayout row = Ui.card(act);
                LinearLayout top = Ui.row(act);
                top.addView(Ui.t(act, it.name, 13, R.color.ink, true));
                top.addView(Ui.spacer(act));
                top.addView(Ui.t(act, Money.format(it.price), 14.5f, R.color.ink, true));
                row.addView(top);
                row.addView(Ui.t(act, "متبقي " + ArabicText.digits(it.stock) + " · سعر البيع "
                        + Money.withCurrency(it.price), 10, R.color.faint, false));
                body.addView(row);
            }
        }

        return body;
    }

    private View bigAmount(long piastres, int colorRes) {
        LinearLayout row = Ui.row(act);
        row.setPadding(0, Ui.dp(act, 2), 0, 0);
        TextView n = Ui.t(act, Money.format(piastres), 27, colorRes, true);
        row.addView(n);
        TextView cur = Ui.t(act, "ج.م", 13, R.color.muted, true);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.rightMargin = Ui.dp(act, 5);
        p.topMargin = Ui.dp(act, 8);
        cur.setLayoutParams(p);
        row.addView(cur);
        return row;
    }

    private View smallCard(String label, String value, int colorRes) {
        LinearLayout card = Ui.card(act);
        card.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
        card.addView(Ui.t(act, label, 11, R.color.muted, true));
        card.addView(Ui.t(act, value, 19, colorRes, true));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        card.setLayoutParams(p);
        return card;
    }

    private View activityRow(Store.Activity a, long now) {
        LinearLayout row = Ui.card(act);
        row.setPadding(Ui.dp(act, 12), Ui.dp(act, 9), Ui.dp(act, 12), Ui.dp(act, 9));
        LinearLayout line = Ui.row(act);

        String title;
        String kind;
        boolean incoming;
        switch (a.kind) {
            case Store.Activity.PAYMENT:
                title = (a.name.isEmpty() ? "دفعة" : a.name) + " — دفع";
                kind = "دفعة";
                incoming = true;
                break;
            case Store.Activity.EXPENSE:
                title = "مصروف" + (a.note.isEmpty() ? "" : " — " + a.note);
                kind = "مصروف";
                incoming = false;
                break;
            case Store.Activity.VOUCHER:
                title = "بون" + (a.note.isEmpty() ? "" : " — " + a.note);
                kind = a.name.isEmpty() ? "بون" : a.name;
                incoming = false;
                break;
            case Store.Activity.CREDIT_SALE:
                title = a.name + " — " + ArabicText.plural(1, "صنف", "صنفين", "أصناف", "صنف");
                kind = "تقريشة";
                incoming = false;
                break;
            default:
                title = "بيع نقدي";
                kind = "نقدي";
                incoming = true;
                break;
        }

        LinearLayout right = Ui.col(act);
        right.addView(Ui.t(act, title, 13, R.color.ink, true));
        right.addView(Ui.t(act, whenLabel(a.at, now) + " · " + kind, 10, R.color.faint, false));
        Ui.weighted(line, right, 1f);

        String amount = (incoming ? "+" : "-") + Money.format(a.amount);
        line.addView(Ui.t(act, amount, 14.5f, incoming ? R.color.green : R.color.red, true));
        row.addView(line);
        return row;
    }

    private String whenLabel(long at, long now) {
        if (ArabicDate.sameDay(at, now, null)) return "اليوم " + ArabicDate.time(at, null);
        if (ArabicDate.sameDay(at, ArabicDate.addDays(now, -1, null), null)) {
            return "أمس " + ArabicDate.time(at, null);
        }
        return ArabicDate.shortDate(at, null) + " " + ArabicDate.time(at, null);
    }
}

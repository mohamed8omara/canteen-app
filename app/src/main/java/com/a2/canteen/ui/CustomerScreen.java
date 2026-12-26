package com.a2.canteen.ui;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.canteen.MainActivity;
import com.a2.canteen.R;
import com.a2.canteen.core.ArabicDate;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.core.Customer;
import com.a2.canteen.core.Cycle;
import com.a2.canteen.core.Money;
import com.a2.canteen.core.Payment;
import com.a2.canteen.core.Sale;
import com.a2.canteen.core.SaleLine;

import java.util.List;

/** كارت الزبون: عليه كام، خد ودفع الدورة، وكل حركاته. */
public final class CustomerScreen extends Screen {

    private final long customerId;

    public CustomerScreen(MainActivity act, long customerId) {
        super(act);
        this.customerId = customerId;
    }

    private Customer customer() {
        return store.customer(customerId);
    }

    @Override
    public String title() {
        Customer c = customer();
        return c == null ? "زبون" : c.name;
    }

    @Override
    public String subtitle() {
        Customer c = customer();
        if (c == null) return "";
        String phone = ArabicText.toLatinDigits(c.phone);
        if (c.wallet) return (phone.isEmpty() ? "" : phone + " · ") + "محفظة";
        return phone;
    }

    @Override
    public String actionLabel() {
        return "تعديل";
    }

    @Override
    public void onAction() {
        Dialogs.customerForm(act, customer());
    }

    @Override
    public int navIndex() {
        return 2;
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);
        final Customer c = customer();
        if (c == null) {
            body.addView(Ui.empty(act, "الزبون مش موجود."));
            return body;
        }
        long now = System.currentTimeMillis();
        int startDay = store.cycleStartDay();
        long cycleStart = Cycle.startOfCycle(now, startDay, null);
        long cycleEnd = Cycle.endOfCycle(now, startDay, null);

        long balance = store.customerBalance(customerId);
        long tookCycle = store.customerOwedBetween(customerId, cycleStart, cycleEnd);
        long paidCycle = store.customerPaidBetween(customerId, cycleStart, cycleEnd);

        // عليه دلوقتي
        LinearLayout main = Ui.card(act);
        main.addView(Ui.t(act, "عليه دلوقتي", 11.5f, R.color.muted, true));
        LinearLayout amountRow = Ui.row(act);
        amountRow.addView(Ui.t(act, Money.format(Math.abs(balance)), 27,
                balance > 0 ? R.color.ink : R.color.green, true));
        TextView cur = Ui.t(act, "ج.م", 13, R.color.muted, true);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cp.rightMargin = Ui.dp(act, 5);
        cp.topMargin = Ui.dp(act, 8);
        cur.setLayoutParams(cp);
        amountRow.addView(cur);
        main.addView(amountRow);
        String balanceNote = balance > 0 ? "عليه" : (balance < 0 ? "ليه رصيد عندك" : "حسابه مساوي");
        main.addView(Ui.t(act, balanceNote + " · دورة " + ArabicDate.shortDate(cycleStart, null)
                + " → " + ArabicDate.shortDate(cycleEnd, null), 10.5f, R.color.faint, false));
        body.addView(main);

        // خد ودفع
        LinearLayout grid = Ui.row(act);
        grid.setPadding(0, 0, 0, Ui.dp(act, 9));
        grid.addView(smallCard("خد الدورة", Money.format(tookCycle), R.color.ink));
        grid.addView(Ui.gap(act, 10));
        grid.addView(smallCard("دفع الدورة", Money.format(paidCycle), R.color.green));
        body.addView(grid);

        // أزرار
        LinearLayout actions = Ui.row(act);
        actions.setPadding(0, 0, 0, Ui.dp(act, 4));
        TextView pay = Ui.button(act, "دفع", true);
        TextView sell = Ui.button(act, "بيعة", false);
        TextView sheet = Ui.button(act, "كشف", false);
        pay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialogs.payment(act, c);
            }
        });
        sell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.saleCustomerId = c.id;
                act.saleCustomerName = c.name;
                act.open(new SaleScreen(act));
            }
        });
        sheet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showStatement(c);
            }
        });
        Ui.weighted(actions, pay, 1f);
        actions.addView(Ui.gap(act, 8));
        Ui.weighted(actions, sell, 1f);
        actions.addView(Ui.gap(act, 8));
        Ui.weighted(actions, sheet, 1f);
        body.addView(actions);

        // الحركات
        body.addView(Ui.section(act, "الحركات"));
        List<Sale> sales = store.salesOf(customerId);
        List<Payment> payments = store.paymentsOf(customerId);
        if (sales.isEmpty() && payments.isEmpty()) {
            body.addView(Ui.empty(act, "لسه مفيش حركات على الزبون ده."));
        } else {
            int s = 0;
            int p = 0;
            while (s < sales.size() || p < payments.size()) {
                boolean takeSale;
                if (s >= sales.size()) {
                    takeSale = false;
                } else if (p >= payments.size()) {
                    takeSale = true;
                } else {
                    takeSale = sales.get(s).at >= payments.get(p).at;
                }
                if (takeSale) {
                    body.addView(saleRow(sales.get(s)));
                    s++;
                } else {
                    body.addView(paymentRow(payments.get(p)));
                    p++;
                }
            }
        }

        long took = store.customerOwed(customerId);
        long paid = store.customerPaid(customerId);
        body.addView(Ui.t(act, Money.format(took) + " خد − " + Money.format(paid) + " دفع = "
                + Money.format(took - paid) + (took - paid >= 0 ? " عليه" : " ليه"),
                10.5f, R.color.faint, false));
        return body;
    }

    private View smallCard(String label, String value, int colorRes) {
        LinearLayout card = Ui.card(act);
        card.setPadding(Ui.dp(act, 12), Ui.dp(act, 10), Ui.dp(act, 12), Ui.dp(act, 10));
        card.addView(Ui.t(act, label, 11, R.color.muted, true));
        card.addView(Ui.t(act, value, 19, colorRes, true));
        card.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return card;
    }

    private View saleRow(Sale sale) {
        LinearLayout card = Ui.card(act);
        card.setPadding(Ui.dp(act, 12), Ui.dp(act, 9), Ui.dp(act, 12), Ui.dp(act, 9));
        LinearLayout row = Ui.row(act);

        StringBuilder names = new StringBuilder();
        StringBuilder prices = new StringBuilder();
        for (SaleLine l : sale.lines) {
            if (names.length() > 0) names.append(" · ");
            names.append(l.itemName).append(" (").append(ArabicText.digits(l.qty)).append(")");
            if (prices.length() > 0) prices.append(" · ");
            prices.append(l.itemName).append(" ").append(Money.format(l.unitPrice));
        }

        LinearLayout col = Ui.col(act);
        col.addView(Ui.t(act, names.toString(), 12.5f, R.color.ink, true));
        col.addView(Ui.t(act, when(sale.at) + " · سعر البيع: " + prices, 9.5f, R.color.faint, false));
        Ui.weighted(row, col, 1f);
        row.addView(Ui.t(act, "-" + Money.format(sale.total), 14, R.color.red, true));
        card.addView(row);
        return card;
    }

    private View paymentRow(Payment payment) {
        LinearLayout card = Ui.card(act);
        card.setPadding(Ui.dp(act, 12), Ui.dp(act, 9), Ui.dp(act, 12), Ui.dp(act, 9));
        LinearLayout row = Ui.row(act);
        LinearLayout col = Ui.col(act);
        col.addView(Ui.t(act, "دفع", 12.5f, R.color.ink, true));
        col.addView(Ui.t(act, when(payment.at)
                + (payment.note.isEmpty() ? "" : " · " + payment.note), 9.5f, R.color.faint, false));
        Ui.weighted(row, col, 1f);
        row.addView(Ui.t(act, "+" + Money.format(payment.amount), 14, R.color.green, true));
        card.addView(row);
        return card;
    }

    private String when(long at) {
        long now = System.currentTimeMillis();
        if (ArabicDate.sameDay(at, now, null)) return "اليوم " + ArabicDate.time(at, null);
        if (ArabicDate.sameDay(at, ArabicDate.addDays(now, -1, null), null)) {
            return "أمس " + ArabicDate.time(at, null);
        }
        return ArabicDate.shortDate(at, null) + " " + ArabicDate.time(at, null);
    }

    private void showStatement(Customer c) {
        long took = store.customerOwed(customerId);
        long paid = store.customerPaid(customerId);
        long balance = took - paid;
        StringBuilder sb = new StringBuilder();
        sb.append(c.name).append("\n");
        if (!c.phone.isEmpty()) sb.append("موبايل: ").append(ArabicText.toLatinDigits(c.phone)).append("\n");
        sb.append("خد: ").append(Money.withCurrency(took)).append("\n");
        sb.append("دفع: ").append(Money.withCurrency(paid)).append("\n");
        sb.append(balance >= 0 ? "عليه: " : "ليه: ").append(Money.withCurrency(Math.abs(balance)));
        Dialogs.info(act, "كشف حساب", sb.toString());
    }
}

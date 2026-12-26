package com.a2.alkanten.ui;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.ArabicDate;
import com.a2.alkanten.core.ArabicText;
import com.a2.alkanten.core.Customer;
import com.a2.alkanten.core.Cycle;
import com.a2.alkanten.core.Money;
import com.a2.alkanten.core.Payment;
import com.a2.alkanten.data.PdfExport;
import com.a2.alkanten.core.Sale;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** كشف حساب عميل: المستحق، حركاته، والتحصيل. */
public final class CustomerScreen extends Screen {

    private final long customerId;

    public CustomerScreen(MainActivity act, long customerId) {
        super(act);
        this.customerId = customerId;
    }

    @Override
    public String title() {
        return "كشف حساب";
    }

    @Override
    public IconView.Kind rightIcon() {
        return IconView.Kind.PEOPLE;
    }

    @Override
    public void onRightIcon() {
        CustomerForm.show(act, store.customer(customerId));
    }

    @Override
    public View buildBody() {
        final Customer cu = store.customer(customerId);
        LinearLayout body = Ui.col(act);
        if (cu == null) {
            body.addView(Ui.empty(act, "العميل مش موجود."));
            return body;
        }

        long balance = store.customerBalance(customerId);

        LinearLayout head = Ui.card(act);
        head.addView(Ui.t(act, cu.name, 18, R.color.ink, true));
        TextView phone = Ui.t(act, cu.phone.isEmpty() ? "بدون رقم" : ArabicText.toLatinDigits(cu.phone),
                12, R.color.muted, false);
        phone.setPadding(0, Ui.dp(act, 2), 0, 0);
        head.addView(phone);
        TextView amount = Ui.t(act, Money.withCurrency(Math.abs(balance)), 27,
                balance > 0 ? R.color.red : R.color.green, true);
        amount.setPadding(0, Ui.dp(act, 8), 0, 0);
        head.addView(amount);
        head.addView(Ui.t(act, balance > 0 ? "عليه" : (balance < 0 ? "ليه رصيد" : "حسابه مساوي"),
                12, R.color.muted, true));
        body.addView(head);

        LinearLayout actions = Ui.row(act);
        LinearLayout pay = Ui.iconButton(act, IconView.Kind.CASH, "تحصيل", R.color.green);
        pay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                collect(cu);
            }
        });
        LinearLayout credit = Ui.iconButton(act, IconView.Kind.CART, "بيعة آجلة", R.color.primary);
        credit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.saleCustomerId = cu.id;
                act.saleCustomerName = cu.name;
                act.push(new SaleScreen(act));
            }
        });
        Ui.weighted(actions, pay, 1f);
        actions.addView(Ui.gap(act, 8));
        Ui.weighted(actions, credit, 1f);
        Ui.margin(actions, 0, 0, 0, 12);
        body.addView(actions);

        // الدورة
        long now = System.currentTimeMillis();
        int startDay = store.cycleStartDay();
        long start = Cycle.startOfCycle(now, startDay, null);
        long end = Cycle.endOfCycle(now, startDay, null);
        long owed = store.customerOwedBetween(customerId, start, end);
        long paid = store.customerPaidBetween(customerId, start, end);
        long bought = store.customerSalesBetween(customerId, start, end);
        LinearLayout cycle = Ui.card(act);
        cycle.addView(Ui.t(act, "دورة التقريشة", 12, R.color.muted, true));
        cycle.addView(Ui.t(act, "من " + ArabicDate.shortDate(start, null) + " لـ "
                + ArabicDate.shortDate(end, null), 13, R.color.ink, true));
        cycle.addView(Ui.t(act, "مشتريات الدورة " + Money.withCurrency(bought)
                + " · منها آجل " + Money.withCurrency(owed)
                + " · دفع " + Money.withCurrency(paid), 11.5f, R.color.faint, false));
        body.addView(cycle);

        // الحركات
        body.addView(Ui.section(act, "الحركات"));
        List<Row> rows = new ArrayList<>();
        for (Sale s : store.salesOf(customerId)) {
            boolean onCredit = s.isCredit();
            String label = "بيعة " + ArabicText.digits(s.units()) + " قطعة"
                    + (onCredit ? "" : (Sale.WALLET.equals(s.method) ? " (محفظة)" : " (كاش)"));
            rows.add(new Row(s.at, label, s.total, onCredit));
        }
        for (Payment p : store.paymentsOf(customerId)) {
            rows.add(new Row(p.at, "دفعة " + (p.note.isEmpty() ? "" : p.note), p.amount, false));
        }
        Collections.sort(rows, new Comparator<Row>() {
            public int compare(Row a, Row b) {
                return Long.compare(b.at, a.at);
            }
        });
        if (rows.isEmpty()) {
            body.addView(Ui.empty(act, "مفيش حركات على العميل ده."));
        } else {
            for (Row r : rows) {
                LinearLayout card = Ui.card(act);
                card.setPadding(Ui.dp(act, 12), Ui.dp(act, 9), Ui.dp(act, 12), Ui.dp(act, 9));
                LinearLayout line = Ui.row(act);
                LinearLayout right = Ui.col(act);
                right.addView(Ui.t(act, r.title, 13, R.color.ink, true));
                right.addView(Ui.t(act, ArabicDate.shortDate(r.at, null) + " · " + ArabicDate.time(r.at, null),
                        10.5f, R.color.faint, false));
                Ui.weighted(line, right, 1f);
                String sign = r.sale ? "+" : "-";
                int tone = r.sale ? R.color.red : R.color.green;
                line.addView(Ui.t(act, sign + Money.format(r.amount), 14, tone, true));
                card.addView(line);
                body.addView(card);
            }
        }
        return body;
    }

    @Override
    public View bottomBar() {
        LinearLayout bar = Ui.row(act);
        LinearLayout pdf = Ui.iconButton(act, IconView.Kind.SHARE, "كشف حساب PDF", R.color.primary);
        pdf.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialogs.period(act, store.cycleStartDay(), new Dialogs.OnPeriod() {
                    @Override
                    public void onPeriod(long from, long to, String label) {
                        java.io.File file = PdfExport.customerStatement(act, store, customerId,
                                from, to, label);
                        if (file == null) {
                            act.toast("مش قادر أطلّع الملف");
                            return;
                        }
                        PdfExport.share(act, file);
                    }
                });
            }
        });
        Ui.weighted(bar, pdf, 1f);
        return bar;
    }

    private void collect(final Customer cu) {
        final long balance = store.customerBalance(cu.id);
        final android.widget.EditText amount = Dialogs.number(act, "مثال: 100",
                balance > 0 ? Money.format(balance) : "");
        Dialogs.formValid(act, "تحصيل من " + cu.name,
                new View[]{Dialogs.labelled(act, "المبلغ المدفوع", amount)}, "تحصيل", new Dialogs.Submit() {
            @Override
            public boolean onSubmit() {
                final Long value = Money.parse(amount.getText().toString());
                if (value == null || value <= 0) {
                    act.toast("اكتب مبلغ صحيح");
                    return false;
                }
                Dialogs.method(act, "الدفعة جت إزاي؟", new Dialogs.OnMethod() {
                    @Override
                    public void onMethod(String method) {
                        store.recordPayment(cu.id, value, method, "");
                        act.toast("اتسجلت دفعة " + Money.withCurrency(value));
                        act.render();
                    }
                });
                return true;
            }
        });
    }

    private static final class Row {
        final long at;
        final String title;
        final long amount;
        final boolean sale;

        Row(long at, String title, long amount, boolean sale) {
            this.at = at;
            this.title = title;
            this.amount = amount;
            this.sale = sale;
        }
    }
}

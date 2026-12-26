package com.a2.canteen.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * سؤال ٢ عند محمد: «تتخصم اوتوماتك لو بيدفع من اللى عليه، ولو بيدفع جديد يبقى
 * عملية شراء عادي». يعني مفيش تخصيص يدوي للدفعة: الرصيد بيتحسب فرق
 * (اللي خده − اللي دفعه)، والزيادة تبقى رصيد له يتاكل لوحده من أول بيعة جاية.
 */
class PaymentOffsetTest {

    private Sale credit(long id, long customerId, long total) {
        Sale s = new Sale(id, customerId, "زبون", id, total);
        s.lines.add(new SaleLine(1, "شيبسي", 1, total, total - 300));
        return s;
    }

    private Payment payment(long id, long customerId, long amount) {
        return new Payment(id, customerId, id, amount, "");
    }

    @Test
    void paymentAboveWhatHeOwesLeavesCreditForHim() {
        List<Sale> sales = new ArrayList<>();
        sales.add(credit(1, 7, 10000));
        List<Payment> payments = new ArrayList<>();
        payments.add(payment(1, 7, 15000));
        assertEquals(-5000, Ledger.balance(sales, payments));
    }

    @Test
    void theCreditIsEatenByTheNextSaleWithNoManualStep() {
        List<Sale> sales = new ArrayList<>();
        sales.add(credit(1, 7, 10000));
        sales.add(credit(2, 7, 3000));
        List<Payment> payments = new ArrayList<>();
        payments.add(payment(1, 7, 15000));
        // ١٣٠ خد − ١٥٠ دفع = ٢٠ رصيد له، من غير أي خطوة تخصيص.
        assertEquals(-2000, Ledger.balance(sales, payments));
    }

    @Test
    void payingExactlyWhatHeOwesClearsTheTab() {
        List<Sale> sales = new ArrayList<>();
        sales.add(credit(1, 7, 10000));
        List<Payment> payments = new ArrayList<>();
        payments.add(payment(1, 7, 10000));
        assertEquals(0, Ledger.balance(sales, payments));
    }

    @Test
    void cashSalesNeverLandOnACustomer() {
        List<Sale> cash = new ArrayList<>();
        cash.add(credit(1, 0, 5000));
        assertEquals(0, Ledger.balance(cash, new ArrayList<Payment>()));
        Ledger.Summary s = Ledger.summarize(cash, null, null, null);
        assertEquals(5000, s.cashSales);
        assertEquals(0, s.creditSales);
    }
}

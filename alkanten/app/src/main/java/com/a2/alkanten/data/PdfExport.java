package com.a2.alkanten.data;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;

import com.a2.alkanten.BuildInfo;
import com.a2.alkanten.core.ArabicDate;
import com.a2.alkanten.core.ArabicText;
import com.a2.alkanten.core.Customer;
import com.a2.alkanten.core.Ledger;
import com.a2.alkanten.core.Money;
import com.a2.alkanten.core.Payment;
import com.a2.alkanten.core.Purchase;
import com.a2.alkanten.core.Sale;
import com.a2.alkanten.core.Supplier;
import com.a2.alkanten.core.SupplierPayment;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * تصدير PDF حقيقي (نص مش صورة) بخطوط النظام، عربي من اليمين للشمال.
 * كل الأرقام بتيجي من نفس Store اللي الشاشات بتقرأ منه، فمفيش فرق بين الورقة والشاشة.
 */
public final class PdfExport {

    private static final int PW = 595;
    private static final int PH = 842;
    private static final float M = 36f;

    private static final int INK = 0xFF12233B;
    private static final int MUTED = 0xFF6B7A90;
    private static final int LINE = 0xFFDCE5F0;
    private static final int PRIMARY = 0xFF0B4BB0;
    private static final int SOFT = 0xFFF2F6FC;
    private static final int GREEN = 0xFF16A34A;
    private static final int RED = 0xFFDC2626;

    private PdfExport() {}

    // ------------------------------------------------------------------ public

    /** كشف حساب عميل: كل اللي أخده واللي دفعه والرصيد. */
    public static File customerStatement(Context c, Store store, long customerId,
                                         long from, long to, String periodLabel) {
        Customer cu = store.customer(customerId);
        String name = cu == null ? "عميل" : cu.name;
        String phone = cu == null ? "" : cu.phone;

        List<Row> rows = new ArrayList<>();
        long credit = 0;
        for (Sale s : store.salesBetween(from, to)) {
            if (s.customerId != customerId) continue;
            if (!s.isCredit()) continue;
            credit += s.total;
            rows.add(new Row(s.at, "بيعة آجلة - " + ArabicText.digits(s.units()) + " قطعة",
                    Money.format(s.total), ""));
        }
        long paid = 0;
        for (Payment p : store.paymentsBetween(from, to)) {
            if (p.customerId != customerId) continue;
            paid += p.amount;
            rows.add(new Row(p.at, p.note.isEmpty() ? "تحصيل" : "تحصيل - " + p.note,
                    "", Money.format(p.amount)));
        }
        Collections.sort(rows, byDate());

        long bought = store.customerSalesBetween(customerId, from, to);
        long balance = store.customerBalance(customerId);

        Doc doc = new Doc(c);
        doc.heading("كشف حساب", "عميل");
        doc.title(name);
        if (!phone.isEmpty()) doc.subtitle(ArabicText.toLatinDigits(phone));
        doc.subtitle("الفترة: " + periodLabel + "  |  " + ArabicDate.dayMonthYear(from, null)
                + " - " + ArabicDate.dayMonthYear(Math.min(to, System.currentTimeMillis()), null));

        doc.summary(new String[][]{
                {"إجمالي المشتريات في الفترة", Money.withCurrency(bought)},
                {"منها آجل", Money.withCurrency(credit)},
                {"المدفوع في الفترة", Money.withCurrency(paid)},
                {"الرصيد الحالي " + (balance >= 0 ? "- عليه" : "- ليه"), Money.withCurrency(Math.abs(balance))},
        }, balance >= 0 ? RED : GREEN);

        doc.tableHeader("البيان", "التاريخ", "عليه", "له");
        if (rows.isEmpty()) {
            doc.note("مفيش حركات على العميل في الفترة دي.");
        } else {
            for (Row r : rows) doc.tableRow(r.label, ArabicDate.shortDate(r.at, null), r.debit, r.credit);
        }
        doc.tableFooter("الإجمالي", Money.format(credit), Money.format(paid));
        doc.note("الرصيد = الآجل − المدفوع. البيع الكاش والمحفظة مش بيتحسبوا على الحساب لأنهم مدفوعين وقتها.");
        return doc.finish("kashf-" + customerId + "-" + stamp() + ".pdf");
    }

    /** كشف حساب مورد: فواتيره والمدفوع له والرصيد. */
    public static File supplierStatement(Context c, Store store, long supplierId,
                                         long from, long to, String periodLabel) {
        Supplier s = store.supplier(supplierId);
        String name = s == null ? "مورد" : s.name;

        List<Row> rows = new ArrayList<>();
        long invoices = 0;
        for (Purchase p : store.purchasesBetween(from, to)) {
            if (p.supplierId != supplierId) continue;
            invoices += p.total;
            rows.add(new Row(p.at, "فاتورة شراء"
                    + (p.invoiceNo.isEmpty() ? "" : " #" + p.invoiceNo)
                    + " - " + ArabicText.digits(p.lines.size()) + " بند",
                    Money.format(p.total), Money.format(p.paid)));
        }
        long paid = 0;
        for (SupplierPayment sp : store.supplierPaymentsOf(supplierId)) {
            if (sp.at < from || sp.at > to) continue;
            paid += sp.amount;
            rows.add(new Row(sp.at, "سداد" + (sp.note.isEmpty() ? "" : " - " + sp.note),
                    "", Money.format(sp.amount)));
        }
        Collections.sort(rows, byDate());

        long due = store.supplierDue(supplierId);

        Doc doc = new Doc(c);
        doc.heading("كشف حساب", "مورد");
        doc.title(name);
        doc.subtitle("الفترة: " + periodLabel + "  |  " + ArabicDate.dayMonthYear(from, null)
                + " - " + ArabicDate.dayMonthYear(Math.min(to, System.currentTimeMillis()), null));
        doc.summary(new String[][]{
                {"إجمالي الفواتير في الفترة", Money.withCurrency(invoices)},
                {"المدفوع في الفترة", Money.withCurrency(paid)},
                {"المستحق الحالي", Money.withCurrency(due)},
        }, due > 0 ? RED : GREEN);

        doc.tableHeader("البيان", "التاريخ", "الفاتورة", "المدفوع");
        if (rows.isEmpty()) {
            doc.note("مفيش حركات على المورد في الفترة دي.");
        } else {
            for (Row r : rows) doc.tableRow(r.label, ArabicDate.shortDate(r.at, null), r.debit, r.credit);
        }
        doc.tableFooter("الإجمالي", Money.format(invoices), Money.format(paid));
        doc.note("المستحق = إجمالي الفواتير − المدفوع فيها − السدادات المستقلة.");
        return doc.finish("mawrid-" + supplierId + "-" + stamp() + ".pdf");
    }

    /** تقرير الحسابات كله: خزنة ومحفظة، مبيعات، أرباح، مصروفات، بونات، موردين وعملاء. */
    public static File accountsReport(Context c, Store store, long from, long to, String periodLabel) {
        Ledger.Summary sum = store.summary(from, to);
        Doc doc = new Doc(c);
        doc.heading("تقرير الحسابات", "الكانتين");
        doc.title(periodLabel);
        doc.subtitle(ArabicDate.dayMonthYear(from, null) + " - "
                + ArabicDate.dayMonthYear(Math.min(to, System.currentTimeMillis()), null));

        doc.section("الأرصدة دلوقتي");
        doc.kv("الكاش في الدرج", Money.withCurrency(store.cashBalance()), PRIMARY);
        doc.kv("المحفظة الإلكترونية", Money.withCurrency(store.walletBalance()), PRIMARY);

        doc.section("المبيعات في الفترة");
        doc.kv("مبيعات كاش", Money.withCurrency(sum.cashSales), INK);
        doc.kv("مبيعات محفظة", Money.withCurrency(sum.walletSales), INK);
        doc.kv("مبيعات آجلة", Money.withCurrency(sum.creditSales), INK);
        doc.kv("إجمالي المبيعات", Money.withCurrency(sum.sales), INK, true);

        doc.section("التكلفة والأرباح");
        doc.kv("تكلفة البضاعة المباعة", Money.withCurrency(sum.cost), INK);
        doc.kv("أرباح المبيعات", Money.withCurrency(sum.profit), sum.profit >= 0 ? GREEN : RED, true);
        doc.kv("المصروفات", Money.withCurrency(sum.expenses), RED);
        doc.kv("البونات", Money.withCurrency(sum.vouchers), RED);
        doc.kv("صافي بعد المصروفات والبونات",
                Money.withCurrency(sum.profit - sum.expenses - sum.vouchers),
                sum.profit - sum.expenses - sum.vouchers >= 0 ? GREEN : RED, true);

        doc.section("الموردين والمشتريات");
        doc.kv("المشتريات في الفترة", Money.withCurrency(sum.purchases), INK);
        doc.kv("المدفوع للموردين في الفترة", Money.withCurrency(sum.purchasesPaid), INK);
        doc.kv("إجمالي المستحق للموردين دلوقتي", Money.withCurrency(store.totalSupplierDue()), RED);

        doc.section("العملاء (التقريشة)");
        doc.kv("إجمالي اللي على العملاء دلوقتي", Money.withCurrency(store.totalOwed()), RED);

        doc.section("أكثر الأصناف مبيعاً");
        List<Ledger.ItemProfit> top = store.topItems(from, to, 8);
        if (top.isEmpty()) {
            doc.note("مفيش مبيعات في الفترة دي.");
        } else {
            doc.tableHeader("الصنف", "الكمية", "المبيعات", "الربح");
            for (Ledger.ItemProfit p : top) {
                doc.tableRow(p.name, ArabicText.digits((int) p.qty),
                        Money.format(p.sales), Money.format(p.profit), INK, GREEN);
            }
        }
        doc.note("الأرقام دي نفس اللي في شاشة التقارير بالظبط، ومصدرها نفس قاعدة البيانات.");
        return doc.finish("hisabat-" + stamp() + ".pdf");
    }

    /** يفتح قائمة المشاركة (واتساب، تيليجرام، طباعة، حفظ). */
    public static void share(Activity act, File file) {
        Uri uri = ExportProvider.uriFor(file.getName());
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("application/pdf");
        send.putExtra(Intent.EXTRA_STREAM, uri);
        send.putExtra(Intent.EXTRA_SUBJECT, file.getName());
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        act.startActivity(Intent.createChooser(send, "مشاركة الملف"));
    }

    public static File dir(Context c) {
        File d = new File(c.getCacheDir(), "exports");
        if (!d.exists()) {
            //noinspection ResultOfMethodCallIgnored
            d.mkdirs();
        }
        return d;
    }

    private static String stamp() {
        return new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date());
    }

    private static Comparator<Row> byDate() {
        return new Comparator<Row>() {
            @Override
            public int compare(Row a, Row b) {
                return Long.compare(a.at, b.at);
            }
        };
    }

    private static final class Row {
        final long at;
        final String label;
        final String debit;
        final String credit;

        Row(long at, String label, String debit, String credit) {
            this.at = at;
            this.label = label;
            this.debit = debit;
            this.credit = credit;
        }
    }

    // -------------------------------------------------------------------- doc

    private static final class Doc {

        private final PdfDocument pdf = new PdfDocument();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Context ctx;

        private PdfDocument.Page page;
        private Canvas canvas;
        private int pageNo = 0;
        private float y = M;
        private boolean firstPage = true;

        Doc(Context c) {
            ctx = c;
            paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            fill.setStyle(Paint.Style.FILL);
        }

        // ---------------------------------------------------------- page frame

        private void newPage() {
            page = pdf.startPage(new PdfDocument.PageInfo.Builder(PW, PH, pageNo + 1).create());
            canvas = page.getCanvas();
            pageNo++;
            y = M;
            if (!firstPage) {
                text("الكانتين | AL KANTEN", 9, MUTED, false, PW - M, y + 4, Paint.Align.RIGHT);
                y += 16;
                hline();
            }
        }

        private void ensure(float need) {
            if (canvas == null || y + need > PH - M - 18) {
                finishPage();
                newPage();
            }
        }

        private void finishPage() {
            if (page == null) return;
            text("صفحة " + ArabicText.digits(pageNo), 8, MUTED, false, PW / 2f, PH - 22, Paint.Align.CENTER);
            text("الكانتين " + BuildInfo.VERSION_NAME, 8, MUTED, false, M, PH - 22, Paint.Align.LEFT);
            pdf.finishPage(page);
            page = null;
            canvas = null;
            firstPage = false;
        }

        // --------------------------------------------------------------- parts

        void heading(String title, String kind) {
            newPage();
            fill.setColor(PRIMARY);
            canvas.drawRect(0, 0, PW, 74, fill);

            text("الكانتين | AL KANTEN", 13, Color.WHITE, true, PW - M, 32, Paint.Align.RIGHT);
            text(kind + " | " + title, 15, Color.WHITE, true, PW - M, 56, Paint.Align.RIGHT);
            text("تاريخ الطباعة " + ArabicDate.dayMonthYear(System.currentTimeMillis(), null),
                    9, 0xCCFFFFFF, false, M, 56, Paint.Align.LEFT);
            y = 96;
        }

        void title(String s) {
            ensure(30);
            text(s, 19, INK, true, PW - M, y + 12, Paint.Align.RIGHT);
            y += 26;
        }

        void subtitle(String s) {
            ensure(16);
            text(s, 10, MUTED, false, PW - M, y + 8, Paint.Align.RIGHT);
            y += 15;
        }

        void section(String s) {
            ensure(34);
            y += 8;
            fill.setColor(SOFT);
            canvas.drawRoundRect(PW - M - 523, y, PW - M, y + 22, 6, 6, fill);
            text(s, 11.5f, PRIMARY, true, PW - M - 8, y + 15, Paint.Align.RIGHT);
            y += 30;
        }

        void kv(String label, String value, int valueColor) {
            kv(label, value, valueColor, false);
        }

        void kv(String label, String value, int valueColor, boolean strong) {
            ensure(22);
            text(label, strong ? 12 : 11, strong ? INK : MUTED, strong, PW - M - 6, y + 10, Paint.Align.RIGHT);
            text(value, strong ? 12.5f : 11.5f, valueColor, true, M + 6, y + 10, Paint.Align.LEFT);
            y += 20;
            hlineSoft();
        }

        void summary(String[][] pairs, int accent) {
            ensure(20 + pairs.length * 18f);
            y += 6;
            for (int i = 0; i < pairs.length; i++) {
                String[] p = pairs[i];
                boolean last = i == pairs.length - 1;
                text(p[0], 11, last ? INK : MUTED, last, PW - M - 6, y + 10, Paint.Align.RIGHT);
                text(p[1], last ? 12f : 11.5f, last ? accent : INK, true, M + 6, y + 10, Paint.Align.LEFT);
                y += 18;
            }
            y += 6;
        }

        void tableHeader(String a, String b, String c1, String c2) {
            ensure(26);
            fill.setColor(PRIMARY);
            canvas.drawRect(M, y, PW - M, y + 22, fill);
            text(a, 10, Color.WHITE, true, PW - M - 8, y + 15, Paint.Align.RIGHT);
            text(b, 9.5f, Color.WHITE, true, 325, y + 15, Paint.Align.RIGHT);
            text(c1, 9.5f, Color.WHITE, true, 215, y + 15, Paint.Align.RIGHT);
            text(c2, 9.5f, Color.WHITE, true, 110, y + 15, Paint.Align.RIGHT);
            y += 22;
        }

        void tableRow(String label, String date, String c1, String c2) {
            tableRow(label, date, c1, c2, RED, GREEN);
        }

        void tableRow(String label, String date, String c1, String c2, int c1Color, int c2Color) {
            ensure(20);
            if (((int) ((y - M) / 19)) % 2 == 0) {
                fill.setColor(SOFT);
                canvas.drawRect(M, y, PW - M, y + 19, fill);
            }
            text(label, 10, INK, false, PW - M - 8, y + 13, Paint.Align.RIGHT);
            text(date, 9.5f, MUTED, false, 325, y + 13, Paint.Align.RIGHT);
            text(c1, 10, c1Color, true, 215, y + 13, Paint.Align.RIGHT);
            text(c2, 10, c2Color, true, 110, y + 13, Paint.Align.RIGHT);
            y += 19;
        }

        void tableFooter(String label, String c1, String c2) {
            ensure(24);
            fill.setColor(SOFT);
            canvas.drawRect(M, y, PW - M, y + 22, fill);
            text(label, 10.5f, INK, true, PW - M - 8, y + 15, Paint.Align.RIGHT);
            text(c1, 10.5f, RED, true, 215, y + 15, Paint.Align.RIGHT);
            text(c2, 10.5f, GREEN, true, 110, y + 15, Paint.Align.RIGHT);
            y += 28;
        }

        void note(String s) {
            ensure(30);
            text(s, 9, MUTED, false, PW - M - 4, y + 10, Paint.Align.RIGHT);
            y += 16;
        }

        private void hline() {
            fill.setColor(LINE);
            canvas.drawRect(M, y, PW - M, y + 0.7f, fill);
            y += 8;
        }

        private void hlineSoft() {
            fill.setColor(0xFFEDF2F8);
            canvas.drawRect(M, y - 4, PW - M, y - 3.3f, fill);
        }

        private void text(String s, float size, int color, boolean bold, float x, float ty,
                          Paint.Align align) {
            paint.setTextSize(size);
            paint.setColor(color);
            paint.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif",
                    bold ? Typeface.BOLD : Typeface.NORMAL));
            paint.setTextAlign(align);
            canvas.drawText(s == null ? "" : s, x, ty, paint);
        }

        File finish(String fileName) {
            finishPage();
            File out = new File(dir(ctx), fileName);
            FileOutputStream os = null;
            try {
                os = new FileOutputStream(out);
                pdf.writeTo(os);
                os.flush();
            } catch (Exception e) {
                return null;
            } finally {
                try {
                    if (os != null) os.close();
                } catch (Exception ignored) {
                }
                pdf.close();
            }
            return out;
        }
    }
}

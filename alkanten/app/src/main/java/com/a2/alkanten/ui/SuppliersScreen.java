package com.a2.alkanten.ui;

import android.app.DatePickerDialog;
import android.view.Gravity;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.R;
import com.a2.alkanten.core.ArabicDate;
import com.a2.alkanten.core.ArabicText;
import com.a2.alkanten.core.Item;
import com.a2.alkanten.core.Money;
import com.a2.alkanten.core.Purchase;
import com.a2.alkanten.core.PurchaseLine;
import com.a2.alkanten.core.Sale;
import com.a2.alkanten.core.Supplier;
import com.a2.alkanten.data.PdfExport;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/** الموردين والمشتريات: تبويبين زي التصميم. */
public final class SuppliersScreen extends Screen {

    private final int tab;

    public SuppliersScreen(MainActivity act, int tab) {
        super(act);
        this.tab = tab;
    }

    @Override
    public String title() {
        return "الموردين والمشتريات";
    }

    @Override
    public IconView.Kind rightIcon() {
        return IconView.Kind.TRUCK;
    }

    @Override
    public View buildBody() {
        LinearLayout body = Ui.col(act);
        body.addView(tabs());
        if (tab == 0) {
            body.addView(suppliersTab());
        } else {
            body.addView(purchasesTab());
        }
        return body;
    }

    private View tabs() {
        LinearLayout box = Ui.row(act);
        box.setBackground(Ui.round(act, R.color.field, 12));
        box.setPadding(Ui.dp(act, 4), Ui.dp(act, 4), Ui.dp(act, 4), Ui.dp(act, 4));

        TextView suppliers = tabLabel("الموردين", tab == 0);
        suppliers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.replace(new SuppliersScreen(act, 0));
            }
        });
        TextView purchases = tabLabel("مشتريات", tab == 1);
        purchases.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.replace(new SuppliersScreen(act, 1));
            }
        });
        Ui.weighted(box, suppliers, 1f);
        box.addView(Ui.gap(act, 6));
        Ui.weighted(box, purchases, 1f);
        Ui.margin(box, 0, 0, 0, 14);
        return box;
    }

    private TextView tabLabel(String text, boolean active) {
        TextView v = Ui.t(act, text, 13.5f, active ? R.color.primary : R.color.muted, true);
        v.setGravity(Gravity.CENTER);
        v.setPadding(0, Ui.dp(act, 10), 0, Ui.dp(act, 10));
        if (active) {
            v.setBackground(Ui.round(act, R.color.surface, 10));
            v.setElevation(Ui.dp(act, 1));
        }
        return v;
    }

    // ---------------------------------------------------------------- موردين

    private View suppliersTab() {
        LinearLayout box = Ui.col(act);

        LinearLayout add = Ui.iconButton(act, IconView.Kind.PERSON_ADD, "إضافة مورد جديد", R.color.primary);
        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                supplierForm(null);
            }
        });
        Ui.margin(add, 0, 0, 0, 12);
        box.addView(add);

        List<Supplier> list = store.suppliers();
        if (list.isEmpty()) {
            box.addView(Ui.empty(act, "مفيش موردين لسه. ضيف أول مورد."));
            return box;
        }
        for (final Supplier s : list) {
            LinearLayout card = Ui.card(act);
            LinearLayout row = Ui.row(act);
            LinearLayout mid = Ui.col(act);
            mid.addView(Ui.t(act, s.name, 15, R.color.ink, true));
            if (!s.phone.isEmpty()) {
                mid.addView(Ui.t(act, ArabicText.toLatinDigits(s.phone), 11.5f, R.color.muted, false));
            }
            long due = store.supplierDue(s.id);
            mid.addView(Ui.t(act, due > 0 ? "مستحق: " + Money.withCurrency(due) : "مستحق: 0 ج.م",
                    12, due > 0 ? R.color.red : R.color.muted, true));
            Ui.weighted(row, mid, 1f);

            LinearLayout pdfBox = Ui.row(act);
            pdfBox.setPadding(Ui.dp(act, 8), 0, Ui.dp(act, 8), 0);
            pdfBox.addView(IconView.of(act, IconView.Kind.RECEIPT, Ui.color(act, R.color.primary), 18));
            pdfBox.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    supplierPdf(s);
                }
            });
            row.addView(pdfBox);

            LinearLayout editBox = Ui.row(act);
            editBox.setPadding(Ui.dp(act, 8), 0, Ui.dp(act, 8), 0);
            editBox.addView(IconView.of(act, IconView.Kind.EDIT, Ui.color(act, R.color.muted), 18));
            editBox.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    supplierForm(s);
                }
            });
            row.addView(editBox);

            TextView pay = Ui.pill(act, "سداد", R.color.white, R.color.green);
            pay.setPadding(Ui.dp(act, 14), Ui.dp(act, 8), Ui.dp(act, 14), Ui.dp(act, 8));
            pay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    paySupplier(s);
                }
            });
            row.addView(pay);
            card.addView(row);
            card.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    supplierForm(s);
                    return true;
                }
            });
            box.addView(card);
        }
        return box;
    }

    private void supplierForm(final Supplier existing) {
        final EditText name = Dialogs.textField(act, "مثال: شركة النور", existing == null ? "" : existing.name);
        final EditText phone = Dialogs.textField(act, "01xxxxxxxxx", existing == null ? "" : existing.phone);
        Dialogs.formValid(act, existing == null ? "مورد جديد" : "تعديل المورد",
                new View[]{Dialogs.labelled(act, "اسم المورد", name),
                        Dialogs.labelled(act, "رقم الموبايل", phone)}, "حفظ", new Dialogs.Submit() {
                    @Override
                    public boolean onSubmit() {
                        String n = name.getText().toString().trim();
                        if (n.isEmpty()) {
                            act.toast("اكتب اسم المورد");
                            return false;
                        }
                        Supplier s = new Supplier(existing == null ? 0 : existing.id, n,
                                phone.getText().toString().trim(), existing == null ? "" : existing.note);
                        store.saveSupplier(s);
                        act.render();
                        return true;
                    }
                });
    }

    private void supplierPdf(final Supplier s) {
        Dialogs.period(act, store.cycleStartDay(), new Dialogs.OnPeriod() {
            @Override
            public void onPeriod(long from, long to, String label) {
                java.io.File file = PdfExport.supplierStatement(act, store, s.id, from, to, label);
                if (file == null) {
                    act.toast("مش قادر أطلّع الملف");
                    return;
                }
                PdfExport.share(act, file);
            }
        });
    }

    private void paySupplier(final Supplier s) {
        final long due = store.supplierDue(s.id);
        final EditText amount = Dialogs.number(act, "مثال: 500", due > 0 ? Money.format(due) : "");
        Dialogs.formValid(act, "سداد للمورد " + s.name,
                new View[]{Dialogs.labelled(act, "المبلغ المسدد", amount)}, "سداد", new Dialogs.Submit() {
            @Override
            public boolean onSubmit() {
                final Long value = Money.parse(amount.getText().toString());
                if (value == null || value <= 0) {
                    act.toast("اكتب مبلغ صحيح");
                    return false;
                }
                Dialogs.method(act, "السداد خرج إزاي؟", new Dialogs.OnMethod() {
                    @Override
                    public void onMethod(String method) {
                        store.recordSupplierPayment(s.id, value, method, "");
                        act.toast("اتسجل سداد " + Money.withCurrency(value));
                        act.render();
                    }
                });
                return true;
            }
        });
    }

    // -------------------------------------------------------------- مشتريات

    private View purchasesTab() {
        LinearLayout box = Ui.col(act);

        // المورد
        View supplierRow = fieldRow("المورد", act.purchaseSupplierId == 0
                ? "اختار المورد" : act.purchaseSupplierName, IconView.Kind.TRUCK);
        supplierRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dialogs.pickSupplier(act, "المورد", new Dialogs.OnSupplier() {
                    @Override
                    public void onSupplier(Supplier supplier) {
                        act.purchaseSupplierId = supplier.id;
                        act.purchaseSupplierName = supplier.name;
                        refresh();
                    }
                });
            }
        });
        box.addView(supplierRow);

        // رقم الفاتورة
        final EditText invoice = Dialogs.textField(act, "مثال: 1234", act.purchaseInvoiceNo);
        invoice.setBackground(Ui.round(act, R.color.surface, 12));
        invoice.setHint("مثال: 1234");
        invoice.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            public void onTextChanged(CharSequence s, int a, int b, int c) {
                act.purchaseInvoiceNo = s.toString();
            }

            public void afterTextChanged(android.text.Editable s) {
            }
        });
        box.addView(Dialogs.labelled(act, "رقم الفاتورة", invoice));

        // التاريخ
        final long at = act.purchaseDate == 0 ? System.currentTimeMillis() : act.purchaseDate;
        View dateRow = fieldRow("التاريخ", ArabicDate.dayMonthYear(at, null), IconView.Kind.CALENDAR);
        dateRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Calendar c = Calendar.getInstance();
                c.setTimeInMillis(at);
                new DatePickerDialog(act, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        Calendar picked = Calendar.getInstance();
                        picked.set(year, month, day, 12, 0, 0);
                        picked.set(Calendar.MILLISECOND, 0);
                        act.purchaseDate = picked.getTimeInMillis();
                        refresh();
                    }
                }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
            }
        });
        box.addView(dateRow);

        // جدول البنود
        LinearLayout table = Ui.card(act);
        table.setPadding(0, 0, 0, 0);
        table.addView(tableHeader());
        if (act.purchaseDraft.isEmpty()) {
            TextView empty = Ui.t(act, "مفيش بنود. اضغط + إضافة صنف.", 12, R.color.faint, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, Ui.dp(act, 14), 0, Ui.dp(act, 14));
            table.addView(empty);
        } else {
            for (int i = 0; i < act.purchaseDraft.size(); i++) {
                table.addView(tableRow(act.purchaseDraft.get(i), i));
            }
        }
        LinearLayout addLine = Ui.row(act);
        addLine.setGravity(Gravity.CENTER);
        addLine.setPadding(0, Ui.dp(act, 10), 0, Ui.dp(act, 10));
        addLine.addView(IconView.of(act, IconView.Kind.PLUS, Ui.color(act, R.color.primary), 16));
        TextView addText = Ui.t(act, "إضافة صنف", 12.5f, R.color.primary, true);
        addText.setPadding(Ui.dp(act, 6), 0, 0, 0);
        addLine.addView(addText);
        addLine.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addLine();
            }
        });
        table.addView(Ui.divider(act));
        table.addView(addLine);
        box.addView(table);

        long total = draftTotal();
        // إجمالي الفاتورة
        LinearLayout totalRow = Ui.row(act);
        totalRow.setBackground(Ui.round(act, R.color.surface, 12));
        totalRow.setPadding(Ui.dp(act, 14), Ui.dp(act, 12), Ui.dp(act, 14), Ui.dp(act, 12));
        totalRow.addView(Ui.t(act, "إجمالي الفاتورة:", 13, R.color.ink, true));
        totalRow.addView(Ui.spacer(act));
        totalRow.addView(Ui.t(act, Money.format(total) + " ج.م", 18, R.color.red, true));
        Ui.margin(totalRow, 0, 0, 0, 8);
        box.addView(totalRow);

        // المدفوع
        final long paid = act.purchasePaid < 0 ? total : Math.min(act.purchasePaid, total);
        View paidRow = fieldRow("المدفوع",
                Money.format(paid) + " ج.م · " + (Sale.WALLET.equals(act.purchaseMethod) ? "محفظة" : "كاش"),
                IconView.Kind.CASH);
        paidRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editPaid(total);
            }
        });
        box.addView(paidRow);

        // صورة الفاتورة
        View photoRow = fieldRow("صور الفاتورة",
                act.purchasePhotoDraft.isEmpty() ? "ضيف صورة" : ArabicText.digits(act.purchasePhotoDraft.size()) + " صورة",
                IconView.Kind.RECEIPT);
        photoRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                photoMenu();
            }
        });
        box.addView(photoRow);

        LinearLayout save = Ui.iconButton(act, IconView.Kind.SAVE, "حفظ الفاتورة", R.color.primary);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                savePurchase();
            }
        });
        Ui.margin(save, 0, 4, 0, 16);
        box.addView(save);

        // آخر الفواتير
        List<Purchase> recent = store.purchasesBetween(0, Long.MAX_VALUE / 4);
        if (!recent.isEmpty()) {
            box.addView(Ui.section(act, "آخر الفواتير"));
            int shown = 0;
            for (Purchase p : recent) {
                if (shown++ >= 8) break;
                LinearLayout card = Ui.card(act);
                LinearLayout row = Ui.row(act);
                LinearLayout mid = Ui.col(act);
                mid.addView(Ui.t(act, (p.supplierName.isEmpty() ? "مورد" : p.supplierName)
                        + (p.invoiceNo.isEmpty() ? "" : " · #" + p.invoiceNo), 13, R.color.ink, true));
                mid.addView(Ui.t(act, ArabicDate.dayMonthYear(p.at, null) + " · "
                        + ArabicText.digits(p.lines.size()) + " بند", 11, R.color.faint, false));
                Ui.weighted(row, mid, 1f);
                LinearLayout amounts = Ui.col(act);
                amounts.setGravity(Gravity.CENTER);
                amounts.addView(Ui.t(act, Money.withCurrency(p.total), 13.5f, R.color.ink, true));
                amounts.addView(Ui.t(act, p.remaining() > 0 ? "باقي " + Money.format(p.remaining()) : "مسددة",
                        10.5f, p.remaining() > 0 ? R.color.red : R.color.green, true));
                row.addView(amounts);
                card.addView(row);
                final List<String> shots = p.images;
                card.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Dialogs.photos(act, "صور الفاتورة", shots);
                    }
                });
                box.addView(card);
            }
        }
        return box;
    }

    private View fieldRow(String label, String value, IconView.Kind icon) {
        LinearLayout row = Ui.row(act);
        row.setBackground(Ui.round(act, R.color.surface, 12));
        row.setPadding(Ui.dp(act, 14), Ui.dp(act, 12), Ui.dp(act, 14), Ui.dp(act, 12));
        row.addView(Ui.t(act, label, 12.5f, R.color.muted, true));
        row.addView(Ui.spacer(act));
        TextView v = Ui.t(act, value, 13.5f, R.color.ink, true);
        row.addView(v);
        row.addView(Ui.gap(act, 8));
        row.addView(IconView.of(act, icon, Ui.color(act, R.color.primary), 18));
        Ui.margin(row, 0, 0, 0, 8);
        return row;
    }

    private View tableHeader() {
        LinearLayout row = Ui.row(act);
        row.setBackground(Ui.round(act, R.color.primary_light, 12));
        row.setPadding(Ui.dp(act, 10), Ui.dp(act, 9), Ui.dp(act, 10), Ui.dp(act, 9));
        row.addView(col("الصنف", 1f));
        row.addView(col("الكمية", 0.6f));
        row.addView(col("سعر الشراء", 0.8f));
        row.addView(col("الإجمالي", 0.8f));
        return row;
    }

    private View col(String text, float weight) {
        TextView v = Ui.t(act, text, 11.5f, R.color.primary, true);
        v.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, weight);
        v.setLayoutParams(p);
        return v;
    }

    private View tableRow(final PurchaseLine line, final int index) {
        LinearLayout row = Ui.row(act);
        row.setPadding(Ui.dp(act, 10), Ui.dp(act, 9), Ui.dp(act, 10), Ui.dp(act, 9));
        row.addView(cell(line.itemName, 1f, R.color.ink, true));
        row.addView(cell(ArabicText.digits(line.qty), 0.6f, R.color.ink, false));
        row.addView(cell(Money.format(line.unitCost), 0.8f, R.color.ink, false));
        row.addView(cell(Money.format(line.total()), 0.8f, R.color.ink, true));
        row.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                act.purchaseDraft.remove(index);
                refresh();
                return true;
            }
        });
        return row;
    }

    private View cell(String text, float weight, int colorRes, boolean bold) {
        TextView v = Ui.t(act, text, 12, colorRes, bold);
        v.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, weight);
        v.setLayoutParams(p);
        return v;
    }

    private long draftTotal() {
        long total = 0;
        for (PurchaseLine l : act.purchaseDraft) total += l.total();
        return total;
    }

    private void addLine() {
        Dialogs.pickItem(act, "صنف في الفاتورة", new Dialogs.OnItem() {
            @Override
            public void onItem(final Item item) {
                final EditText qty = Dialogs.number(act, "مثال: 12", "1");
                final EditText cost = Dialogs.number(act, "مثال: 10",
                        item.cost == 0 ? "" : Money.format(item.cost));
                final EditText margin = Dialogs.number(act, "مثال: 2",
                        item.margin == 0 ? "" : Money.format(item.margin));

                // الإجمالي بيتحسب قدامه وهو بيكتب: الكمية × (شراء + ربح).
                final TextView lineTotal = Ui.t(act, "", 13, R.color.red, true);
                lineTotal.setPadding(Ui.dp(act, 2), Ui.dp(act, 2), Ui.dp(act, 2), Ui.dp(act, 2));
                android.text.TextWatcher watcher = new android.text.TextWatcher() {
                    public void beforeTextChanged(CharSequence s, int a, int b, int c) {
                    }

                    public void onTextChanged(CharSequence s, int a, int b, int c) {
                        long q = number(qty.getText().toString(), 0);
                        Long cst = Money.parse(cost.getText().toString());
                        Long mgn = Money.parse(margin.getText().toString());
                        long unit = Item.priceFor(cst == null ? 0 : cst, mgn == null ? 0 : mgn);
                        lineTotal.setText("إجمالي البند: " + Money.withCurrency(unit * Math.max(0, q))
                                + "  ·  سعر البيع للقطعة " + Money.withCurrency(unit));
                    }

                    public void afterTextChanged(android.text.Editable s) {
                    }
                };
                qty.addTextChangedListener(watcher);
                cost.addTextChangedListener(watcher);
                margin.addTextChangedListener(watcher);
                watcher.onTextChanged("", 0, 0, 0);

                Dialogs.formValid(act, item.name,
                        new View[]{Dialogs.labelled(act, "الكمية", qty),
                                Dialogs.labelled(act, "سعر الشراء للقطعة", cost),
                                Dialogs.labelled(act, "الربح للقطعة", margin),
                                lineTotal}, "إضافة",
                        new Dialogs.Submit() {
                            @Override
                            public boolean onSubmit() {
                                String qt = ArabicText.toLatinDigits(qty.getText().toString()).trim();
                                int q;
                                try {
                                    q = Integer.parseInt(qt);
                                } catch (Exception e) {
                                    act.toast("الكمية لازم تكون عدد صحيح");
                                    return false;
                                }
                                if (q <= 0) {
                                    act.toast("الكمية لازم تكون أكبر من صفر");
                                    return false;
                                }
                                Long c = Money.parse(cost.getText().toString());
                                Long m = Money.parse(margin.getText().toString());
                                if (c == null || m == null) {
                                    act.toast("سعر الشراء والربح بالأرقام");
                                    return false;
                                }
                                act.purchaseDraft.add(new PurchaseLine(item.id, item.name, q, c, m,
                                        Item.priceFor(c, m)));
                                refresh();
                                return true;
                            }
                        });
            }
        });
    }

    private void editPaid(final long total) {
        final long paid = act.purchasePaid < 0 ? total : act.purchasePaid;
        final EditText amount = Dialogs.number(act, "مثال: 1000", Money.format(paid));
        Dialogs.formValid(act, "المدفوع",
                new View[]{Dialogs.labelled(act, "المدفوع من الفاتورة", amount)}, "حفظ", new Dialogs.Submit() {
            @Override
            public boolean onSubmit() {
                Long v = Money.parse(amount.getText().toString());
                if (v == null) {
                    act.toast("اكتب مبلغ صحيح (صفر لو مدفعتش حاجة)");
                    return false;
                }
                if (v > total) {
                    act.toast("المدفوع أكبر من إجمالي الفاتورة");
                    return false;
                }
                act.purchasePaid = v;
                Dialogs.method(act, "المدفوع خرج إزاي؟", new Dialogs.OnMethod() {
                    @Override
                    public void onMethod(String method) {
                        act.purchaseMethod = method;
                        refresh();
                    }
                });
                return true;
            }
        });
    }

    private void savePurchase() {
        if (act.purchaseSupplierId == 0) {
            act.toast("اختار المورد الأول");
            return;
        }
        if (act.purchaseDraft.isEmpty()) {
            act.toast("الفاتورة من غير بنود");
            return;
        }
        if (com.a2.alkanten.core.MoneyRules.PHOTO_REQUIRED && act.purchasePhotoDraft.isEmpty()) {
            Dialogs.alert(act, "صورة الفاتورة مطلوبة",
                    "صوّر الفاتورة الأول (أو اختارها من المعرض)، وبعدها احفظ.");
            return;
        }
        long total = draftTotal();
        long paid = act.purchasePaid < 0 ? total : Math.min(act.purchasePaid, total);
        long at = act.purchaseDate == 0 ? System.currentTimeMillis() : act.purchaseDate;
        long id = store.recordPurchase(act.purchaseSupplierId, act.purchaseSupplierName,
                act.purchaseInvoiceNo, at, paid, act.purchaseMethod, act.purchaseDraft);
        for (String path : act.purchasePhotoDraft) store.addPurchaseImage(id, path);
        act.purchaseDraft.clear();
        act.purchasePhotoDraft.clear();
        act.purchaseSupplierId = 0;
        act.purchaseSupplierName = "";
        act.purchaseInvoiceNo = "";
        act.purchasePaid = -1;
        act.purchaseDate = 0;
        act.toast("اتحفظت الفاتورة " + Money.withCurrency(total));
        refresh();
    }

    /** صور الفاتورة: تصوير، من المعرض، أو عرض اللي اتضاف. */
    private void photoMenu() {
        final List<String> drafts = act.purchasePhotoDraft;
        String[] items = drafts.isEmpty()
                ? new String[]{"تصوير الفاتورة", "من المعرض"}
                : new String[]{"تصوير الفاتورة", "من المعرض",
                "عرض الصور (" + ArabicText.digits(drafts.size()) + ")"};
        new android.app.AlertDialog.Builder(act)
                .setTitle("صور الفاتورة")
                .setItems(items, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int which) {
                        if (which == 0) {
                            act.addPhotoFromCamera(new MainActivity.PhotoResult() {
                                @Override
                                public void onPhoto(String path) {
                                    if (path != null) act.purchasePhotoDraft.add(path);
                                    refresh();
                                }
                            });
                        } else if (which == 1) {
                            act.addPhotoFromGallery(new MainActivity.PhotoResult() {
                                @Override
                                public void onPhoto(String path) {
                                    if (path != null) act.purchasePhotoDraft.add(path);
                                    refresh();
                                }
                            });
                        } else {
                            Dialogs.photos(act, "صور الفاتورة", new ArrayList<String>(drafts));
                        }
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private long number(String text, long def) {
        try {
            return Long.parseLong(ArabicText.toLatinDigits(text).trim());
        } catch (Exception e) {
            return def;
        }
    }
}

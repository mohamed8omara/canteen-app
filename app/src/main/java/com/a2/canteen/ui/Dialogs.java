package com.a2.canteen.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.view.Gravity;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.a2.canteen.MainActivity;
import com.a2.canteen.R;
import com.a2.canteen.core.ArabicDate;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.core.Customer;
import com.a2.canteen.core.Item;
import com.a2.canteen.core.ItemNames;
import com.a2.canteen.core.Money;
import com.a2.canteen.core.MoneyRules;
import com.a2.canteen.core.PurchaseLine;
import com.a2.canteen.core.Supplier;
import com.a2.canteen.data.Store;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/** Every form and picker the screens open. */
public final class Dialogs {

    public interface CustomerPick {
        void onPick(Customer customer);
    }

    public interface RangePick {
        void onRange(long from, long to);
    }

    /** بعد ما الصنف يتسجل (جديد أو متعدّل) — بيستخدمه بند الفاتورة عشان يكمّل عليه. */
    public interface ItemSaved {
        void onSaved(Item item);
    }

    private interface Submit {
        boolean onSubmit();
    }

    private Dialogs() {}

    private static MainActivity act(Activity a) {
        return (MainActivity) a;
    }

    private static void toast(Activity a, String text) {
        Toast.makeText(a, text, Toast.LENGTH_SHORT).show();
    }

    private static void showForm(final Activity a, String title, View content, String positive,
                                 final Submit submit) {
        final AlertDialog dialog = new AlertDialog.Builder(a)
                .setTitle(title)
                .setView(content)
                .setPositiveButton(positive, null)
                .setNegativeButton("إلغاء", null)
                .create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (submit.onSubmit()) dialog.dismiss();
                    }
                });
            }
        });
        dialog.show();
    }

    private static LinearLayout formBody(Activity a) {
        LinearLayout body = Ui.col(a);
        int pad = Ui.dp(a, 18);
        body.setPadding(pad, Ui.dp(a, 8), pad, Ui.dp(a, 4));
        return body;
    }

    private static void addField(LinearLayout body, View field, int topMargin) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.topMargin = Ui.dp(body.getContext(), topMargin);
        body.addView(field, p);
    }

    // ------------------------------------------------------------------ amounts

    public static void payment(final Activity a, final Customer customer) {
        final LinearLayout body = formBody(a);
        long balance = act(a).store.customerBalance(customer.id);
        String label = balance > 0 ? "عليه " + Money.withCurrency(balance)
                : (balance < 0 ? "ليه " + Money.withCurrency(-balance) : "حسابه مساوي");
        body.addView(Ui.t(a, customer.name + " · " + label, 12, R.color.muted, false));
        final EditText amount = Ui.numberField(a, "المبلغ اللي دفعه");
        addField(body, amount, 10);
        final EditText note = Ui.textField(a, "ملاحظة (اختياري)");
        addField(body, note, 8);

        showForm(a, "دفعة من " + customer.name, body, "سجّل الدفعة", new Submit() {
            @Override
            public boolean onSubmit() {
                Long piastres = Money.parse(amount.getText().toString());
                if (piastres == null || piastres <= 0) {
                    toast(a, "اكتب مبلغ صح");
                    return false;
                }
                act(a).store.recordPayment(customer.id, piastres, note.getText().toString().trim());
                toast(a, "اتسجلت دفعة " + Money.withCurrency(piastres));
                act(a).render();
                return true;
            }
        });
    }

    public static void expense(final Activity a) {
        final LinearLayout body = formBody(a);
        final EditText amount = Ui.numberField(a, "المبلغ");
        addField(body, amount, 4);
        final EditText note = Ui.textField(a, "البيان — اتصرف على إيه؟");
        addField(body, note, 8);

        showForm(a, "مصروف من الدرج", body, "سجّل المصروف", new Submit() {
            @Override
            public boolean onSubmit() {
                Long piastres = Money.parse(amount.getText().toString());
                if (piastres == null || piastres <= 0) {
                    toast(a, "اكتب مبلغ صح");
                    return false;
                }
                String why = note.getText().toString().trim();
                if (why.isEmpty()) {
                    toast(a, "اكتب البيان");
                    return false;
                }
                act(a).store.recordExpense(piastres, why);
                toast(a, "اتسجل مصروف " + Money.withCurrency(piastres));
                act(a).render();
                return true;
            }
        });
    }

    public static void voucher(final Activity a) {
        final List<String> photos = act(a).voucherPhotoDraft;
        for (String old : photos) com.a2.canteen.data.Photos.delete(old);
        photos.clear();

        final LinearLayout body = formBody(a);
        final EditText amount = Ui.numberField(a, "المبلغ");
        addField(body, amount, 4);
        final EditText purpose = Ui.textField(a, "الغرض — سحب ليه؟");
        addField(body, purpose, 8);
        final EditText person = Ui.textField(a, "الشخص");
        addField(body, person, 8);
        final LinearLayout photoHost = Ui.col(a);
        addField(body, photoHost, 12);
        PhotoStrip.mount(act(a), photoHost, photos, true, null);

        final AlertDialog dialog = new AlertDialog.Builder(a)
                .setTitle("بون — سحب نقدي من الدرج")
                .setView(body)
                .setPositiveButton("سجّل البون", null)
                .setNegativeButton("إلغاء", null)
                .create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Long piastres = Money.parse(amount.getText().toString());
                        if (piastres == null || piastres <= 0) {
                            toast(a, "اكتب مبلغ صح");
                            return;
                        }
                        if (MoneyRules.VOUCHER_MAX > 0 && piastres > MoneyRules.VOUCHER_MAX) {
                            toast(a, "أقصى مبلغ للبون " + Money.withCurrency(MoneyRules.VOUCHER_MAX));
                            return;
                        }
                        final String why = purpose.getText().toString().trim();
                        final String who = person.getText().toString().trim();
                        if (why.isEmpty() || who.isEmpty()) {
                            toast(a, "الغرض والشخص مطلوبين");
                            return;
                        }
                        final long value = piastres;
                        if (MoneyRules.PHOTO_REQUIRED && photos.isEmpty()) {
                            photoWarning(a, "البون من غير صورة", new Runnable() {
                                @Override
                                public void run() {
                                    saveVoucher(a, value, why, who, photos);
                                    dialog.dismiss();
                                }
                            }, new Runnable() {
                                @Override
                                public void run() {
                                    act(a).addPhotoFromCamera(new MainActivity.PhotoResult() {
                                        @Override
                                        public void onPhoto(String path) {
                                            photos.add(path);
                                            PhotoStrip.mount(act(a), photoHost, photos, true, null);
                                        }
                                    });
                                }
                            });
                            return;
                        }
                        saveVoucher(a, value, why, who, photos);
                        dialog.dismiss();
                    }
                });
            }
        });
        dialog.show();
    }

    private static void saveVoucher(Activity a, long amount, String purpose, String person,
                                    List<String> photos) {
        long id = act(a).store.recordVoucher(amount, purpose, person);
        for (String path : photos) act(a).store.addVoucherImage(id, path);
        photos.clear();
        toast(a, "اتسجل بون " + Money.withCurrency(amount));
        act(a).render();
    }

    // ----------------------------------------------------------------- customers

    public static void pickCustomer(final Activity a, String title, final CustomerPick cb) {
        final List<Customer> customers = act(a).store.customers();
        final List<String> labels = new ArrayList<>();
        if (MoneyRules.ALLOW_CASH_SALES) labels.add("بيع نقدي — من غير زبون");
        for (Customer c : customers) {
            long b = act(a).store.customerBalance(c.id);
            String tail = b > 0 ? " · عليه " + Money.format(b) : (b < 0 ? " · ليه " + Money.format(-b) : "");
            labels.add(c.name + tail);
        }
        labels.add("＋ زبون جديد");

        new AlertDialog.Builder(a)
                .setTitle(title)
                .setItems(labels.toArray(new String[0]), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        int cashOffset = MoneyRules.ALLOW_CASH_SALES ? 1 : 0;
                        if (MoneyRules.ALLOW_CASH_SALES && which == 0) {
                            cb.onPick(null);
                            return;
                        }
                        int customerIndex = which - cashOffset;
                        if (customerIndex >= 0 && customerIndex < customers.size()) {
                            cb.onPick(customers.get(customerIndex));
                        } else {
                            customerForm(a, null);
                        }
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    public static void customerForm(final Activity a, final Customer existing) {
        final LinearLayout body = formBody(a);
        final EditText name = Ui.textField(a, "الاسم");
        if (existing != null) name.setText(existing.name);
        addField(body, name, 4);
        final EditText phone = Ui.phoneField(a, "الموبايل");
        if (existing != null) phone.setText(ArabicText.toLatinDigits(existing.phone));
        addField(body, phone, 8);
        final CheckBox wallet = new CheckBox(a);
        wallet.setText("الرقم عليه محفظة إلكترونية");
        wallet.setTextColor(Ui.color(a, R.color.ink));
        wallet.setTextSize(Ui.sp(13));
        wallet.setChecked(existing != null && existing.wallet);
        addField(body, wallet, 6);

        final AlertDialog dialog = new AlertDialog.Builder(a)
                .setTitle(existing == null ? "زبون جديد" : "تعديل الزبون")
                .setView(body)
                .setPositiveButton("حفظ", null)
                .setNeutralButton(existing == null ? null : "حذف", null)
                .setNegativeButton("إلغاء", null)
                .create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String n = name.getText().toString().trim();
                        if (n.isEmpty()) {
                            toast(a, "اكتب اسم الزبون");
                            return;
                        }
                        Customer c = existing == null
                                ? new Customer(0, n, phone.getText().toString().trim(), wallet.isChecked(), true)
                                : existing;
                        c.name = n;
                        c.phone = phone.getText().toString().trim();
                        c.wallet = wallet.isChecked();
                        long id = act(a).store.saveCustomer(c);
                        toast(a, "اتحفظ");
                        dialog.dismiss();
                        if (existing == null) act(a).saleCustomerId = id;
                        act(a).render();
                    }
                });
                if (existing != null) {
                    dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            act(a).store.archiveCustomer(existing.id);
                            toast(a, "اتشال من القايمة — حركاته محفوظة");
                            dialog.dismiss();
                            act(a).render();
                        }
                    });
                }
            }
        });
        dialog.show();
    }

    // --------------------------------------------------------------------- items

    public static void itemForm(final Activity a, final Item existing) {
        itemForm(a, existing, null);
    }

    public static void itemForm(final Activity a, final Item existing, final ItemSaved onSaved) {
        final List<Item> known = act(a).store.items();
        final LinearLayout body = formBody(a);
        // الصنف اللي اتحط من القايمة المنسدلة (لو المستخدم دوس على واحد موجود)
        final Item[] picked = new Item[]{null};

        final EditText cost = Ui.numberField(a, "سعر الشراء للقطعة");
        final EditText margin = Ui.numberField(a, "الربح لكل قطعة");
        final EditText stock = Ui.field(a, "الكمية المتاحة",
                android.text.InputType.TYPE_CLASS_NUMBER);
        final TextView preview = Ui.t(a, "", 12, R.color.green, true);
        final TextView note = Ui.t(a, "", 10.5f, R.color.green, false);
        note.setVisibility(View.GONE);

        final Runnable updatePreview = new Runnable() {
            @Override
            public void run() {
                Long c = Money.parse(cost.getText().toString());
                Long m = Money.parse(margin.getText().toString());
                if (c == null) c = 0L;
                if (m == null) m = 0L;
                preview.setText("سعر البيع = " + Money.withCurrency(Item.priceFor(c, m)));
            }
        };

        final AutoCompleteTextView[] nameRef = new AutoCompleteTextView[1];
        final AutoCompleteTextView name = NameField.create(a, known, new NameField.OnPick() {
            @Override
            public void onPick(Item item) {
                picked[0] = item;
                AutoCompleteTextView field = nameRef[0];
                if (field == null) return;
                field.setText(item.name);
                field.setSelection(field.getText().length());
                cost.setText(Money.format(item.cost).replace('٫', '.'));
                margin.setText(Money.format(item.margin).replace('٫', '.'));
                stock.setText(ArabicText.digits(item.stock));
                updatePreview.run();
                note.setText("ده صنف موجود — الحفظ هيعدّل بياناته مش هيعمل صنف جديد.");
                note.setVisibility(View.VISIBLE);
            }
        });
        nameRef[0] = name;
        if (existing != null) name.setText(existing.name);
        addField(body, name, 4);
        addField(body, note, 4);
        if (existing != null) cost.setText(Money.format(existing.cost).replace('٫', '.'));
        addField(body, cost, 8);
        if (existing != null) margin.setText(Money.format(existing.margin).replace('٫', '.'));
        addField(body, margin, 8);
        if (existing != null) stock.setText(ArabicText.digits(existing.stock));
        addField(body, stock, 8);

        addField(body, preview, 10);
        updatePreview.run();
        android.text.TextWatcher watcher = new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePreview.run();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        };
        cost.addTextChangedListener(watcher);
        margin.addTextChangedListener(watcher);

        final AlertDialog dialog = new AlertDialog.Builder(a)
                .setTitle(existing == null ? "صنف جديد" : "تعديل الصنف")
                .setView(body)
                .setPositiveButton("حفظ", null)
                .setNeutralButton(existing == null ? null : "حذف", null)
                .setNegativeButton("إلغاء", null)
                .create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String n = name.getText().toString().trim();
                        if (n.isEmpty()) {
                            toast(a, "اكتب اسم الصنف");
                            return;
                        }
                        Long c = Money.parse(cost.getText().toString());
                        Long m = Money.parse(margin.getText().toString());
                        if (c == null) c = 0L;
                        if (m == null) m = 0L;
                        int qty = 0;
                        try {
                            qty = Integer.parseInt(ArabicText.toLatinDigits(
                                    stock.getText().toString().trim()));
                        } catch (NumberFormatException ignored) {
                            qty = 0;
                        }

                        // لو الاسم ده موجود بالفعل: مفيش صنف تاني بنفس الاسم.
                        final Item target = existing != null ? existing : picked[0];
                        long exceptId = target == null ? 0 : target.id;
                        Item dup = ItemNames.exact(known, n, exceptId);
                        if (dup != null) {
                            duplicateItem(a, dialog, dup, onSaved);
                            return;
                        }

                        Item it = target == null
                                ? new Item(0, n, c, m, Item.priceFor(c, m), qty, true) : target;
                        it.name = n;
                        it.cost = c;
                        it.margin = m;
                        it.price = Item.priceFor(c, m);
                        it.stock = qty;
                        long id = act(a).store.saveItem(it);
                        if (id <= 0) {
                            toast(a, "الصنف «" + n + "» موجود بالفعل");
                            return;
                        }
                        toast(a, "اتحفظ");
                        dialog.dismiss();
                        act(a).render();
                        if (onSaved != null) onSaved.onSaved(it);
                    }
                });
                if (existing != null) {
                    dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            act(a).store.archiveItem(existing.id);
                            toast(a, "اتشال من القايمة");
                            dialog.dismiss();
                            act(a).render();
                        }
                    });
                }
            }
        });
        dialog.show();
    }

    /** رسالة التكرار: بنعرض الصنف الموجود ونقدر نفتحه على طول. */
    private static void duplicateItem(final Activity a, final AlertDialog parent, final Item dup,
                                      final ItemSaved onSaved) {
        new AlertDialog.Builder(a)
                .setTitle("الصنف موجود بالفعل")
                .setMessage("«" + dup.name + "» مسجّل عندك. مش هنعمل نسخة تانية بنفس الاسم.")
                .setPositiveButton("افتحه", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        parent.dismiss();
                        itemForm(a, dup, onSaved);
                    }
                })
                .setNegativeButton("أعدّل الاسم", null)
                .show();
    }

    // ----------------------------------------------------------------- suppliers

    public static void pickSupplier(final Activity a) {
        final List<Supplier> suppliers = act(a).store.suppliers();
        final List<String> labels = new ArrayList<>();
        for (Supplier s : suppliers) labels.add(s.name);
        labels.add("＋ مورد جديد");

        new AlertDialog.Builder(a)
                .setTitle("المورد")
                .setItems(labels.toArray(new String[0]), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        if (which < suppliers.size()) {
                            Supplier s = suppliers.get(which);
                            act(a).purchaseSupplierId = s.id;
                            act(a).purchaseSupplierName = s.name;
                            act(a).render();
                        } else {
                            supplierForm(a);
                        }
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    public static void supplierForm(final Activity a) {
        supplierForm(a, null);
    }

    public static void supplierForm(final Activity a, final Supplier existing) {
        final LinearLayout body = formBody(a);
        final EditText name = Ui.textField(a, "اسم المورد");
        if (existing != null) name.setText(existing.name);
        addField(body, name, 4);
        final EditText phone = Ui.phoneField(a, "التليفون (اختياري)");
        if (existing != null) phone.setText(ArabicText.toLatinDigits(existing.phone));
        addField(body, phone, 8);

        final AlertDialog dialog = new AlertDialog.Builder(a)
                .setTitle(existing == null ? "مورد جديد" : "تعديل المورد")
                .setView(body)
                .setPositiveButton("حفظ", null)
                .setNeutralButton(existing == null ? null : "حذف", null)
                .setNegativeButton("إلغاء", null)
                .create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String n = name.getText().toString().trim();
                        if (n.isEmpty()) {
                            toast(a, "اكتب اسم المورد");
                            return;
                        }
                        Supplier s = existing == null ? new Supplier(0, n, "", "") : existing;
                        s.name = n;
                        s.phone = phone.getText().toString().trim();
                        long id = act(a).store.saveSupplier(s);
                        act(a).purchaseSupplierId = id;
                        act(a).purchaseSupplierName = n;
                        toast(a, "اتحفظ");
                        dialog.dismiss();
                        act(a).render();
                    }
                });
                if (existing != null) {
                    dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            act(a).store.deleteSupplier(existing.id);
                            toast(a, "اتشال");
                            dialog.dismiss();
                            act(a).render();
                        }
                    });
                }
            }
        });
        dialog.show();
    }

    // ------------------------------------------------------------ purchase line

    public static void purchaseLine(final Activity a) {
        final List<Item> items = act(a).store.items();
        final List<String> labels = new ArrayList<>();
        for (Item it : items) {
            labels.add(it.name + " · شراء " + Money.format(it.cost) + " · ربح " + Money.format(it.margin));
        }
        labels.add("＋ صنف جديد");

        new AlertDialog.Builder(a)
                .setTitle("ضيف بند")
                .setItems(labels.toArray(new String[0]), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        if (which < items.size()) {
                            lineForm(a, items.get(which));
                        } else {
                            itemForm(a, null, new ItemSaved() {
                                @Override
                                public void onSaved(Item item) {
                                    lineForm(a, item);
                                }
                            });
                        }
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private static void lineForm(final Activity a, final Item item) {
        final LinearLayout body = formBody(a);
        body.addView(Ui.t(a, item.name, 14, R.color.ink, true));
        final EditText qty = Ui.field(a, "العدد", android.text.InputType.TYPE_CLASS_NUMBER);
        addField(body, qty, 10);
        final EditText cost = Ui.numberField(a, "سعر الشراء للقطعة");
        cost.setText(Money.format(item.cost).replace('٫', '.'));
        addField(body, cost, 8);
        final EditText margin = Ui.numberField(a, "الربح لكل قطعة");
        margin.setText(Money.format(item.margin).replace('٫', '.'));
        addField(body, margin, 8);
        final TextView preview = Ui.t(a, "", 12, R.color.green, true);
        addField(body, preview, 10);
        final Runnable update = new Runnable() {
            @Override
            public void run() {
                Long c = Money.parse(cost.getText().toString());
                Long m = Money.parse(margin.getText().toString());
                if (c == null) c = 0L;
                if (m == null) m = 0L;
                preview.setText("سعر البيع = " + Money.withCurrency(Item.priceFor(c, m)));
            }
        };
        update.run();
        android.text.TextWatcher w = new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                update.run();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        };
        cost.addTextChangedListener(w);
        margin.addTextChangedListener(w);

        showForm(a, "بند الفاتورة", body, "ضيف", new Submit() {
            @Override
            public boolean onSubmit() {
                int n;
                try {
                    n = Integer.parseInt(ArabicText.toLatinDigits(qty.getText().toString().trim()));
                } catch (NumberFormatException e) {
                    toast(a, "اكتب عدد صح");
                    return false;
                }
                if (n <= 0) {
                    toast(a, "العدد لازم يكون أكبر من صفر");
                    return false;
                }
                Long c = Money.parse(cost.getText().toString());
                Long m = Money.parse(margin.getText().toString());
                if (c == null) c = 0L;
                if (m == null) m = 0L;
                act(a).purchaseDraft.add(new PurchaseLine(item.id, item.name, n, c, m,
                        Item.priceFor(c, m)));
                act(a).render();
                return true;
            }
        });
    }

    // -------------------------------------------------------------------- range

    public static void rangePicker(final Activity a, final RangePick cb) {
        final Calendar cal = Calendar.getInstance();
        new DatePickerDialog(a, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int day) {
                Calendar from = Calendar.getInstance();
                from.set(year, month, day, 0, 0, 0);
                from.set(Calendar.MILLISECOND, 0);
                final long fromMillis = from.getTimeInMillis();
                new DatePickerDialog(a, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view2, int y2, int m2, int d2) {
                        Calendar to = Calendar.getInstance();
                        to.set(y2, m2, d2, 23, 59, 59);
                        to.set(Calendar.MILLISECOND, 999);
                        cb.onRange(fromMillis, to.getTimeInMillis());
                    }
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
            }
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    // ------------------------------------------------------------------ settings

    public static void cycleStartDay(final Activity a) {
        final LinearLayout body = formBody(a);
        body.addView(Ui.t(a, "الدورة بتبدأ يوم كام في الشهر؟ (١ – ٣١)", 12, R.color.muted, false));
        final EditText day = Ui.field(a, "١٨", android.text.InputType.TYPE_CLASS_NUMBER);
        day.setText(ArabicText.digits(act(a).store.cycleStartDay()));
        addField(body, day, 10);
        body.addView(Ui.t(a, "لو اخترت ٢٩ أو ٣٠ أو ٣١ في شهر قصير، بتتحسب آخر يوم في الشهر.",
                10.5f, R.color.faint, false));

        showForm(a, "يوم بداية الدورة", body, "حفظ", new Submit() {
            @Override
            public boolean onSubmit() {
                int value;
                try {
                    value = Integer.parseInt(ArabicText.toLatinDigits(day.getText().toString().trim()));
                } catch (NumberFormatException e) {
                    toast(a, "اكتب يوم من ١ لـ ٣١");
                    return false;
                }
                if (value < 1 || value > 31) {
                    toast(a, "اليوم لازم يكون من ١ لـ ٣١");
                    return false;
                }
                act(a).store.setInt(Store.KEY_CYCLE_START, value);
                act(a).render();
                return true;
            }
        });
    }

    public static void fontScale(final Activity a) {
        final float[] steps = {0.9f, 1f, 1.12f, 1.25f};
        String[] labels = {"صغير", "عادي", "كبير", "أكبر"};
        float current = act(a).store.getFloat(Store.KEY_FONT_SCALE, 1f);
        int selected = 1;
        for (int i = 0; i < steps.length; i++) {
            if (Math.abs(steps[i] - current) < 0.02f) selected = i;
        }
        new AlertDialog.Builder(a)
                .setTitle("مقاس الخط")
                .setSingleChoiceItems(labels, selected, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        act(a).store.setFloat(Store.KEY_FONT_SCALE, steps[which]);
                        d.dismiss();
                        act(a).reloadFontScale();
                    }
                })
                .show();
    }

    /** Plain yes/no confirmation. */
    public static void confirm(final Activity a, String title, String message, String positive,
                               final Runnable onYes) {
        new AlertDialog.Builder(a)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(positive, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        onYes.run();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    /**
     * تحذير قصير قبل الحفظ من غير صورة: «متأكد؟» مع زرار «صوّر» وزرار
     * «احفظ من غير صورة».
     */
    public static void photoWarning(final Activity a, String title, final Runnable onSave,
                                    final Runnable onTakePhoto) {
        new AlertDialog.Builder(a)
                .setTitle(title)
                .setMessage("متأكد؟")
                .setPositiveButton("احفظ من غير صورة", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        onSave.run();
                    }
                })
                .setNegativeButton("صوّر", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        onTakePhoto.run();
                    }
                })
                .show();
    }

    /** Simple message with one button. */
    public static void info(final Activity a, String title, String message) {
        new AlertDialog.Builder(a)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("تمام", null)
                .show();
    }
}

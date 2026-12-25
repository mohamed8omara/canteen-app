package com.a2.canteen.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.a2.canteen.R;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.core.Item;
import com.a2.canteen.core.Money;
import com.a2.canteen.data.Db;

import java.util.List;

/** Add, re-price and retire the items on sale. */
public class ItemsActivity extends Activity {

    private Db db;
    private Palette p;
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        p = Palette.of(this);
        db = new Db(this);
        setContentView(buildRoot());
        refresh();
    }

    private View buildRoot() {
        LinearLayout root = Ui.column(this);
        root.setBackgroundColor(p.bg);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        LinearLayout header = Ui.row(this);
        header.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 6));
        TextView title = Ui.bold(this, getString(R.string.manage_items), 18, p.text);
        title.setLayoutParams(Ui.lpWeight(1));
        header.addView(title);
        TextView back = Ui.bold(this, getString(R.string.back), 14, p.primary);
        back.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
        back.setClickable(true);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        header.addView(back);
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        list = Ui.column(this);
        list.setPadding(Ui.dp(this, 16), Ui.dp(this, 6), Ui.dp(this, 16), Ui.dp(this, 10));
        scroll.addView(list);
        root.addView(scroll);

        TextView add = Ui.button(this, p, getString(R.string.add_item), p.primary, p.onPrimary);
        LinearLayout.LayoutParams lp = Ui.lpMatchWrap();
        lp.setMargins(Ui.dp(this, 16), Ui.dp(this, 4), Ui.dp(this, 16), Ui.dp(this, 14));
        add.setLayoutParams(lp);
        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editItem(null);
            }
        });
        root.addView(add);
        return root;
    }

    private void refresh() {
        list.removeAllViews();
        List<Item> items = db.items();
        if (items.isEmpty()) {
            TextView empty = Ui.text(this, getString(R.string.empty_items_title), 15, p.textMuted);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, Ui.dp(this, 28), 0, 0);
            list.addView(empty);
            return;
        }
        for (Item item : items) {
            list.addView(itemRow(item));
        }
    }

    private View itemRow(final Item item) {
        LinearLayout row = Ui.row(this);
        row.setBackground(Ui.round(this, p.surface, 16));
        row.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        LinearLayout.LayoutParams lp = Ui.lpMatchWrap();
        lp.bottomMargin = Ui.dp(this, 8);
        row.setLayoutParams(lp);

        LinearLayout texts = Ui.column(this);
        texts.setLayoutParams(Ui.lpWeight(1));
        texts.addView(Ui.bold(this, item.name, 16, p.text));
        texts.addView(Ui.text(this, Money.withCurrency(item.price), 13, p.textMuted));
        row.addView(texts);

        TextView edit = Ui.bold(this, getString(R.string.edit), 13, p.primary);
        edit.setPadding(Ui.dp(this, 10), Ui.dp(this, 6), Ui.dp(this, 10), Ui.dp(this, 6));
        edit.setClickable(true);
        edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editItem(item);
            }
        });
        row.addView(edit);

        TextView delete = Ui.bold(this, getString(R.string.delete), 13, p.expense);
        delete.setPadding(Ui.dp(this, 10), Ui.dp(this, 6), Ui.dp(this, 10), Ui.dp(this, 6));
        delete.setClickable(true);
        delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDelete(item);
            }
        });
        row.addView(delete);
        return row;
    }

    private void editItem(final Item item) {
        LinearLayout box = Ui.column(this);
        int pad = Ui.dp(this, 20);
        box.setPadding(pad, Ui.dp(this, 10), pad, 0);

        final EditText name = new EditText(this);
        name.setHint(R.string.item_name);
        name.setHintTextColor(p.textMuted);
        name.setTextColor(p.text);
        name.setTextSize(17);
        name.setSingleLine(true);
        name.setBackground(Ui.roundStroke(this, 0x00000000, p.divider, 12, 1f));
        name.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        if (item != null) name.setText(item.name);
        box.addView(name);

        box.addView(Ui.spacer(this, 10));

        final EditText price = new EditText(this);
        price.setHint(R.string.item_price);
        price.setHintTextColor(p.textMuted);
        price.setTextColor(p.text);
        price.setTextSize(17);
        price.setSingleLine(true);
        price.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        price.setBackground(Ui.roundStroke(this, 0x00000000, p.divider, 12, 1f));
        price.setPadding(Ui.dp(this, 12), Ui.dp(this, 10), Ui.dp(this, 12), Ui.dp(this, 10));
        if (item != null) price.setText(ArabicText.digits(Money.format(item.price)));
        box.addView(price);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(item == null ? R.string.add_item : R.string.edit)
                .setView(box)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.show();
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String itemName = name.getText().toString().trim();
                if (itemName.isEmpty()) {
                    name.setError(getString(R.string.error_name));
                    return;
                }
                Long piastres = Money.parse(price.getText().toString());
                if (piastres == null || piastres <= 0) {
                    price.setError(getString(R.string.error_price));
                    return;
                }
                if (item == null) {
                    db.addItem(itemName, piastres, System.currentTimeMillis());
                } else {
                    db.updateItem(item.id, itemName, piastres);
                }
                dialog.dismiss();
                refresh();
                Toast.makeText(ItemsActivity.this, R.string.item_saved, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete(final Item item) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_item_title)
                .setMessage(getString(R.string.delete_item_body, item.name))
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        db.deleteItem(item.id);
                        refresh();
                        Toast.makeText(ItemsActivity.this, R.string.item_deleted, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}

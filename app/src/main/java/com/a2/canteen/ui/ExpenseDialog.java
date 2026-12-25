package com.a2.canteen.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.a2.canteen.R;
import com.a2.canteen.core.Money;
import com.a2.canteen.data.Db;

/** Amount + optional note. */
public final class ExpenseDialog {

    public interface Done {
        void onSaved(long amount);
    }

    private ExpenseDialog() {}

    public static void show(final Context c, Palette p, final Db db, final Done done) {
        final LinearLayout box = Ui.column(c);
        int pad = Ui.dp(c, 20);
        box.setPadding(pad, Ui.dp(c, 12), pad, 0);

        final EditText amount = new EditText(c);
        amount.setHint(R.string.expense_amount);
        amount.setHintTextColor(p.textMuted);
        amount.setTextColor(p.text);
        amount.setTextSize(18);
        amount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        amount.setBackground(Ui.roundStroke(c, 0x00000000, p.divider, 12, 1f));
        amount.setPadding(Ui.dp(c, 12), Ui.dp(c, 10), Ui.dp(c, 12), Ui.dp(c, 10));
        box.addView(amount);

        box.addView(Ui.spacer(c, 10));

        final EditText note = new EditText(c);
        note.setHint(R.string.expense_note);
        note.setHintTextColor(p.textMuted);
        note.setTextColor(p.text);
        note.setTextSize(16);
        note.setBackground(Ui.roundStroke(c, 0x00000000, p.divider, 12, 1f));
        note.setPadding(Ui.dp(c, 12), Ui.dp(c, 10), Ui.dp(c, 12), Ui.dp(c, 10));
        box.addView(note);

        final AlertDialog dialog = new AlertDialog.Builder(c)
                .setTitle(R.string.add_expense)
                .setView(box)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.show();
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Long piastres = Money.parse(amount.getText().toString());
                if (piastres == null || piastres <= 0) {
                    amount.setError(c.getString(R.string.error_amount));
                    return;
                }
                String text = note.getText().toString().trim();
                db.addExpense(piastres, text, System.currentTimeMillis());
                dialog.dismiss();
                done.onSaved(piastres);
            }
        });
        amount.requestFocus();
    }
}

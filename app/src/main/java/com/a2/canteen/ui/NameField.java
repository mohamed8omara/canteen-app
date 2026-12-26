package com.a2.canteen.ui;

import android.content.Context;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AutoCompleteTextView;
import android.widget.BaseAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import com.a2.canteen.R;
import com.a2.canteen.core.Item;
import com.a2.canteen.core.ItemNames;
import com.a2.canteen.core.Money;

import java.util.ArrayList;
import java.util.List;

/**
 * خانة اسم الصنف ومعاها قايمة منسدلة بالأصناف الموجودة.
 *
 * وانت بتكتب، الأصناف اللي اسمها قريب من اللي كتبته بتظهر تحتها. لو دوست
 * على واحد منهم الاسم بيتحط في الخانة وبيرجع لك الصنف نفسه، عشان الحفظ
 * يعدّل الصنف الموجود بدل ما يعمل صنف جديد بنفس الاسم.
 */
public final class NameField {

    public interface OnPick {
        void onPick(Item item);
    }

    private NameField() {}

    public static AutoCompleteTextView create(Context c, List<Item> items, final OnPick onPick) {
        final Input field = new Input(c);
        field.setHint("اسم الصنف");
        field.setHintTextColor(Ui.color(c, R.color.faint));
        field.setTextColor(Ui.color(c, R.color.ink));
        field.setTextSize(Ui.sp(15));
        field.setInputType(InputType.TYPE_CLASS_TEXT);
        field.setSingleLine(true);
        field.setBackground(Ui.round(c, R.color.field, 12));
        field.setPadding(Ui.dp(c, 12), Ui.dp(c, 10), Ui.dp(c, 12), Ui.dp(c, 10));
        field.setThreshold(1);
        final Adapter adapter = new Adapter(c, items == null ? new ArrayList<Item>() : items);
        field.setAdapter(adapter);
        field.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Item picked = adapter.picked(position);
                if (picked != null && onPick != null) onPick.onPick(picked);
            }
        });
        return field;
    }

    /** القايمة المنسدلة بتاخد نص العنصر المختار من هنا، فلازم نرجّع الاسم مش toString. */
    private static final class Input extends AutoCompleteTextView {
        Input(Context c) {
            super(c);
        }

        @Override
        protected CharSequence convertSelectionToString(Object selectedItem) {
            if (selectedItem instanceof Item) return ((Item) selectedItem).name;
            return super.convertSelectionToString(selectedItem);
        }
    }

    private static final class Adapter extends BaseAdapter implements Filterable {

        private final Context c;
        private final List<Item> all;
        private List<Item> shown;
        private final Filter filter = new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                List<Item> matches = ItemNames.suggest(all, constraint == null ? "" : constraint.toString());
                FilterResults results = new FilterResults();
                results.values = matches;
                results.count = matches.size();
                return results;
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void publishResults(CharSequence constraint, FilterResults results) {
                shown = results.values == null ? new ArrayList<Item>() : (List<Item>) results.values;
                notifyDataSetChanged();
            }
        };

        Adapter(Context c, List<Item> all) {
            this.c = c;
            this.all = all;
            this.shown = all;
        }

        Item picked(int position) {
            if (position < 0 || position >= shown.size()) return null;
            return shown.get(position);
        }

        @Override
        public int getCount() {
            return shown.size();
        }

        @Override
        public Item getItem(int position) {
            return shown.get(position);
        }

        @Override
        public long getItemId(int position) {
            return shown.get(position).id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            TextView v;
            if (convertView instanceof TextView) {
                v = (TextView) convertView;
            } else {
                v = Ui.t(c, "", 13.5f, R.color.ink, true);
                v.setSingleLine(true);
                v.setPadding(Ui.dp(c, 14), Ui.dp(c, 12), Ui.dp(c, 14), Ui.dp(c, 12));
                v.setBackgroundColor(Ui.color(c, R.color.surface));
            }
            Item it = getItem(position);
            v.setText(it.name + "  ·  " + Money.withCurrency(it.price));
            return v;
        }

        @Override
        public Filter getFilter() {
            return filter;
        }
    }
}

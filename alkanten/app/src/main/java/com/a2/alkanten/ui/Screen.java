package com.a2.alkanten.ui;

import android.view.View;

import com.a2.alkanten.MainActivity;
import com.a2.alkanten.data.Store;

/** شاشة جوه الهيكل: عنوان، جسم، وشريط تحت اختياري. */
public abstract class Screen {

    protected final MainActivity act;
    protected final Store store;

    public Screen(MainActivity act) {
        this.act = act;
        this.store = act.store;
    }

    public abstract String title();

    public String subtitle() {
        return "";
    }

    /** أيقونة نهاية الشريط (يمين العنوان). */
    public IconView.Kind rightIcon() {
        return null;
    }

    public void onRightIcon() {
    }

    /** سهم الرجوع على الشمال. */
    public boolean showBack() {
        return true;
    }

    /** زر الشمال: رجوع افتراضيًا. */
    public IconView.Kind leftIcon() {
        return showBack() ? IconView.Kind.BACK : null;
    }

    public void onLeftIcon() {
        act.pop();
    }

    public abstract View buildBody();

    /** شريط ثابت تحت الجسم، أو null. */
    public View bottomBar() {
        return null;
    }

    protected void refresh() {
        act.render();
    }
}

package com.a2.canteen.ui;

import android.view.View;

import com.a2.canteen.MainActivity;
import com.a2.canteen.data.Store;

/** One screen inside the shell: header text, body, optional bottom bar. */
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

    /** Text shown at the left end of the header, or null for none. */
    public String actionLabel() {
        return null;
    }

    public void onAction() {
    }

    public abstract View buildBody();

    /** Fixed bar above the navigation, or null. */
    public View bottomBar() {
        return null;
    }

    public int navIndex() {
        return 0;
    }

    protected void refresh() {
        act.render();
    }
}

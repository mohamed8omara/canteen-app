package com.a2.canteen;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.a2.canteen.core.Cart;
import com.a2.canteen.core.PurchaseLine;
import com.a2.canteen.data.Store;
import com.a2.canteen.ui.CustomersScreen;
import com.a2.canteen.ui.HomeScreen;
import com.a2.canteen.ui.ItemsScreen;
import com.a2.canteen.ui.ReportsScreen;
import com.a2.canteen.ui.SaleScreen;
import com.a2.canteen.ui.Screen;
import com.a2.canteen.ui.Ui;
import com.a2.canteen.data.Photos;
import com.a2.canteen.updater.PhotoProvider;
import com.a2.canteen.updater.Updater;

import java.io.File;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/** The shell: header, the current screen, an optional bottom bar, and the tabs. */
public final class MainActivity extends Activity {

    private static final String[] TABS = {"الرئيسية", "البيع", "الزباين", "الأصناف", "التقارير"};

    public Store store;

    // State that survives moving between tabs.
    public final Cart cart = new Cart();
    public long saleCustomerId = 0;
    public String saleCustomerName = "";
    public long purchaseSupplierId = 0;
    public String purchaseSupplierName = "";
    public final List<PurchaseLine> purchaseDraft = new ArrayList<>();
    /** صور الفاتورة اللي لسه بتتكتب. */
    public final List<String> purchasePhotoDraft = new ArrayList<>();
    /** صور البون اللي لسه بيتكتب. */
    public final List<String> voucherPhotoDraft = new ArrayList<>();

    private LinearLayout root;
    private LinearLayout headerBox;
    private FrameLayout content;
    private LinearLayout bottomBox;
    private LinearLayout navBar;

    private final Deque<Screen> stack = new ArrayDeque<>();

    public interface PhotoResult {
        void onPhoto(String path);
    }

    private static final int REQ_CAMERA = 1001;
    private static final int REQ_GALLERY = 1002;
    private static final int REQ_CAMERA_PERMISSION = 1003;

    private PhotoResult pendingPhoto;
    private File pendingCameraFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new Store(this);
        Ui.scale = store.getFloat(Store.KEY_FONT_SCALE, 1f);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.color(this, R.color.bg));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setFitsSystemWindows(true);

        headerBox = Ui.col(this);
        headerBox.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 4));

        content = new FrameLayout(this);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        content.setLayoutParams(cp);

        bottomBox = Ui.col(this);
        bottomBox.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 8));

        navBar = Ui.row(this);
        navBar.setBackgroundColor(Ui.color(this, R.color.surface));
        navBar.setPadding(Ui.dp(this, 6), Ui.dp(this, 7), Ui.dp(this, 6), Ui.dp(this, 8));

        root.addView(headerBox);
        root.addView(content);
        root.addView(bottomBox);
        root.addView(navBar);
        setContentView(root);

        open(new HomeScreen(this));
        Updater.checkOnOpen(this, store);
    }

    /** Switches to a tab root, clearing anything stacked on top. */
    public void open(Screen screen) {
        stack.clear();
        stack.push(screen);
        render();
    }

    public void push(Screen screen) {
        stack.push(screen);
        render();
    }

    @Override
    public void onBackPressed() {
        if (stack.size() > 1) {
            stack.pop();
            render();
            return;
        }
        super.onBackPressed();
    }


    // ------------------------------------------------------------------ photos

    public void addPhotoFromCamera(PhotoResult callback) {
        pendingPhoto = callback;
        if (Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQ_CAMERA_PERMISSION);
            return;
        }
        launchCamera();
    }

    private void launchCamera() {
        try {
            File file = Photos.newFile(this);
            pendingCameraFile = file;
            Uri uri = PhotoProvider.uriFor(file.getName());
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, uri);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(intent, REQ_CAMERA);
        } catch (Exception e) {
            android.widget.Toast.makeText(this, "مفيش كاميرا على الجهاز", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    public void addPhotoFromGallery(PhotoResult callback) {
        pendingPhoto = callback;
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            startActivityForResult(Intent.createChooser(intent, "اختار صورة الفاتورة"), REQ_GALLERY);
        } catch (Exception e) {
            android.widget.Toast.makeText(this, "مفيش تطبيق صور", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQ_CAMERA_PERMISSION) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                android.widget.Toast.makeText(this, "من غير إذن الكاميرا مش هينفع أصوّر — تقدر تختار من المعرض",
                        android.widget.Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_CAMERA) {
            String path = null;
            if (resultCode == RESULT_OK && pendingCameraFile != null) {
                path = Photos.shrinkInPlace(this, pendingCameraFile);
            } else if (pendingCameraFile != null) {
                Photos.delete(pendingCameraFile.getAbsolutePath());
            }
            pendingCameraFile = null;
            deliverPhoto(path);
        } else if (requestCode == REQ_GALLERY) {
            String path = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                path = Photos.saveFromUri(this, data.getData());
            }
            deliverPhoto(path);
        }
    }

    private void deliverPhoto(String path) {
        PhotoResult callback = pendingPhoto;
        pendingPhoto = null;
        if (path == null) {
            android.widget.Toast.makeText(this, "الصورة ما اتحفظتش", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        if (callback != null) callback.onPhoto(path);
        render();
    }

    public void reloadFontScale() {
        Ui.scale = store.getFloat(Store.KEY_FONT_SCALE, 1f);
        render();
    }

    public void render() {
        Screen screen = stack.peek();
        if (screen == null) return;

        headerBox.removeAllViews();
        headerBox.addView(buildHeader(screen));

        content.removeAllViews();
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        View body = screen.buildBody();
        if (body != null) {
            body.setPadding(Ui.dp(this, 16), Ui.dp(this, 2), Ui.dp(this, 16), Ui.dp(this, 10));
            scroll.addView(body, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        content.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        bottomBox.removeAllViews();
        View bar = screen.bottomBar();
        if (bar != null) bottomBox.addView(bar);

        buildNav(screen.navIndex());
    }

    private View buildHeader(final Screen screen) {
        LinearLayout row = Ui.row(this);
        LinearLayout titles = Ui.col(this);
        TextView title = Ui.t(this, screen.title(), 17, R.color.ink, true);
        titles.addView(title);
        String sub = screen.subtitle();
        if (sub != null && !sub.isEmpty()) {
            titles.addView(Ui.t(this, sub, 11, R.color.muted, false));
        }
        row.addView(titles);
        row.addView(Ui.spacer(this));
        final String action = screen.actionLabel();
        if (action != null) {
            row.addView(Ui.action(this, action, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    screen.onAction();
                }
            }));
        }
        return row;
    }

    private void buildNav(int selected) {
        navBar.removeAllViews();
        for (int i = 0; i < TABS.length; i++) {
            final int index = i;
            TextView tab = Ui.t(this, TABS[i], 10.5f, selected == i ? R.color.surface : R.color.muted, true);
            tab.setGravity(android.view.Gravity.CENTER);
            tab.setPadding(Ui.dp(this, 2), Ui.dp(this, 7), Ui.dp(this, 2), Ui.dp(this, 7));
            if (selected == i) {
                tab.setBackground(Ui.round(this, R.color.green, 12));
            }
            tab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    open(tabFor(index));
                }
            });
            Ui.weighted(navBar, tab, 1f);
        }
    }

    private Screen tabFor(int index) {
        switch (index) {
            case 1:
                return new SaleScreen(this);
            case 2:
                return new CustomersScreen(this);
            case 3:
                return new ItemsScreen(this);
            case 4:
                return new ReportsScreen(this);
            default:
                return new HomeScreen(this);
        }
    }
}

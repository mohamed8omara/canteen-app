package com.a2.alkanten;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.a2.alkanten.core.Cart;
import com.a2.alkanten.core.PurchaseLine;
import com.a2.alkanten.data.Photos;
import com.a2.alkanten.data.Store;
import com.a2.alkanten.ui.HomeScreen;
import com.a2.alkanten.ui.IconView;
import com.a2.alkanten.ui.Screen;
import com.a2.alkanten.ui.Ui;
import com.a2.alkanten.updater.PhotoProvider;
import com.a2.alkanten.updater.Updater;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** الهيكل: شريط أزرق فوق، الشاشة الحالية في النص، وشريط تحت اختياري. */
public final class MainActivity extends Activity {

    public Store store;

    public final Cart cart = new Cart();
    public long saleCustomerId = 0;
    public String saleCustomerName = "";
    public long purchaseSupplierId = 0;
    public long purchaseDate = 0;
    public long purchasePaid = -1;
    public String purchaseMethod = "cash";
    public String purchaseInvoiceNo = "";
    public String purchaseSupplierName = "";
    public final List<PurchaseLine> purchaseDraft = new ArrayList<>();
    public final List<String> purchasePhotoDraft = new ArrayList<>();
    public final List<String> voucherPhotoDraft = new ArrayList<>();

    private LinearLayout root;
    private LinearLayout appBar;
    private FrameLayout content;
    private LinearLayout bottomBox;

    private final Deque<Screen> stack = new ArrayDeque<>();
    private long lastBackPress = 0;

    public interface PhotoResult {
        void onPhoto(String path);
    }

    public interface FileResult {
        void onFile(Uri uri);
    }

    private static final int REQ_CAMERA = 1001;
    private static final int REQ_GALLERY = 1002;
    private static final int REQ_CAMERA_PERMISSION = 1003;
    private static final int REQ_OPEN_FILE = 1004;
    private static final int REQ_SAVE_FILE = 1005;

    private PhotoResult pendingPhoto;
    private File pendingCameraFile;
    private FileResult pendingFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new Store(this);
        Ui.scale = store.getFloat(Store.KEY_FONT_SCALE, 1f);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.color(this, R.color.bg));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        appBar = Ui.row(this);
        appBar.setBackgroundColor(Ui.color(this, R.color.primary));
        appBar.setPadding(Ui.dp(this, 6), Ui.dp(this, 4), Ui.dp(this, 6), Ui.dp(this, 4));

        content = new FrameLayout(this);
        content.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        bottomBox = Ui.col(this);
        bottomBox.setBackgroundColor(Ui.color(this, R.color.bg));
        bottomBox.setPadding(Ui.dp(this, 14), Ui.dp(this, 8), Ui.dp(this, 14), Ui.dp(this, 10));

        root.addView(appBar);
        root.addView(content);
        root.addView(bottomBox);
        setContentView(root);

        open(new HomeScreen(this));
        Updater.checkOnOpen(this, store);
    }

    private int statusBarHeight() {
        int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id > 0 ? getResources().getDimensionPixelSize(id) : Ui.dp(this, 24);
    }

    public void open(Screen screen) {
        stack.clear();
        stack.push(screen);
        render();
    }

    public void push(Screen screen) {
        stack.push(screen);
        render();
    }

    /** يرجع شاشة لورا. لو إحنا في الرئيسية مبيعملش حاجة. */
    public void pop() {
        if (stack.size() > 1) {
            stack.pop();
            render();
        }
    }

    /** يستبدل الشاشة الحالية من غير ما يزوّد في الاستاك (تبويبات جوه نفس الشاشة). */
    public void replace(Screen screen) {
        if (!stack.isEmpty()) stack.pop();
        stack.push(screen);
        render();
    }

    /** أول رجوع من الرئيسية بينبّه، والتاني بيقفل. */
    @Override
    public void onBackPressed() {
        if (stack.size() > 1) {
            stack.pop();
            render();
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastBackPress < 2000) {
            super.onBackPressed();
            return;
        }
        lastBackPress = now;
        toast("دوس رجوع تاني عشان تقفل التطبيق");
    }

    public void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    public void shareText(String subject, String body) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT, subject);
        i.putExtra(Intent.EXTRA_TEXT, body);
        startActivity(Intent.createChooser(i, "مشاركة التقرير"));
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
            Toast.makeText(this, "مفيش كاميرا على الجهاز", Toast.LENGTH_SHORT).show();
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
            Toast.makeText(this, "مفيش تطبيق صور", Toast.LENGTH_SHORT).show();
        }
    }

    public void openFile(String mime, FileResult callback) {
        pendingFile = callback;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(mime == null ? "*/*" : mime);
        try {
            startActivityForResult(intent, REQ_OPEN_FILE);
        } catch (Exception e) {
            Toast.makeText(this, "مفيش تطبيق ملفات", Toast.LENGTH_SHORT).show();
        }
    }

    public void saveFile(String suggestedName, String mime, FileResult callback) {
        pendingFile = callback;
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(mime == null ? "application/octet-stream" : mime);
        intent.putExtra(Intent.EXTRA_TITLE, suggestedName);
        try {
            startActivityForResult(intent, REQ_SAVE_FILE);
        } catch (Exception e) {
            Toast.makeText(this, "مفيش تطبيق ملفات", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQ_CAMERA_PERMISSION) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                Toast.makeText(this, "من غير إذن الكاميرا مش هينفع أصوّر — تقدر تختار من المعرض",
                        Toast.LENGTH_LONG).show();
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
        } else if (requestCode == REQ_OPEN_FILE || requestCode == REQ_SAVE_FILE) {
            FileResult callback = pendingFile;
            pendingFile = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null && callback != null) {
                callback.onFile(data.getData());
            }
        }
    }

    private void deliverPhoto(String path) {
        PhotoResult callback = pendingPhoto;
        pendingPhoto = null;
        if (callback != null) {
            // null يعني المستخدم لغى التصوير — الشاشة اللي طلبت الصورة تقرر.
            callback.onPhoto(path);
        } else if (path == null) {
            Toast.makeText(this, "الصورة ما اتحفظتش", Toast.LENGTH_SHORT).show();
        }
        render();
    }

    public void reloadFontScale() {
        Ui.scale = store.getFloat(Store.KEY_FONT_SCALE, 1f);
        render();
    }

    // ------------------------------------------------------------------ render

    public void render() {
        Screen screen = stack.peek();
        if (screen == null) return;

        appBar.removeAllViews();
        buildAppBar(screen);

        content.removeAllViews();
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        View body = screen.buildBody();
        if (body != null) {
            body.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
            scroll.addView(body, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        content.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        bottomBox.removeAllViews();
        View bar = screen.bottomBar();
        bottomBox.setVisibility(bar == null ? View.GONE : View.VISIBLE);
        if (bar != null) bottomBox.addView(bar);

        fillWidth(root);
    }

    /**
     * كل عنصر جوه LinearLayout رأسي وعرضه WRAP_CONTENT بياخد عرض الشاشة.
     * من غير كده الصفوف بتتزنق على جنب والنص بيتقطع حرف حرف.
     */
    private void fillWidth(View v) {
        if (!(v instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) v;
        boolean vertical = group instanceof LinearLayout
                && ((LinearLayout) group).getOrientation() == LinearLayout.VERTICAL;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (vertical) {
                ViewGroup.LayoutParams lp = child.getLayoutParams();
                if (lp instanceof LinearLayout.LayoutParams) {
                    LinearLayout.LayoutParams llp = (LinearLayout.LayoutParams) lp;
                    if (llp.weight == 0f && llp.width == ViewGroup.LayoutParams.WRAP_CONTENT) {
                        llp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                        child.setLayoutParams(llp);
                    }
                }
            }
            fillWidth(child);
        }
    }

    private void buildAppBar(final Screen screen) {
        IconView.Kind right = screen.rightIcon();
        if (right != null) {
            appBar.addView(iconButton(right, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    screen.onRightIcon();
                }
            }));
        } else {
            appBar.addView(Ui.gap(this, 44));
        }

        LinearLayout titles = Ui.col(this);
        titles.setGravity(Gravity.CENTER);
        TextView title = Ui.white(this, screen.title(), 18, true);
        title.setGravity(Gravity.CENTER);
        titles.addView(title);
        String sub = screen.subtitle();
        if (sub != null && !sub.isEmpty()) {
            TextView s = Ui.white(this, sub, 11, false);
            s.setAlpha(0.85f);
            s.setGravity(Gravity.CENTER);
            titles.addView(s);
        }
        Ui.weighted(appBar, titles, 1f);

        IconView.Kind left = screen.leftIcon();
        if (left != null) {
            appBar.addView(iconButton(left, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    screen.onLeftIcon();
                }
            }));
        } else {
            appBar.addView(Ui.gap(this, 44));
        }
    }

    private View iconButton(IconView.Kind kind, View.OnClickListener listener) {
        FrameLayout holder = new FrameLayout(this);
        holder.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 44), Ui.dp(this, 44)));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.dp(this, 24), Ui.dp(this, 24));
        lp.gravity = Gravity.CENTER;
        holder.addView(IconView.of(this, kind, Color.WHITE, 24), lp);
        holder.setOnClickListener(listener);
        return holder;
    }
}

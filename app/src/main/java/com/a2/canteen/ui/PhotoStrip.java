package com.a2.canteen.ui;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.a2.canteen.MainActivity;
import com.a2.canteen.R;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.data.Photos;

import java.util.List;

/** صور فاتورة الشراء أو البون: مصغّرات، معاينة، حذف، وكاميرا/معرض. */
public final class PhotoStrip {

    private PhotoStrip() {}

    /**
     * بترسم الصور وزرارين الكاميرا والمعرض جوه الحاوية، وبتعيد رسم نفسها
     * لما صورة تتضاف أو تتشال.
     */
    public static void mount(final MainActivity act, final LinearLayout host, final List<String> paths,
                             final boolean editable, final Runnable onChange) {
        host.removeAllViews();
        host.addView(header(act, paths.size()));

        if (!paths.isEmpty()) {
            HorizontalScrollView scroll = new HorizontalScrollView(act);
            scroll.setHorizontalScrollBarEnabled(false);
            LinearLayout row = Ui.row(act);
            for (final String path : paths) {
                View thumb = thumbnail(act, path);
                thumb.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        preview(act, path);
                    }
                });
                if (editable) {
                    thumb.setOnLongClickListener(new View.OnLongClickListener() {
                        @Override
                        public boolean onLongClick(View v) {
                            Dialogs.confirm(act, "تمسح الصورة؟", "الصورة هتتشال خلاص.", "امسح",
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            Photos.delete(path);
                                            paths.remove(path);
                                            mount(act, host, paths, true, onChange);
                                            if (onChange != null) onChange.run();
                                        }
                                    });
                            return true;
                        }
                    });
                }
                row.addView(thumb);
                row.addView(Ui.gap(act, 8));
            }
            scroll.addView(row);
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sp.bottomMargin = Ui.dp(act, 9);
            scroll.setLayoutParams(sp);
            host.addView(scroll);
        }

        if (!editable) return;

        LinearLayout buttons = Ui.row(act);
        TextView camera = Ui.button(act, "صوّر", false);
        TextView gallery = Ui.button(act, "من المعرض", false);
        camera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.addPhotoFromCamera(new MainActivity.PhotoResult() {
                    @Override
                    public void onPhoto(String path) {
                        paths.add(path);
                        mount(act, host, paths, true, onChange);
                        if (onChange != null) onChange.run();
                    }
                });
            }
        });
        gallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.addPhotoFromGallery(new MainActivity.PhotoResult() {
                    @Override
                    public void onPhoto(String path) {
                        paths.add(path);
                        mount(act, host, paths, true, onChange);
                        if (onChange != null) onChange.run();
                    }
                });
            }
        });
        Ui.weighted(buttons, camera, 1f);
        buttons.addView(Ui.gap(act, 10));
        Ui.weighted(buttons, gallery, 1f);
        host.addView(buttons);
    }

    /** صور محفوظة: تتشاهد بس. */
    public static View saved(final MainActivity act, final List<String> paths) {
        LinearLayout box = Ui.col(act);
        if (paths.isEmpty()) return box;
        box.addView(header(act, paths.size()));
        HorizontalScrollView scroll = new HorizontalScrollView(act);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = Ui.row(act);
        for (final String path : paths) {
            View thumb = thumbnail(act, path);
            thumb.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    preview(act, path);
                }
            });
            row.addView(thumb);
            row.addView(Ui.gap(act, 8));
        }
        scroll.addView(row);
        box.addView(scroll);
        return box;
    }

    private static View header(MainActivity act, int count) {
        LinearLayout row = Ui.row(act);
        row.addView(Ui.t(act, "الصور", 12.5f, R.color.ink, true));
        row.addView(Ui.spacer(act));
        if (count > 0) {
            row.addView(Ui.pill(act, ArabicText.digits(count) + " صورة", false));
        } else {
            row.addView(Ui.pill(act, "مطلوبة", true));
        }
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.bottomMargin = Ui.dp(act, 8);
        row.setLayoutParams(p);
        return row;
    }

    private static View thumbnail(MainActivity act, String path) {
        ImageView image = new ImageView(act);
        Bitmap bitmap = Photos.load(path, 240);
        if (bitmap != null) image.setImageBitmap(bitmap);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(Ui.round(act, R.color.field, 12));
        image.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 84), Ui.dp(act, 84)));
        image.setClickable(true);
        return image;
    }

    public static void preview(MainActivity act, String path) {
        ImageView image = new ImageView(act);
        Bitmap bitmap = Photos.load(path, 1600);
        if (bitmap != null) image.setImageBitmap(bitmap);
        image.setAdjustViewBounds(true);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        TextView hint = Ui.t(act, "دوس برّه الصورة عشان تقفل", 10, R.color.faint, false);
        hint.setGravity(Gravity.CENTER);
        LinearLayout box = Ui.col(act);
        box.addView(image);
        box.addView(hint);
        new AlertDialog.Builder(act).setView(box).setPositiveButton("تمام", null).show();
    }
}

package com.a2.alkanten.data;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Build;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/** Invoice photos live in the app's own folder, compressed to a sane size. */
public final class Photos {

    /** Longest side kept; bigger originals are scaled down before saving. */
    private static final int MAX_SIDE = 1600;
    private static final int JPEG_QUALITY = 80;

    private Photos() {}

    public static File dir(Context context) {
        File d = new File(context.getExternalFilesDir(null), "photos");
        if (!d.exists()) {
            //noinspection ResultOfMethodCallIgnored
            d.mkdirs();
        }
        return d;
    }

    public static File newFile(Context context) {
        return new File(dir(context), "inv_" + System.currentTimeMillis() + ".jpg");
    }

    /** Copies a picked image into the app folder, scaled and compressed. */
    public static String saveFromUri(Context context, Uri uri) {
        try {
            InputStream in = context.getContentResolver().openInputStream(uri);
            if (in == null) return null;
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(in, null, bounds);
            in.close();

            int sample = 1;
            int longest = Math.max(bounds.outWidth, bounds.outHeight);
            while (longest / sample > MAX_SIDE * 2) sample *= 2;

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            in = context.getContentResolver().openInputStream(uri);
            if (in == null) return null;
            Bitmap bitmap = BitmapFactory.decodeStream(in, null, opts);
            in.close();
            if (bitmap == null) return null;
            return saveBitmap(context, bitmap, 0);
        } catch (Exception e) {
            return null;
        }
    }

    /** Re-compresses a photo the camera already wrote to our folder. */
    public static String shrinkInPlace(Context context, File file) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            int sample = 1;
            int longest = Math.max(bounds.outWidth, bounds.outHeight);
            while (longest / sample > MAX_SIDE * 2) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
            if (bitmap == null) return file.getAbsolutePath();
            String saved = saveBitmap(context, bitmap, rotation(file.getAbsolutePath()));
            if (saved != null && !saved.equals(file.getAbsolutePath())) {
                //noinspection ResultOfMethodCallIgnored
                file.delete();
            }
            return saved == null ? file.getAbsolutePath() : saved;
        } catch (Exception e) {
            return file.getAbsolutePath();
        }
    }

    private static String saveBitmap(Context context, Bitmap bitmap, int rotate) {
        try {
            int w = bitmap.getWidth();
            int h = bitmap.getHeight();
            float scale = 1f;
            if (Math.max(w, h) > MAX_SIDE) {
                scale = MAX_SIDE / (float) Math.max(w, h);
            }
            Bitmap out = bitmap;
            if (scale < 1f || rotate != 0) {
                Matrix m = new Matrix();
                m.postScale(scale, scale);
                m.postRotate(rotate);
                out = Bitmap.createBitmap(bitmap, 0, 0, w, h, m, true);
            }
            File target = newFile(context);
            FileOutputStream os = new FileOutputStream(target);
            out.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, os);
            os.flush();
            os.close();
            if (out != bitmap) out.recycle();
            return target.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    public static Bitmap load(String path, int maxPx) {
        if (path == null) return null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, bounds);
            int sample = 1;
            int longest = Math.max(bounds.outWidth, bounds.outHeight);
            while (longest / sample > Math.max(1, maxPx) * 2) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            return BitmapFactory.decodeFile(path, opts);
        } catch (Exception e) {
            return null;
        }
    }

    public static void delete(String path) {
        if (path == null) return;
        File f = new File(path);
        if (f.exists()) {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
    }

    /** Rotation the camera app recorded, when the phone reports one. */
    private static int rotation(String path) {
        if (Build.VERSION.SDK_INT < 24) return 0;
        try {
            android.media.ExifInterface exif = new android.media.ExifInterface(path);
            int o = exif.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,
                    android.media.ExifInterface.ORIENTATION_NORMAL);
            if (o == android.media.ExifInterface.ORIENTATION_ROTATE_90) return 90;
            if (o == android.media.ExifInterface.ORIENTATION_ROTATE_180) return 180;
            if (o == android.media.ExifInterface.ORIENTATION_ROTATE_270) return 270;
        } catch (Throwable ignored) {
            // no exif, no rotation
        }
        return 0;
    }
}

package com.a2.alkanten.updater;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.a2.alkanten.BuildInfo;
import com.a2.alkanten.R;
import com.a2.alkanten.core.ArabicText;
import com.a2.alkanten.core.ReleaseJson;
import com.a2.alkanten.core.Version;
import com.a2.alkanten.data.Store;
import com.a2.alkanten.ui.Ui;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;

/** Checks GitHub for a newer release, downloads it, and hands it to the installer. */
public final class Updater {

    private static final String API = "https://api.github.com/repos/" + BuildInfo.REPO + "/releases?per_page=20";
    private static final long DAY = 24L * 60 * 60 * 1000;

    private Updater() {}

    public static void checkOnOpen(final Activity act, Store store) {
        long last = store.getLong(Store.KEY_LAST_UPDATE_CHECK, 0);
        if (System.currentTimeMillis() - last < DAY) return;
        store.setLong(Store.KEY_LAST_UPDATE_CHECK, System.currentTimeMillis());
        check(act, false);
    }

    public static void checkNow(final Activity act) {
        check(act, true);
    }

    private static void check(final Activity act, final boolean manual) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                ReleaseJson.Release release = null;
                String error = null;
                try {
                    release = fetch();
                } catch (Exception e) {
                    error = e.getMessage();
                }
                final ReleaseJson.Release found = release;
                final String failure = error;
                act.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (found == null || !Version.isNewer(found.tag, BuildInfo.VERSION_NAME)) {
                            if (manual) {
                                Toast.makeText(act, failure == null
                                                ? "التطبيق محدّث على آخر نسخة"
                                                : "مش قادر أوصل للتحديث دلوقتي",
                                        Toast.LENGTH_SHORT).show();
                            }
                            return;
                        }
                        offer(act, found);
                    }
                });
            }
        }).start();
    }

    private static ReleaseJson.Release fetch() throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(API).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(15000);
        c.setRequestProperty("Accept", "application/vnd.github+json");
        c.setRequestProperty("User-Agent", "canteen-app");
        try {
            int code = c.getResponseCode();
            if (code != 200) return null;
            InputStream in = c.getInputStream();
            StringBuilder sb = new StringBuilder();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) sb.append(new String(buf, 0, n, "UTF-8"));
            in.close();
            return ReleaseJson.parseList(sb.toString(), "alkanten-");
        } finally {
            c.disconnect();
        }
    }

    private static void offer(final Activity act, final ReleaseJson.Release release) {
        String version = ArabicText.digits(Version.normalize(release.tag));
        String notes = release.notes == null || release.notes.trim().isEmpty()
                ? "تحديث جديد من غير ملاحظات." : release.notes.trim();
        new AlertDialog.Builder(act)
                .setTitle("تحديث جديد " + version)
                .setMessage(notes)
                .setPositiveButton("نزّل التحديث", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        if (!release.hasApk()) {
                            Toast.makeText(act, "النسخة دي ملهاش ملف APK", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        download(act, release);
                    }
                })
                .setNegativeButton("بعدين", null)
                .show();
    }

    private static void download(final Activity act, final ReleaseJson.Release release) {
        final ProgressRing ring = new ProgressRing(act);
        LinearLayout card = Ui.col(act);
        card.setBackground(Ui.round(act, R.color.surface, 18));
        card.setPadding(Ui.dp(act, 18), Ui.dp(act, 16), Ui.dp(act, 18), Ui.dp(act, 16));
        TextView status = Ui.t(act, "بنزّل التحديث…", 12, R.color.muted, true);
        status.setGravity(Gravity.CENTER);
        ring.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 132), Ui.dp(act, 132)));
        card.addView(ring);
        card.addView(status);

        final Dialog dialog = new Dialog(act);
        dialog.setContentView(card);
        dialog.setCancelable(false);
        dialog.show();

        new Thread(new Runnable() {
            @Override
            public void run() {
                File apk = null;
                String error = null;
                try {
                    apk = downloadApk(act, release, ring);
                    if (apk == null) {
                        error = "مش قادر أنزّل الملف";
                    } else if (!signatureMatches(act, apk)) {
                        // A different signing key would break updating over 1.0.0.
                        //noinspection ResultOfMethodCallIgnored
                        apk.delete();
                        apk = null;
                        error = "ملف التحديث مش موقّع بنفس مفتاح التطبيق، فمش هينفع يتركب فوقه.";
                    } else {
                        copyToDownloads(act, apk);
                    }
                } catch (Exception e) {
                    error = e.getMessage();
                }
                final File file = apk;
                final String failure = error;
                act.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        dialog.dismiss();
                        if (file == null) {
                            new AlertDialog.Builder(act)
                                    .setTitle("التحديث ما نزلش")
                                    .setMessage(failure == null ? "حاول تاني بعدين." : failure)
                                    .setPositiveButton("تمام", null)
                                    .show();
                            return;
                        }
                        install(act, file);
                    }
                });
            }
        }).start();
    }

    private static File downloadApk(Activity act, ReleaseJson.Release release, final ProgressRing ring)
            throws IOException {
        File dir = ApkProvider.dir(act);
        if (!dir.exists() && !dir.mkdirs()) return null;
        String version = Version.normalize(release.tag);
        String name = "canteen-" + version + ".apk";
        File out = new File(dir, name);

        HttpURLConnection c = (HttpURLConnection) new URL(release.apkUrl).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setRequestProperty("User-Agent", "canteen-app");
        try {
            if (c.getResponseCode() != 200) return null;
            long total = c.getContentLength();
            InputStream in = c.getInputStream();
            OutputStream os = new FileOutputStream(out);
            byte[] buf = new byte[16384];
            long done = 0;
            int n;
            int lastShown = -1;
            while ((n = in.read(buf)) > 0) {
                os.write(buf, 0, n);
                done += n;
                if (total > 0) {
                    final int pct = (int) (done * 100 / total);
                    if (pct != lastShown) {
                        lastShown = pct;
                        ring.post(new Runnable() {
                            @Override
                            public void run() {
                                ring.setProgress(pct);
                            }
                        });
                    }
                }
            }
            os.flush();
            os.close();
            in.close();
            ring.post(new Runnable() {
                @Override
                public void run() {
                    ring.setProgress(100);
                }
            });
            return out;
        } finally {
            c.disconnect();
        }
    }

    private static boolean signatureMatches(Activity act, File apk) {
        try {
            PackageManager pm = act.getPackageManager();
            PackageInfo info;
            byte[] cert;
            if (Build.VERSION.SDK_INT >= 28) {
                info = pm.getPackageArchiveInfo(apk.getAbsolutePath(),
                        PackageManager.GET_SIGNING_CERTIFICATES);
                if (info == null || info.signingInfo == null) return false;
                cert = info.signingInfo.getApkContentsSigners()[0].toByteArray();
            } else {
                info = pm.getPackageArchiveInfo(apk.getAbsolutePath(), PackageManager.GET_SIGNATURES);
                if (info == null || info.signatures == null || info.signatures.length == 0) return false;
                cert = info.signatures[0].toByteArray();
            }
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(cert);
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString().equalsIgnoreCase(BuildInfo.SIGNING_SHA256);
        } catch (Exception e) {
            return false;
        }
    }

    private static void copyToDownloads(Activity act, File apk) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues v = new ContentValues();
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, apk.getName());
                v.put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.android.package-archive");
                v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = act.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (uri == null) return;
                OutputStream os = act.getContentResolver().openOutputStream(uri);
                if (os == null) return;
                InputStream in = new java.io.FileInputStream(apk);
                byte[] buf = new byte[16384];
                int n;
                while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
                os.close();
                in.close();
            }
        } catch (Exception ignored) {
            // The install still works from the app's own copy.
        }
    }

    private static void install(Activity act, File apk) {
        if (Build.VERSION.SDK_INT >= 26 && !act.getPackageManager().canRequestPackageInstalls()) {
            Toast.makeText(act, "اسمح للتطبيق إنه يثبّت تحديثات، وبعدين جرّب تاني",
                    Toast.LENGTH_LONG).show();
            try {
                Intent settings = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + act.getPackageName()));
                act.startActivity(settings);
            } catch (Exception ignored) {
                // Some phones have no such screen; the toast still explains it.
            }
            return;
        }
        Uri uri = ApkProvider.uriFor(apk.getName());
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(uri, "application/vnd.android.package-archive");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            act.startActivity(i);
        } catch (Exception e) {
            Toast.makeText(act, "مفيش مثبّت على الجهاز", Toast.LENGTH_SHORT).show();
        }
    }
}

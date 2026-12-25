package com.a2.canteen.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.a2.canteen.BuildInfo;
import com.a2.canteen.R;
import com.a2.canteen.core.ArabicText;
import com.a2.canteen.core.ReleaseJson;
import com.a2.canteen.core.Version;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;

/** Checks the GitHub releases page once a day, then downloads and installs. */
public final class UpdateManager {

    private static final String API_URL = "https://api.github.com/repos/" + BuildInfo.REPO + "/releases/latest";
    private static final String PREFS = "updater";
    private static final String LAST_CHECK = "last_check";
    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    private UpdateManager() {}

    public static void autoCheck(Activity activity) {
        SharedPreferences sp = activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE);
        long last = sp.getLong(LAST_CHECK, 0);
        if (System.currentTimeMillis() - last < DAY_MS) return;
        sp.edit().putLong(LAST_CHECK, System.currentTimeMillis()).apply();
        run(activity, false);
    }

    public static void check(Activity activity, boolean manual) {
        run(activity, manual);
    }

    private static void run(final Activity activity, final boolean manual) {
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        new Thread(new Runnable() {
            @Override
            public void run() {
                String json = null;
                try {
                    json = get(API_URL);
                } catch (IOException e) {
                    json = null;
                }
                final ReleaseJson.Release release = json == null ? null : ReleaseJson.parse(json);
                final Activity a = ref.get();
                if (a == null) return;
                a.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (release == null) {
                            if (manual) {
                                Toast.makeText(a, R.string.check_failed, Toast.LENGTH_SHORT).show();
                            }
                            return;
                        }
                        if (!Version.isNewer(release.tag, BuildInfo.VERSION_NAME)) {
                            if (manual) Toast.makeText(a, R.string.up_to_date, Toast.LENGTH_SHORT).show();
                            return;
                        }
                        showDialog(a, release);
                    }
                });
            }
        }).start();
    }

    private static void showDialog(final Activity a, final ReleaseJson.Release release) {
        String notes = release.notes == null ? "" : release.notes.trim();
        if (notes.isEmpty()) notes = a.getString(R.string.update_notes_empty);
        new AlertDialog.Builder(a)
                .setTitle(a.getString(R.string.update_available, ArabicText.digits(Version.normalize(release.tag))))
                .setMessage(notes)
                .setPositiveButton(R.string.update_now, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (release.hasApk()) downloadAndInstall(a, release);
                        else openReleasePage(a, release);
                    }
                })
                .setNegativeButton(R.string.later, null)
                .show();
    }

    private static void openReleasePage(Activity a, ReleaseJson.Release release) {
        if (release.htmlUrl == null) return;
        try {
            a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(release.htmlUrl)));
        } catch (Exception ignored) {
            Toast.makeText(a, R.string.update_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private static void downloadAndInstall(final Activity a, final ReleaseJson.Release release) {
        final TextView status = new TextView(a);
        int pad = Ui.dp(a, 22);
        status.setPadding(pad, pad, pad, pad);
        status.setTextSize(15);
        status.setText(a.getString(R.string.downloading, ArabicText.digits(0)));
        final AlertDialog dialog = new AlertDialog.Builder(a)
                .setTitle(R.string.whats_new)
                .setView(status)
                .setCancelable(false)
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.show();

        final WeakReference<Activity> ref = new WeakReference<>(a);
        new Thread(new Runnable() {
            @Override
            public void run() {
                File apk = null;
                String error = null;
                try {
                    apk = download(ref, release, status);
                } catch (IOException e) {
                    error = e.getMessage();
                }
                final File file = apk;
                final Activity activity = ref.get();
                if (activity == null) return;
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        dialog.dismiss();
                        if (file == null) {
                            Toast.makeText(activity, R.string.update_failed, Toast.LENGTH_LONG).show();
                            return;
                        }
                        copyToPublicDownloads(activity, file);
                        install(activity, file);
                    }
                });
            }
        }).start();
    }

    private static File download(WeakReference<Activity> ref, ReleaseJson.Release release, final TextView status)
            throws IOException {
        Activity a = ref.get();
        if (a == null) throw new IOException("no activity");
        File dir = ApkProvider.updatesDir(a);
        File[] old = dir.listFiles();
        if (old != null) {
            for (File f : old) f.delete();
        }
        File target = new File(dir, "canteen-" + Version.normalize(release.tag) + ".apk");

        HttpURLConnection c = (HttpURLConnection) new URL(release.apkUrl).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setInstanceFollowRedirects(true);
        c.setRequestProperty("User-Agent", "canteen-app");
        try {
            int code = c.getResponseCode();
            if (code != 200) throw new IOException("HTTP " + code);
            int length = c.getContentLength();
            InputStream in = c.getInputStream();
            OutputStream out = new FileOutputStream(target);
            byte[] buffer = new byte[16384];
            long done = 0;
            int read;
            int lastPercent = -1;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
                done += read;
                if (length > 0) {
                    final int percent = (int) (done * 100 / length);
                    if (percent != lastPercent) {
                        lastPercent = percent;
                        final Activity activity = ref.get();
                        if (activity != null) {
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    status.setText(activity.getString(R.string.downloading, ArabicText.digits(percent)));
                                }
                            });
                        }
                    }
                }
            }
            out.close();
            in.close();
        } finally {
            c.disconnect();
        }
        if (target.length() < 1024) {
            target.delete();
            throw new IOException("short file");
        }
        return target;
    }

    /** His other apps drop the APK in Downloads, so this one does too where Android allows it. */
    private static void copyToPublicDownloads(Activity a, File apk) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return;
        try {
            ContentValues v = new ContentValues();
            v.put(MediaStore.MediaColumns.DISPLAY_NAME, apk.getName());
            v.put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.android.package-archive");
            v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = a.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            if (uri == null) return;
            OutputStream out = a.getContentResolver().openOutputStream(uri);
            if (out == null) return;
            InputStream in = new FileInputStream(apk);
            byte[] buffer = new byte[16384];
            int read;
            while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
            in.close();
            out.close();
        } catch (Exception ignored) {
            // the app-private copy is still there for the installer
        }
    }

    private static void install(Activity a, File apk) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !a.getPackageManager().canRequestPackageInstalls()) {
            Toast.makeText(a, R.string.install_permission, Toast.LENGTH_LONG).show();
            try {
                a.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + a.getPackageName())));
            } catch (Exception ignored) {
                // nothing else to offer
            }
            return;
        }
        Uri uri = ApkProvider.uriFor(apk);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/vnd.android.package-archive");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            a.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(a, R.string.update_failed, Toast.LENGTH_LONG).show();
        }
    }

    private static String get(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(15000);
        c.setRequestProperty("Accept", "application/vnd.github+json");
        c.setRequestProperty("User-Agent", "canteen-app");
        try {
            int code = c.getResponseCode();
            if (code != 200) throw new IOException("HTTP " + code);
            InputStream in = c.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
            in.close();
            return new String(out.toByteArray(), "UTF-8");
        } finally {
            c.disconnect();
        }
    }
}

package com.personal.calendar;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.personalcalendar.update.HotUpdateManager;
import com.personalcalendar.update.UpdateManager;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

public class MainActivity extends Activity {
    private WebView webView;
    private final UpdateManager updateManager = new UpdateManager();
    private final HotUpdateManager hotUpdateManager = new HotUpdateManager();
    private volatile String pendingApkUrl;
    private volatile String pendingApkName;
    private volatile String pendingShaUrl;
    private volatile String pendingTagName;
    private volatile String pendingBackupJson;
    public static final String EXTRA_TARGET_TAB = "extra_target_tab";
    public static final String EXTRA_TARGET_DATE = "extra_target_date";
    private volatile String pendingWidgetTab;
    private volatile String pendingWidgetDate;
    private volatile boolean pageReady;
    private static final int REQ_EXPORT_BACKUP = 2001;
    private static final int REQ_IMPORT_BACKUP = 2002;

    private static final String UPDATE_PREFS = "update_prefs";
    private static final String KEY_LAST_AUTO_CHECK = "last_auto_check_ms";
    private static final String KEY_IGNORED_TAG = "ignored_update_tag";
    private static final String KEY_LAST_SEEN_VERSION_CODE = "last_seen_version_code";
    private static final long AUTO_CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        ReminderReceiver.ensureChannel(nm);
        webView = new WebView(this);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        applySystemBars(isEffectiveDark(HolidayStore.getThemeMode(this)));

        webView.addJavascriptInterface(new CalendarBridge(), "AndroidBridge");
        captureWidgetIntent(getIntent());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                pageReady = true;
                dispatchPendingWidgetLink();
            }
        });
        webView.loadUrl(HotUpdateManager.getEntryUrl(this, BuildConfig.APP_VERSION_NAME, BuildConfig.VERSION_CODE));

        // 每次启动刷新一次桌面卡片，确保升级后旧缓存立刻按最新逻辑重绘
        notifyWidgetRefresh();

        // 启动时自动清理已安装/残留的旧 APK 安装包
        updateManager.cleanupOldApks(this);

        // 覆盖升级后首次打开弹窗提示本版更新内容（全新首次安装静默跳过）
        checkAndShowWhatsNewIfUpgraded();

        // 每天最多自动静默检查一次新版本
        autoCheckUpdateIfNeeded();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        captureWidgetIntent(intent);
        if (pageReady) {
            dispatchPendingWidgetLink();
        }
    }

    private void captureWidgetIntent(Intent intent) {
        if (intent == null) return;
        String tab = intent.getStringExtra(EXTRA_TARGET_TAB);
        String date = intent.getStringExtra(EXTRA_TARGET_DATE);
        if (tab != null && !tab.trim().isEmpty()) {
            pendingWidgetTab = tab.trim();
        }
        if (date != null && !date.trim().isEmpty()) {
            pendingWidgetDate = date.trim();
        }
    }

    private void dispatchPendingWidgetLink() {
        final String tab = pendingWidgetTab;
        final String date = pendingWidgetDate;
        if (tab == null && date == null) return;
        pendingWidgetTab = null;
        pendingWidgetDate = null;
        if (webView == null) return;
        final String qTab = JSONObject.quote(tab != null ? tab : "calendar");
        final String qDate = JSONObject.quote(date != null ? date : "");
        webView.post(() -> webView.evaluateJavascript(
                "if(window.__onWidgetDeepLink) window.__onWidgetDeepLink(" + qTab + "," + qDate + ");",
                null
        ));
    }

    private void checkAndShowWhatsNewIfUpgraded() {
        SharedPreferences sp = getSharedPreferences(UPDATE_PREFS, MODE_PRIVATE);
        int lastSeen = sp.getInt(KEY_LAST_SEEN_VERSION_CODE, -1);
        int currentCode = BuildConfig.VERSION_CODE;
        if (lastSeen == -1) {
            // 全新首次安装：静默记录当前版本号，不弹窗
            sp.edit().putInt(KEY_LAST_SEEN_VERSION_CODE, currentCode).apply();
            return;
        }
        if (currentCode > lastSeen) {
            sp.edit().putInt(KEY_LAST_SEEN_VERSION_CODE, currentCode).apply();
            showWhatsNewDialog();
        }
    }

    private String readBundledWhatsNew() {
        StringBuilder sb = new StringBuilder();
        try (InputStream is = getAssets().open("whats_new.txt");
             BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                String s = line.trim();
                if (!s.isEmpty()) {
                    if (sb.length() > 0) sb.append('\n');
                    sb.append(s);
                }
            }
        } catch (Exception ignored) {
        }
        String res = sb.toString().trim();
        return res.isEmpty() ? "• 优化使用体验并修复已知问题。" : res;
    }

    private void showWhatsNewDialog() {
        final String notes = readBundledWhatsNew();
        final String title = "已更新至 v" + BuildConfig.APP_VERSION_NAME;
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle(title)
                    .setMessage(notes)
                    .setPositiveButton("知道了", null)
                    .show();
        });
    }

    private void autoCheckUpdateIfNeeded() {
        SharedPreferences sp = getSharedPreferences(UPDATE_PREFS, MODE_PRIVATE);
        long lastCheck = sp.getLong(KEY_LAST_AUTO_CHECK, 0L);
        long now = System.currentTimeMillis();
        if (now - lastCheck < AUTO_CHECK_INTERVAL_MS) {
            return;
        }
        sp.edit().putLong(KEY_LAST_AUTO_CHECK, now).apply();
        hotUpdateManager.checkAndApplySilent(this, BuildConfig.APP_VERSION_NAME, BuildConfig.VERSION_CODE, false, new HotUpdateManager.Callback() {
            @Override
            public void onHotUpdated(String newVersion, String releaseNotes) {
                // 静默下载校验完成，下次打开自动生效
                emitUpdateEvent("upToDate", "已静默准备好 v" + newVersion + "，下次打开自动生效", "v" + newVersion, null);
            }

            @Override
            public void onNoHotUpdate(String effectiveVersion) {
            }

            @Override
            public void onNeedFullApkUpdate(String latestTag, String releaseNotes) {
                updateManager.checkLatest(BuildConfig.APP_VERSION_NAME, new UpdateManager.Callback() {
            @Override
            public void onStatus(String message) {
            }

            @Override
            public void onNoUpdate(String currentVersion) {
            }

            @Override
            public void onUpdateAvailable(String latestTag, String apkUrl, String apkName, String shaUrl, String releaseNotes) {
                String ignoredTag = sp.getString(KEY_IGNORED_TAG, "");
                if (latestTag != null && latestTag.equals(ignoredTag)) {
                    return;
                }
                pendingTagName = latestTag;
                pendingApkUrl = apkUrl;
                pendingApkName = apkName;
                pendingShaUrl = shaUrl;
                String msg = "发现新版本 " + latestTag + "（" + apkName + "）";
                String notesPart = (releaseNotes != null && !releaseNotes.trim().isEmpty())
                        ? "\n\n更新内容：\n" + releaseNotes.trim()
                        : "";
                emitUpdateEvent("available", msg, latestTag, apkName);
                showUpdateDialog("发现新版本", msg + notesPart + "\n\n点击「下载并安装」会自动校验 SHA-256 并启动安装。", true, true);
            }

                    @Override
                    public void onError(String error) {
                        // 自动检测失败时保持静默，不打扰使用
                    }
                });
            }

            @Override
            public void onError(String error) {
                // 静默检查失败时不打扰使用
            }
        });
    }

    private boolean isEffectiveDark(String mode) {
        if ("dark".equals(mode)) return true;
        if ("light".equals(mode)) return false;
        int nightMask = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return nightMask == Configuration.UI_MODE_NIGHT_YES;
    }

    @SuppressWarnings("deprecation")
    private void applySystemBars(boolean dark) {
        Window window = getWindow();
        int bgColor = Color.parseColor(dark ? "#000000" : "#F5F6F8");
        window.setStatusBarColor(bgColor);
        window.setNavigationBarColor(bgColor);
        if (webView != null) {
            webView.setBackgroundColor(bgColor);
        }
        View decor = window.getDecorView();
        int flags = decor.getSystemUiVisibility();
        if (dark) {
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
        } else {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
        }
        decor.setSystemUiVisibility(flags);
    }

    @Override
    protected void onResume() {
        super.onResume();
        notifyWidgetRefresh();
        if (webView != null) {
            webView.evaluateJavascript(
                "if(window.__syncTodayIfChanged){window.__syncTodayIfChanged();}",
                null
            );
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        String mode = HolidayStore.getThemeMode(this);
        if ("auto".equals(mode)) {
            boolean dark = (newConfig.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            applySystemBars(dark);
            notifyWidgetRefresh();
        }
    }

    private void notifyWidgetRefresh() {
        Intent intent = new Intent(this, MonthCalendarWidgetProvider.class);
        intent.setAction(MonthCalendarWidgetProvider.ACTION_REFRESH_WIDGET);
        sendBroadcast(intent);
        TodayGlanceWidgetProvider.refreshAll(this);
        CountdownWidgetProvider.refreshAll(this);
        HorseCalendarWidgetProvider.refreshAll(this);
    }

    private void emitUpdateEvent(String type, String message, String tag, String apkName) {
        try {
            JSONObject obj = new JSONObject();
            obj.put("type", type);
            if (message != null) obj.put("message", message);
            if (tag != null) obj.put("tag", tag);
            if (apkName != null) obj.put("apkName", apkName);
            final String js = "if(window.__onUpdateEvent){window.__onUpdateEvent(" + obj.toString() + ");}";
            runOnUiThread(() -> {
                if (webView != null) {
                    webView.evaluateJavascript(js, null);
                }
            });
        } catch (Exception ignored) {
        }
    }

    private void showUpdateDialog(String title, String message, boolean canInstall) {
        showUpdateDialog(title, message, canInstall, false);
    }

    private void showUpdateDialog(String title, String message, boolean canInstall, boolean allowIgnore) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            AlertDialog.Builder b = new AlertDialog.Builder(MainActivity.this)
                    .setTitle(title)
                    .setMessage(message);
            if (canInstall && pendingApkUrl != null && pendingApkName != null && pendingShaUrl != null) {
                b.setPositiveButton("下载并安装", (d, w) -> {
                    emitUpdateEvent("status", "准备下载 " + (pendingTagName != null ? pendingTagName : pendingApkName) + "...", pendingTagName, pendingApkName);
                    updateManager.downloadVerifyAndInstall(MainActivity.this, pendingApkUrl, pendingApkName, pendingShaUrl, new UpdateManager.Callback() {
                        @Override
                        public void onStatus(String msg) {
                            emitUpdateEvent("status", msg, pendingTagName, pendingApkName);
                        }

                        @Override
                        public void onNoUpdate(String currentVersion) {
                            emitUpdateEvent("upToDate", "当前已是最新版本（v" + currentVersion + "）", null, null);
                        }

                        @Override
                        public void onUpdateAvailable(String latestTag, String apkUrl, String apkName, String shaUrl, String releaseNotes) {
                            emitUpdateEvent("available", "发现新版本 " + latestTag, latestTag, apkName);
                        }

                        @Override
                        public void onError(String error) {
                            emitUpdateEvent("error", error, pendingTagName, pendingApkName);
                            showUpdateDialog("更新失败", error, false);
                        }
                    });
                });
                b.setNegativeButton("稍后", null);
                if (allowIgnore && pendingTagName != null && !pendingTagName.isEmpty()) {
                    final String tagToIgnore = pendingTagName;
                    b.setNeutralButton("忽略此版本", (d, w) -> {
                        getSharedPreferences(UPDATE_PREFS, MODE_PRIVATE)
                                .edit()
                                .putString(KEY_IGNORED_TAG, tagToIgnore)
                                .apply();
                    });
                }
            } else {
                b.setPositiveButton("确定", null);
            }
            b.show();
        });
    }

    public class CalendarBridge {
        @JavascriptInterface
        public String getCachedHolidays() {
            return HolidayStore.getMyHolidaysJson(MainActivity.this);
        }

        @JavascriptInterface
        public void saveHolidays(String json) {
            HolidayStore.saveMyHolidaysJson(MainActivity.this, json);
            notifyWidgetRefresh();
        }

        @JavascriptInterface
        public void saveHolidayUrl(String url) {
            HolidayStore.setHolidayUrl(MainActivity.this, url);
        }

        @JavascriptInterface
        public String getHolidayUrl() {
            return HolidayStore.getHolidayUrl(MainActivity.this);
        }

        @JavascriptInterface
        public void saveThemeMode(final String mode) {
            HolidayStore.setThemeMode(MainActivity.this, mode);
            runOnUiThread(() -> applySystemBars(isEffectiveDark(mode)));
            notifyWidgetRefresh();
        }

        @JavascriptInterface
        public String getThemeMode() {
            return HolidayStore.getThemeMode(MainActivity.this);
        }

        @JavascriptInterface
        public void saveRegionMode(String region) {
            HolidayStore.setRegionMode(MainActivity.this, region);
            notifyWidgetRefresh();
        }


        @JavascriptInterface
        public String getHolidayState() {
            return HolidayStore.getHolidayState(MainActivity.this);
        }

        @JavascriptInterface
        public void saveHolidayState(String state) {
            HolidayStore.setHolidayState(MainActivity.this, state);
        }

        @JavascriptInterface
        public String getRegionMode() {
            return HolidayStore.getRegionMode(MainActivity.this);
        }

        @JavascriptInterface
        public void saveWeekStart(int weekStart) {
            HolidayStore.setWeekStart(MainActivity.this, weekStart);
            notifyWidgetRefresh();
        }

        @JavascriptInterface
        public int getWeekStart() {
            return HolidayStore.getWeekStart(MainActivity.this);
        }

        @JavascriptInterface
        public void saveCountdowns(String json) {
            HolidayStore.saveCountdownsJson(MainActivity.this, json);
            notifyWidgetRefresh();
        }

        @JavascriptInterface
        public void refreshWidget() {
            notifyWidgetRefresh();
        }

        @JavascriptInterface
        public String getWidgetOpacity() {
            return HolidayStore.getWidgetOpacity(MainActivity.this);
        }

        @JavascriptInterface
        public void saveWidgetOpacity(String mode) {
            HolidayStore.setWidgetOpacity(MainActivity.this, mode);
            notifyWidgetRefresh();
        }

        @JavascriptInterface
        public void requestPinWidget(final String type) {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                    toastUi("当前系统版本不支持一键添加，请在桌面长按手动添加小组件");
                    return;
                }
                AppWidgetManager mgr = AppWidgetManager.getInstance(MainActivity.this);
                if (mgr == null || !mgr.isRequestPinAppWidgetSupported()) {
                    toastUi("当前桌面暂不支持一键添加，请在桌面长按空白处手动添加");
                    return;
                }
                Class<?> providerClass = "today".equals(type)
                        ? TodayGlanceWidgetProvider.class
                        : ("countdown".equals(type) ? CountdownWidgetProvider.class : ("horse".equals(type) ? HorseCalendarWidgetProvider.class : MonthCalendarWidgetProvider.class));
                ComponentName provider = new ComponentName(MainActivity.this, providerClass);
                try {
                    boolean ok = mgr.requestPinAppWidget(provider, null, null);
                    if (!ok) {
                        toastUi("未能唤起添加弹窗，请在桌面手动添加小组件");
                    }
                } catch (Exception e) {
                    toastUi("无法添加小组件：" + e.getMessage());
                }
            });
        }

        @JavascriptInterface
        public String getAppVersion() {
            return HotUpdateManager.getEffectiveVersion(MainActivity.this, BuildConfig.APP_VERSION_NAME, BuildConfig.VERSION_CODE);
        }

        @JavascriptInterface
        public void showCurrentWhatsNew() {
            showWhatsNewDialog();
        }

        @JavascriptInterface
        public void exportBackupFile(String jsonContent, String fileName) {
            pendingBackupJson = (jsonContent != null) ? jsonContent : "{}";
            final String safeName = (fileName != null && !fileName.trim().isEmpty())
                    ? fileName.trim()
                    : "WannianliAlmanac-backup.json";
            runOnUiThread(() -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("application/json");
                    intent.putExtra(Intent.EXTRA_TITLE, safeName);
                    startActivityForResult(intent, REQ_EXPORT_BACKUP);
                } catch (Exception e) {
                    toastUi("无法打开文件保存窗口：" + e.getMessage());
                }
            });
        }

        @JavascriptInterface
        public void importBackupFile() {
            runOnUiThread(() -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("*/*");
                    intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain", "application/octet-stream"});
                    startActivityForResult(intent, REQ_IMPORT_BACKUP);
                } catch (Exception e) {
                    toastUi("无法打开文件选择窗口：" + e.getMessage());
                }
            });
        }

        @JavascriptInterface
        public void requestNotificationPermission() {
            if (Build.VERSION.SDK_INT >= 33) {
                runOnUiThread(() -> {
                    if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1001);
                    }
                });
            }
        }

        @JavascriptInterface
        public void scheduleReminder(String id, String title, String body, double triggerAtMillis) {
            try {
                long when = (long) triggerAtMillis;
                if (when <= System.currentTimeMillis() + 1000L) return;
                AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                if (am == null) return;
                Intent intent = new Intent(MainActivity.this, ReminderReceiver.class);
                intent.putExtra(ReminderReceiver.EXTRA_ID, id);
                intent.putExtra(ReminderReceiver.EXTRA_TITLE, title);
                intent.putExtra(ReminderReceiver.EXTRA_BODY, body);
                int reqCode = (id != null ? id.hashCode() : title.hashCode());
                PendingIntent pi = PendingIntent.getBroadcast(
                        MainActivity.this,
                        reqCode,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, pi);
                } else {
                    am.set(AlarmManager.RTC_WAKEUP, when, pi);
                }
            } catch (Exception e) {
                toastUi("提醒设置失败：" + e.getMessage());
            }
        }

        @JavascriptInterface
        public void cancelReminder(String id) {
            try {
                if (id == null) return;
                AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                if (am == null) return;
                Intent intent = new Intent(MainActivity.this, ReminderReceiver.class);
                PendingIntent pi = PendingIntent.getBroadcast(
                        MainActivity.this,
                        id.hashCode(),
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );
                am.cancel(pi);
            } catch (Exception ignored) {}
        }

        private long lastSaveCardTime = 0L;
        private long lastShareCardTime = 0L;

        @JavascriptInterface
        public void saveCardImage(String dataUrl, String fileName) {
            long now = System.currentTimeMillis();
            if (now - lastSaveCardTime < 2000L) {
                return;
            }
            lastSaveCardTime = now;
            try {
                byte[] png = decodeDataUrl(dataUrl);
                if (png == null || png.length == 0) {
                    toastUi("图片生成失败，请重试");
                    return;
                }
                String safeName = (fileName != null && !fileName.trim().isEmpty())
                        ? fileName.replaceAll("[^a-zA-Z0-9._-]", "_")
                        : ("fortune_" + System.currentTimeMillis() + ".png");
                if (!safeName.endsWith(".png")) safeName += ".png";

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.Images.Media.DISPLAY_NAME, safeName);
                    cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                    cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/PersonalCalendar");
                    cv.put(MediaStore.Images.Media.IS_PENDING, 1);
                    Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                    if (uri == null) {
                        toastUi("保存失败：无法创建相册文件");
                        return;
                    }
                    try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                        if (os != null) os.write(png);
                    }
                    cv.clear();
                    cv.put(MediaStore.Images.Media.IS_PENDING, 0);
                    getContentResolver().update(uri, cv, null, null);
                    toastUi("已保存至相册 / PersonalCalendar");
                } else {
                    File picDir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "PersonalCalendar");
                    if (!picDir.exists()) picDir.mkdirs();
                    File outFile = new File(picDir, safeName);
                    try (FileOutputStream fos = new FileOutputStream(outFile)) {
                        fos.write(png);
                    }
                    toastUi("已保存：" + outFile.getName());
                }
            } catch (Exception e) {
                toastUi("保存失败：" + e.getMessage());
            }
        }

        @JavascriptInterface
        public void shareCardImage(String dataUrl, String fileName) {
            long now = System.currentTimeMillis();
            if (now - lastShareCardTime < 2000L) {
                return;
            }
            lastShareCardTime = now;
            try {
                byte[] png = decodeDataUrl(dataUrl);
                if (png == null || png.length == 0) {
                    toastUi("图片生成失败，请重试");
                    return;
                }
                String safeName = (fileName != null && !fileName.trim().isEmpty())
                        ? fileName.replaceAll("[^a-zA-Z0-9._-]", "_")
                        : ("fortune_" + System.currentTimeMillis() + ".png");
                if (!safeName.endsWith(".png")) safeName += ".png";

                File cacheDir = new File(getCacheDir(), "shared_cards");
                if (!cacheDir.exists()) cacheDir.mkdirs();
                File outFile = new File(cacheDir, safeName);
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    fos.write(png);
                }
                Uri uri = FileProvider.getUriForFile(MainActivity.this, getPackageName() + ".fileprovider", outFile);
                runOnUiThread(() -> {
                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("image/png");
                    intent.putExtra(Intent.EXTRA_STREAM, uri);
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(intent, "分享运势卡片"));
                });
            } catch (Exception e) {
                toastUi("分享失败：" + e.getMessage());
            }
        }

        private byte[] decodeDataUrl(String dataUrl) {
            if (dataUrl == null) return null;
            int comma = dataUrl.indexOf(',');
            String b64 = comma >= 0 ? dataUrl.substring(comma + 1) : dataUrl;
            return Base64.decode(b64, Base64.DEFAULT);
        }



        @JavascriptInterface
        public void checkAppUpdate() {
            getSharedPreferences(UPDATE_PREFS, MODE_PRIVATE)
                    .edit()
                    .putLong(KEY_LAST_AUTO_CHECK, System.currentTimeMillis())
                    .apply();
            emitUpdateEvent("checking", "正在检查 GitHub 最新版本...", null, null);
            hotUpdateManager.checkAndApplySilent(MainActivity.this, BuildConfig.APP_VERSION_NAME, BuildConfig.VERSION_CODE, true, new HotUpdateManager.Callback() {
                @Override
                public void onHotUpdated(String newVersion, String releaseNotes) {
                    String msg = "已静默更新到 v" + newVersion + "（无需安装 APK）";
                    String notesPart = (releaseNotes != null && !releaseNotes.trim().isEmpty())
                            ? "\n\n更新内容：\n" + releaseNotes.trim()
                            : "";
                    emitUpdateEvent("upToDate", msg, "v" + newVersion, null);
                    showUpdateDialog("热更新完成", msg + notesPart + "\n\n下次打开或立即重启应用即可生效。", false);
                }

                @Override
                public void onNoHotUpdate(String effectiveVersion) {
                    String msg = "当前已是最新版本（v" + effectiveVersion + "）";
                    emitUpdateEvent("upToDate", msg, null, null);
                    showUpdateDialog("检查更新", msg, false);
                }

                @Override
                public void onNeedFullApkUpdate(String latestTag, String releaseNotes) {
                    updateManager.checkLatest(BuildConfig.APP_VERSION_NAME, new UpdateManager.Callback() {
                @Override
                public void onStatus(String message) {
                    emitUpdateEvent("status", message, null, null);
                }

                @Override
                public void onNoUpdate(String currentVersion) {
                    pendingApkUrl = null;
                    pendingApkName = null;
                    pendingShaUrl = null;
                    pendingTagName = null;
                    String msg = "当前已是最新版本（v" + currentVersion + "）";
                    emitUpdateEvent("upToDate", msg, null, null);
                    showUpdateDialog("检查更新", msg, false);
                }

                @Override
                public void onUpdateAvailable(String latestTag, String apkUrl, String apkName, String shaUrl, String releaseNotes) {
                    pendingTagName = latestTag;
                    pendingApkUrl = apkUrl;
                    pendingApkName = apkName;
                    pendingShaUrl = shaUrl;
                    String msg = "发现新版本 " + latestTag + "（" + apkName + "）";
                    String notesPart = (releaseNotes != null && !releaseNotes.trim().isEmpty())
                            ? "\n\n更新内容：\n" + releaseNotes.trim()
                            : "";
                    emitUpdateEvent("available", msg, latestTag, apkName);
                    showUpdateDialog("发现新版本", msg + notesPart + "\n\n点击「下载并安装」会自动校验 SHA-256 并启动安装。", true);
                }

                        @Override
                        public void onError(String error) {
                            emitUpdateEvent("error", error, null, null);
                            showUpdateDialog("检查更新失败", error, false);
                        }
                    });
                }

                @Override
                public void onError(String error) {
                    emitUpdateEvent("error", error, null, null);
                    showUpdateDialog("检查更新失败", error, false);
                }
            });
        }

        @JavascriptInterface
        public void downloadAndInstallUpdate() {
            if (pendingApkUrl == null || pendingApkName == null || pendingShaUrl == null) {
                emitUpdateEvent("error", "请先点击「检查更新」获取最新版本信息", null, null);
                return;
            }
            emitUpdateEvent("status", "准备下载 " + (pendingTagName != null ? pendingTagName : pendingApkName) + "...", pendingTagName, pendingApkName);
            updateManager.downloadVerifyAndInstall(MainActivity.this, pendingApkUrl, pendingApkName, pendingShaUrl, new UpdateManager.Callback() {
                @Override
                public void onStatus(String message) {
                    emitUpdateEvent("status", message, pendingTagName, pendingApkName);
                }

                @Override
                public void onNoUpdate(String currentVersion) {
                    emitUpdateEvent("upToDate", "当前已是最新版本（v" + currentVersion + "）", null, null);
                }

                @Override
                public void onUpdateAvailable(String latestTag, String apkUrl, String apkName, String shaUrl, String releaseNotes) {
                    emitUpdateEvent("available", "发现新版本 " + latestTag, latestTag, apkName);
                }

                @Override
                public void onError(String error) {
                    emitUpdateEvent("error", error, pendingTagName, pendingApkName);
                }
            });
        }
    }

    private void toastUi(String msg) {
        runOnUiThread(() -> Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        Uri uri = data.getData();
        if (requestCode == REQ_EXPORT_BACKUP) {
            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                if (os == null) throw new Exception("输出流为空");
                String payload = (pendingBackupJson != null) ? pendingBackupJson : "{}";
                os.write(payload.getBytes(StandardCharsets.UTF_8));
                os.flush();
                pendingBackupJson = null;
                toastUi("备份文件已保存");
                if (webView != null) {
                    webView.post(() -> webView.evaluateJavascript("if(window.__onBackupExported) window.__onBackupExported(true);", null));
                }
            } catch (Exception e) {
                toastUi("保存备份文件失败：" + e.getMessage());
                if (webView != null) {
                    webView.post(() -> webView.evaluateJavascript("if(window.__onBackupExported) window.__onBackupExported(false);", null));
                }
            }
        } else if (requestCode == REQ_IMPORT_BACKUP) {
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                if (is == null) throw new Exception("无法打开文件输入流");
                java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) != -1) {
                    bos.write(buf, 0, n);
                }
                byte[] rawBytes = bos.toByteArray();
                // 剥离 UTF-8 BOM (EF BB BF)
                int offset = 0;
                if (rawBytes.length >= 3
                        && (rawBytes[0] & 0xFF) == 0xEF
                        && (rawBytes[1] & 0xFF) == 0xBB
                        && (rawBytes[2] & 0xFF) == 0xBF) {
                    offset = 3;
                }
                String text = new String(rawBytes, offset, rawBytes.length - offset, StandardCharsets.UTF_8).trim();
                if (text.isEmpty()) {
                    toastUi("读取到的备份文件为空，请先保存到本地 Download 目录再试");
                    return;
                }
                final String b64 = Base64.encodeToString(text.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
                if (webView != null) {
                    webView.post(() -> webView.evaluateJavascript(
                            "if(window.__onBackupFileBase64){window.__onBackupFileBase64('" + b64 + "');}",
                            null
                    ));
                }
            } catch (Exception e) {
                toastUi("读取备份文件失败：" + e.getMessage());
            }
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        if (webView != null) {
            webView.evaluateJavascript(
                "(function(){if(window.__closeTopModal && window.__closeTopModal()) return 'modal'; if(window.__handleBackToCalendar && window.__handleBackToCalendar()) return 'tab'; return 'exit';})()",
                value -> {
                    if ("\"modal\"".equals(value) || "\"tab\"".equals(value)) {
                        return;
                    }
                    runOnUiThread(() -> {
                        if (webView.canGoBack()) {
                            webView.goBack();
                        } else if (!isFinishing()) {
                            MainActivity.super.onBackPressed();
                        }
                    });
                }
            );
            return;
        }
        super.onBackPressed();
    }
}

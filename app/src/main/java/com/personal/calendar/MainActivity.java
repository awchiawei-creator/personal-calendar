package com.personal.calendar;

import android.app.Activity;
import android.content.Intent;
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

import com.personalcalendar.update.UpdateManager;

import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView webView;
    private final UpdateManager updateManager = new UpdateManager();
    private volatile String pendingApkUrl;
    private volatile String pendingApkName;
    private volatile String pendingShaUrl;
    private volatile String pendingTagName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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
        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl("file:///android_asset/mi_calendar_lite.html");

        // 每次启动刷新一次桌面卡片，确保升级后旧缓存立刻按最新逻辑重绘
        notifyWidgetRefresh();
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
        public void refreshWidget() {
            notifyWidgetRefresh();
        }

        @JavascriptInterface
        public String getAppVersion() {
            return BuildConfig.APP_VERSION_NAME;
        }

        @JavascriptInterface
        public void checkAppUpdate() {
            emitUpdateEvent("checking", "正在检查 GitHub 最新版本...", null, null);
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
                    emitUpdateEvent("upToDate", "当前已是最新版本（v" + currentVersion + "）", null, null);
                }

                @Override
                public void onUpdateAvailable(String latestTag, String apkUrl, String apkName, String shaUrl) {
                    pendingTagName = latestTag;
                    pendingApkUrl = apkUrl;
                    pendingApkName = apkName;
                    pendingShaUrl = shaUrl;
                    emitUpdateEvent("available", "发现新版本 " + latestTag + "（" + apkName + "）", latestTag, apkName);
                }

                @Override
                public void onError(String error) {
                    emitUpdateEvent("error", error, null, null);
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
                public void onUpdateAvailable(String latestTag, String apkUrl, String apkName, String shaUrl) {
                    emitUpdateEvent("available", "发现新版本 " + latestTag, latestTag, apkName);
                }

                @Override
                public void onError(String error) {
                    emitUpdateEvent("error", error, pendingTagName, pendingApkName);
                }
            });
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

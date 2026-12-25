package com.personal.calendar;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);

        applySystemBars(HolidayStore.isEffectiveDarkMode(this));

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);

        webView.addJavascriptInterface(new CalendarBridge(), "AndroidBridge");
        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl("file:///android_asset/mi_calendar_lite.html");
    }

    @Override
    protected void onResume() {
        super.onResume();
        applySystemBars(HolidayStore.isEffectiveDarkMode(this));
        notifyWidgetRefresh();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        applySystemBars(HolidayStore.isEffectiveDarkMode(this));
        notifyWidgetRefresh();
    }

    private void applySystemBars(boolean isDark) {
        Window window = getWindow();
        if (window == null) return;
        int bgColor = isDark ? Color.BLACK : Color.WHITE;
        window.setStatusBarColor(bgColor);
        window.setNavigationBarColor(bgColor);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController ic = window.getInsetsController();
            if (ic != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                ic.setSystemBarsAppearance(isDark ? 0 : mask, mask);
            }
        } else {
            int flags = window.getDecorView().getSystemUiVisibility();
            if (isDark) {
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
            window.getDecorView().setSystemUiVisibility(flags);
        }
    }

    private void notifyWidgetRefresh() {
        Intent intent = new Intent(this, MonthCalendarWidgetProvider.class);
        intent.setAction(MonthCalendarWidgetProvider.ACTION_REFRESH_WIDGET);
        sendBroadcast(intent);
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
        public String getTheme() {
            return HolidayStore.getThemeMode(MainActivity.this);
        }

        @JavascriptInterface
        public void saveTheme(String mode) {
            HolidayStore.setThemeMode(MainActivity.this, mode);
            runOnUiThread(() -> applySystemBars(HolidayStore.isEffectiveDarkMode(MainActivity.this)));
            notifyWidgetRefresh();
        }

        @JavascriptInterface
        public String getRegion() {
            return HolidayStore.getRegion(MainActivity.this);
        }

        @JavascriptInterface
        public void saveRegion(String region) {
            HolidayStore.setRegion(MainActivity.this, region);
            notifyWidgetRefresh();
        }

        @JavascriptInterface
        public int getWeekStart() {
            return HolidayStore.getWeekStart(MainActivity.this);
        }

        @JavascriptInterface
        public void saveWeekStart(int weekStart) {
            HolidayStore.setWeekStart(MainActivity.this, weekStart);
            notifyWidgetRefresh();
        }

        @JavascriptInterface
        public void refreshWidget() {
            notifyWidgetRefresh();
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}

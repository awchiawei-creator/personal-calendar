package com.personal.calendar;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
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

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);

        webView.addJavascriptInterface(new CalendarBridge(), "AndroidBridge");
        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl("file:///android_asset/mi_calendar_lite.html");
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

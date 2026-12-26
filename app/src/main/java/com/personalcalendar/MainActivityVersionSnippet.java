public static String getAppVersion() {
    return BuildConfig.VERSION_NAME;
}

private void injectAppVersionToWebView(WebView webView) {
    String version = getAppVersion();
    String js = "window.__APP_VERSION__ = 'v" + version + "';"
            + "if (typeof window.onNativeVersionReady === 'function') { window.onNativeVersionReady('v" + version + "'); }";
    webView.evaluateJavascript(js, null);
}

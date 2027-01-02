package com.personalcalendar.update;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * HTML/JS/JSON 前端资源热更新管理器（无感更新）。
 * 只下载并校验前端资源包到应用私有目录，不下载/不安装 APK，不触发 Play Protect 侧载拦截。
 */
public class HotUpdateManager {
    private static final String LATEST_RELEASE_API =
            "https://api.github.com/repos/awchiawei-creator/wannianli-almanac/releases/latest";
    private static final String PREFS_NAME = "hot_update_prefs";
    private static final String KEY_HOT_VERSION = "hot_version_name";
    private static final String KEY_BASE_VERSION_CODE = "hot_base_version_code";
    private static final String KEY_LAST_CHECK_MS = "hot_last_check_ms";

    private static final String ACTIVE_DIR_NAME = "hot_update_active";
    private static final String STAGING_DIR_NAME = "hot_update_staging";
    private static final String MANIFEST_ASSET_NAME = "web-bundle-manifest.json";

    private static final String[] REQUIRED_FILES = new String[]{
            "mi_calendar_lite.html",
            "ziwei_engine.js",
            "shengxiao_engine.js",
            "tarot_engine.js",
            "notes_module.js"
    };

    private static final long SILENT_CHECK_INTERVAL_MS = 6L * 60L * 60L * 1000L; // 6小时内不重复静默检查

    private final ExecutorService io = Executors.newSingleThreadExecutor();

    public interface Callback {
        void onHotUpdated(String newVersion, String releaseNotes);
        void onNoHotUpdate(String effectiveVersion);
        void onNeedFullApkUpdate(String latestTag, String releaseNotes);
        default void onNeedFullApkUpdate(String latestTag, String releaseNotes, String apkDownloadUrl) {
            onNeedFullApkUpdate(latestTag, releaseNotes);
        }
        void onError(String error);
    }

    /**
     * 获取当前实际生效的版本号（如果热更新版本高于内置 APK 版本，则返回热更新版本）。
     * 若检测到用户已覆盖安装了更新的 APK，会自动清理旧的热更新目录。
     */
    public static String getEffectiveVersion(Context context, String builtInVersionName, int builtInVersionCode) {
        if (context == null) return builtInVersionName;
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String hotVer = sp.getString(KEY_HOT_VERSION, "");
        int baseCode = sp.getInt(KEY_BASE_VERSION_CODE, -1);

        if (hotVer == null || hotVer.trim().isEmpty()) {
            return builtInVersionName;
        }
        // 内置 APK 已升级到 >= 热更新版本时，自动弃用旧热更新缓存
        if (builtInVersionCode > baseCode || compareVersion(builtInVersionName, hotVer) >= 0) {
            clearActiveBundle(context);
            return builtInVersionName;
        }
        File activeDir = new File(context.getFilesDir(), ACTIVE_DIR_NAME);
        if (!hasRequiredFiles(activeDir)) {
            clearActiveBundle(context);
            return builtInVersionName;
        }
        return hotVer;
    }

    /**
     * 返回 WebView 应加载的首页 URL：
     * - 存在有效热更新资源时返回 file://<filesDir>/hot_update_active/mi_calendar_lite.html
     * - 否则回退到内置 file:///android_asset/mi_calendar_lite.html
     */
    public static String getEntryUrl(Context context, String builtInVersionName, int builtInVersionCode) {
        String effective = getEffectiveVersion(context, builtInVersionName, builtInVersionCode);
        if (!effective.equals(builtInVersionName)) {
            File entry = new File(new File(context.getFilesDir(), ACTIVE_DIR_NAME), "mi_calendar_lite.html");
            if (entry.exists() && entry.isFile()) {
                return "file://" + entry.getAbsolutePath();
            }
        }
        return "file:///android_asset/mi_calendar_lite.html";
    }

    /**
     * 读取更新说明：优先读取热更新目录中的 whats_new.txt，不存在则返回 null（由调用方回退到 assets）。
     */
    public static String readActiveWhatsNew(Context context, String builtInVersionName, int builtInVersionCode) {
        String effective = getEffectiveVersion(context, builtInVersionName, builtInVersionCode);
        if (!effective.equals(builtInVersionName)) {
            File f = new File(new File(context.getFilesDir(), ACTIVE_DIR_NAME), "whats_new.txt");
            if (f.exists() && f.isFile()) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        if (sb.length() > 0) sb.append('\n');
                        sb.append(line);
                    }
                    String text = sb.toString().trim();
                    if (!text.isEmpty()) return text;
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    public static void clearActiveBundle(Context context) {
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        sp.edit().remove(KEY_HOT_VERSION).remove(KEY_BASE_VERSION_CODE).apply();
        deleteRecursive(new File(context.getFilesDir(), ACTIVE_DIR_NAME));
        deleteRecursive(new File(context.getFilesDir(), STAGING_DIR_NAME));
    }

    /**
     * 后台静默检查并应用资源热更新。
     * @param force 为 true 时忽略 6 小时节流（用于设置页手动点击检查更新）
     */
    public void checkAndApplySilent(Context context, String builtInVersionName, int builtInVersionCode, boolean force, Callback cb) {
        if (context == null) return;
        final Context appCtx = context.getApplicationContext();
        SharedPreferences sp = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        if (!force && (now - sp.getLong(KEY_LAST_CHECK_MS, 0L) < SILENT_CHECK_INTERVAL_MS)) {
            return;
        }
        sp.edit().putLong(KEY_LAST_CHECK_MS, now).apply();

        io.execute(() -> {
            HttpURLConnection conn = null;
            File tmpZip = new File(appCtx.getCacheDir(), "hot_update_tmp.zip");
            try {
                String currentVer = getEffectiveVersion(appCtx, builtInVersionName, builtInVersionCode);
                String ua = "WannianliAlmanac-HotUpdate/" + currentVer;
                conn = openGet(LATEST_RELEASE_API, ua, 12000, 12000);
                int code = conn.getResponseCode();
                String body = readAll(code >= 400 ? conn.getErrorStream() : conn.getInputStream());
                if (code < 200 || code >= 300) {
                    if (cb != null) cb.onError("检查更新失败 (HTTP " + code + ")");
                    return;
                }

                JSONObject releaseObj = new JSONObject(body);
                String tagName = releaseObj.optString("tag_name", "").trim();
                String releaseNotes = releaseObj.optString("body", "").trim();
                String remoteTagVer = stripV(tagName);
                if (compareVersion(remoteTagVer, currentVer) <= 0) {
                    if (cb != null) cb.onNoHotUpdate(currentVer);
                    return;
                }

                JSONArray assets = releaseObj.optJSONArray("assets");
                if (assets == null || assets.length() == 0) {
                    if (cb != null) cb.onNeedFullApkUpdate(tagName, releaseNotes, null);
                    return;
                }

                String apkDownloadUrl = findApkAssetUrl(assets);
                String manifestUrl = null;
                for (int i = 0; i < assets.length(); i++) {
                    JSONObject a = assets.optJSONObject(i);
                    if (a == null) continue;
                    String name = a.optString("name", "");
                    if (MANIFEST_ASSET_NAME.equalsIgnoreCase(name)) {
                        manifestUrl = a.optString("browser_download_url", "");
                        break;
                    }
                }
                if (manifestUrl == null || manifestUrl.isEmpty()) {
                    // 旧版本 Release 没有热更新包，回退到常规 APK 检查
                    if (cb != null) cb.onNeedFullApkUpdate(tagName, releaseNotes, apkDownloadUrl);
                    return;
                }

                HttpURLConnection mConn = openGet(manifestUrl, ua, 12000, 12000);
                int mCode = mConn.getResponseCode();
                String mBody = readAll(mCode >= 400 ? mConn.getErrorStream() : mConn.getInputStream());
                mConn.disconnect();
                if (mCode < 200 || mCode >= 300) {
                    if (cb != null) cb.onError("读取更新清单失败 (HTTP " + mCode + ")");
                    return;
                }

                JSONObject manifest = new JSONObject(mBody);
                String targetVer = stripV(manifest.optString("version", remoteTagVer));
                int minAppVersionCode = manifest.optInt("minAppVersionCode", 1);
                String bundleName = manifest.optString("bundleName", "").trim();
                String expectedSha = manifest.optString("sha256", "").trim().toLowerCase(Locale.US);

                if (compareVersion(targetVer, currentVer) <= 0) {
                    if (cb != null) cb.onNoHotUpdate(currentVer);
                    return;
                }

                if (builtInVersionCode < minAppVersionCode) {
                    // 原生代码/权限/小组件有变动，需要整包升级 APK
                    if (cb != null) cb.onNeedFullApkUpdate(tagName, releaseNotes, apkDownloadUrl);
                    return;
                }

                String bundleUrl = null;
                for (int i = 0; i < assets.length(); i++) {
                    JSONObject a = assets.optJSONObject(i);
                    if (a == null) continue;
                    String name = a.optString("name", "");
                    if (!bundleName.isEmpty() && bundleName.equals(name)) {
                        bundleUrl = a.optString("browser_download_url", "");
                        break;
                    }
                }
                if (bundleUrl == null || bundleUrl.isEmpty()) {
                    if (cb != null) cb.onNeedFullApkUpdate(tagName, releaseNotes, apkDownloadUrl);
                    return;
                }

                // 下载资源 zip
                downloadToFile(bundleUrl, ua, tmpZip);

                // 校验 SHA-256
                if (!expectedSha.isEmpty()) {
                    String actualSha = sha256Hex(tmpZip).toLowerCase(Locale.US);
                    if (!expectedSha.equals(actualSha)) {
                        //noinspection ResultOfMethodCallIgnored
                        tmpZip.delete();
                        if (cb != null) cb.onError("资源包 SHA-256 校验失败，已自动放弃");
                        return;
                    }
                }

                // 解压到临时 staging 目录（含 Zip Slip 防护）
                File stagingDir = new File(appCtx.getFilesDir(), STAGING_DIR_NAME);
                deleteRecursive(stagingDir);
                if (!stagingDir.mkdirs()) {
                    if (cb != null) cb.onError("无法创建热更新临时目录");
                    return;
                }
                unzipSafe(tmpZip, stagingDir);
                //noinspection ResultOfMethodCallIgnored
                tmpZip.delete();

                if (!hasRequiredFiles(stagingDir)) {
                    deleteRecursive(stagingDir);
                    if (cb != null) cb.onError("资源包内容不完整，已自动回退");
                    return;
                }

                // 切换为 active 目录
                File activeDir = new File(appCtx.getFilesDir(), ACTIVE_DIR_NAME);
                File backupDir = new File(appCtx.getFilesDir(), ACTIVE_DIR_NAME + "_bak");
                deleteRecursive(backupDir);
                if (activeDir.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    activeDir.renameTo(backupDir);
                }
                if (!stagingDir.renameTo(activeDir)) {
                    if (backupDir.exists()) {
                        //noinspection ResultOfMethodCallIgnored
                        backupDir.renameTo(activeDir);
                    }
                    if (cb != null) cb.onError("切换热更新资源失败");
                    return;
                }
                deleteRecursive(backupDir);

                sp.edit()
                        .putString(KEY_HOT_VERSION, targetVer)
                        .putInt(KEY_BASE_VERSION_CODE, builtInVersionCode)
                        .apply();

                if (cb != null) cb.onHotUpdated(targetVer, releaseNotes);
            } catch (Exception e) {
                if (tmpZip.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    tmpZip.delete();
                }
                if (cb != null) cb.onError("热更新失败: " + (e.getMessage() != null ? e.getMessage() : "未知错误"));
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private static String findApkAssetUrl(JSONArray assets) {
        if (assets == null) return null;
        String fallback = null;
        for (int i = 0; i < assets.length(); i++) {
            JSONObject a = assets.optJSONObject(i);
            if (a == null) continue;
            String name = a.optString("name", "").trim().toLowerCase(Locale.US);
            String url = a.optString("browser_download_url", "").trim();
            if (!name.endsWith(".apk") || url.isEmpty()) continue;
            if (!name.contains("debugsigned")) return url;
            if (fallback == null) fallback = url;
        }
        return fallback;
    }

    private static HttpURLConnection openGet(String urlStr, String ua, int connectMs, int readMs) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setInstanceFollowRedirects(true);
        conn.setRequestProperty("User-Agent", ua);
        conn.setConnectTimeout(connectMs);
        conn.setReadTimeout(readMs);
        return conn;
    }

    private static void downloadToFile(String urlStr, String ua, File outFile) throws Exception {
        HttpURLConnection conn = openGet(urlStr, ua, 15000, 30000);
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new Exception("下载资源包失败 (HTTP " + code + ")");
            }
            try (InputStream is = new BufferedInputStream(conn.getInputStream());
                 FileOutputStream fos = new FileOutputStream(outFile)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) != -1) {
                    fos.write(buf, 0, n);
                }
            }
        } finally {
            conn.disconnect();
        }
    }

    private static void unzipSafe(File zipFile, File destDir) throws Exception {
        String destCanonical = destDir.getCanonicalPath() + File.separator;
        try (ZipInputStream zis = new ZipInputStream(new BufferedInputStream(new FileInputStream(zipFile)))) {
            ZipEntry entry;
            byte[] buf = new byte[8192];
            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    zis.closeEntry();
                    continue;
                }
                String entryName = entry.getName();
                File outFile = new File(destDir, entryName);
                String outCanonical = outFile.getCanonicalPath();
                if (!outCanonical.startsWith(destCanonical)) {
                    throw new SecurityException("Illegal zip entry: " + entryName);
                }
                File parent = outFile.getParentFile();
                if (parent != null && !parent.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    parent.mkdirs();
                }
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    int n;
                    while ((n = zis.read(buf)) != -1) {
                        fos.write(buf, 0, n);
                    }
                }
                zis.closeEntry();
            }
        }
    }

    private static boolean hasRequiredFiles(File dir) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return false;
        for (String name : REQUIRED_FILES) {
            File f = new File(dir, name);
            if (!f.exists() || !f.isFile() || f.length() == 0L) return false;
        }
        return true;
    }

    private static void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteRecursive(c);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    private static String readAll(InputStream is) throws Exception {
        if (is == null) return "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
            return sb.toString();
        }
    }

    private static String sha256Hex(File file) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream is = new BufferedInputStream(new FileInputStream(file))) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) != -1) {
                md.update(buf, 0, n);
            }
        }
        byte[] digest = md.digest();
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format(Locale.US, "%02x", b));
        }
        return sb.toString();
    }

    private static String stripV(String s) {
        if (s == null) return "";
        String t = s.trim();
        if (t.startsWith("v") || t.startsWith("V")) return t.substring(1);
        return t;
    }

    public static int compareVersion(String a, String b) {
        String[] pa = stripV(a).split("\\.");
        String[] pb = stripV(b).split("\\.");
        int len = Math.max(pa.length, pb.length);
        for (int i = 0; i < len; i++) {
            int va = i < pa.length ? parseIntSafe(pa[i]) : 0;
            int vb = i < pb.length ? parseIntSafe(pb[i]) : 0;
            if (va != vb) return Integer.compare(va, vb);
        }
        return 0;
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }
}

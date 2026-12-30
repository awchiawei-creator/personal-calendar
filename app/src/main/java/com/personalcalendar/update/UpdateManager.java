package com.personalcalendar.update;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import androidx.core.content.FileProvider;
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
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UpdateManager {
    private static final String LATEST_RELEASE_API =
            "https://api.github.com/repos/awchiawei-creator/wannianli-almanac/releases/latest";

    private final ExecutorService io = Executors.newSingleThreadExecutor();

    public interface Callback {
        void onStatus(String message);
        void onNoUpdate(String currentVersion);
        void onUpdateAvailable(String latestTag, String apkUrl, String apkName, String shaUrl, String releaseNotes);
        void onError(String error);
    }

    private static HttpURLConnection openGet(String urlStr, String userAgent, int connectMs, int readMs) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setInstanceFollowRedirects(true);
        conn.setRequestProperty("Accept", "application/vnd.github+json");
        conn.setRequestProperty("User-Agent", userAgent);
        conn.setConnectTimeout(connectMs);
        conn.setReadTimeout(readMs);
        return conn;
    }

    public void cleanupOldApks(Context context) {
        if (context == null) return;
        final Context appCtx = context.getApplicationContext();
        io.execute(() -> {
            try {
                File dir = appCtx.getExternalFilesDir("updates");
                deleteApksInDir(dir);
            } catch (Exception ignored) {
            }
        });
    }

    private static void deleteApksInDir(File dir) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f != null && f.isFile() && f.getName().toLowerCase(Locale.US).endsWith(".apk")) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
    }

    public void checkLatest(String currentVersionName, Callback cb) {
        io.execute(() -> {
            HttpURLConnection conn = null;
            try {
                String ua = "WannianliAlmanac-Android/" + (currentVersionName != null ? currentVersionName : "13.18");
                conn = openGet(LATEST_RELEASE_API, ua, 12000, 12000);
                int code = conn.getResponseCode();
                String body = readAll(code >= 400 ? conn.getErrorStream() : conn.getInputStream());
                if (code < 200 || code >= 300) {
                    cb.onError("检查更新失败 (HTTP " + code + ")");
                    return;
                }

                JSONObject obj = new JSONObject(body);
                String tagName = obj.optString("tag_name", "").trim();
                String remoteVer = tagName.startsWith("v") || tagName.startsWith("V") ? tagName.substring(1) : tagName;

                if (compareVersion(remoteVer, currentVersionName) <= 0) {
                    cb.onNoUpdate(currentVersionName);
                    return;
                }

                String apkUrl = null, apkName = null, shaUrl = null;
                String bestApkUrl = null, bestApkName = null;
                String expectedPrefix = "personal-wannianli-almanac-" + tagName;
                JSONArray assets = obj.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject a = assets.getJSONObject(i);
                        String name = a.optString("name", "");
                        String dl = a.optString("browser_download_url", "");
                        if (name.endsWith(".apk")) {
                            if (name.startsWith(expectedPrefix)) {
                                bestApkName = name;
                                bestApkUrl = dl;
                            } else if (bestApkName == null && name.startsWith("personal-wannianli-almanac-")) {
                                bestApkName = name;
                                bestApkUrl = dl;
                            }
                            apkName = name;
                            apkUrl = dl;
                        } else if ("SHA256SUMS.txt".equals(name)) {
                            shaUrl = dl;
                        }
                    }
                }
                if (bestApkName != null && bestApkUrl != null) {
                    apkName = bestApkName;
                    apkUrl = bestApkUrl;
                }

                if (apkUrl == null || shaUrl == null) {
                    cb.onError("Release 缺少 APK 或 SHA256SUMS.txt");
                    return;
                }
                String releaseNotes = sanitizeReleaseNotes(obj.optString("body", ""));
                cb.onUpdateAvailable(tagName, apkUrl, apkName, shaUrl, releaseNotes);
            } catch (Exception e) {
                cb.onError("检查更新失败：" + e.getMessage());
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    public void downloadVerifyAndInstall(Activity activity, String apkUrl, String apkName, String shaUrl, Callback cb) {
        io.execute(() -> {
            try {
                File dir = new File(activity.getExternalFilesDir("updates"), "");
                if (!dir.exists() && !dir.mkdirs()) {
                    cb.onError("无法创建更新目录");
                    return;
                }
                // 下载新安装包前，先清理残留的旧 APK
                deleteApksInDir(dir);

                cb.onStatus("正在下载校验清单...");
                String sumsText = fetchText(shaUrl);
                String expectedSha = parseShaForFile(sumsText, apkName);
                if (expectedSha == null) {
                    cb.onError("SHA256SUMS.txt 中未找到 " + apkName);
                    return;
                }

                cb.onStatus("正在下载 " + apkName + "...");
                File apkFile = new File(dir, apkName);
                downloadToFile(apkUrl, apkFile);

                cb.onStatus("正在校验 SHA-256...");
                String actualSha = sha256Hex(apkFile);
                if (!expectedSha.equalsIgnoreCase(actualSha)) {
                    apkFile.delete();
                    cb.onError("校验失败，文件可能损坏或被篡改");
                    return;
                }

                activity.runOnUiThread(() -> installApk(activity, apkFile));
            } catch (Exception e) {
                cb.onError("更新失败：" + e.getMessage());
            }
        });
    }

    private void installApk(Activity activity, File apkFile) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!activity.getPackageManager().canRequestPackageInstalls()) {
                Intent permIntent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + activity.getPackageName()));
                activity.startActivity(permIntent);
                return;
            }
        }
        Uri uri = FileProvider.getUriForFile(
                activity,
                activity.getPackageName() + ".fileprovider",
                apkFile
        );
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/vnd.android.package-archive");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(intent);
    }

    private static String fetchText(String urlStr) throws Exception {
        HttpURLConnection conn = openGet(urlStr, "WannianliAlmanac-Android/13.18", 12000, 12000);
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) throw new Exception("HTTP " + code);
            return readAll(conn.getInputStream());
        } finally {
            conn.disconnect();
        }
    }

    private static String readAll(InputStream is) throws Exception {
        if (is == null) return "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append('\n');
            return sb.toString();
        }
    }

    private static void downloadToFile(String urlStr, File out) throws Exception {
        HttpURLConnection conn = openGet(urlStr, "WannianliAlmanac-Android/13.18", 15000, 35000);
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) throw new Exception("HTTP " + code);
            try (BufferedInputStream in = new BufferedInputStream(conn.getInputStream());
                 FileOutputStream fos = new FileOutputStream(out)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) fos.write(buf, 0, n);
            }
        } finally {
            conn.disconnect();
        }
    }

    private static String parseShaForFile(String sumsText, String fileName) {
        for (String line : sumsText.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            String[] parts = trimmed.split("\\s+");
            if (parts.length >= 2) {
                String target = parts[1].replaceFirst("^\\*", "");
                if (fileName.equals(target)) return parts[0].toLowerCase(Locale.US);
            }
        }
        return null;
    }

    private static String sha256Hex(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = fis.read(buf)) != -1) digest.update(buf, 0, n);
        }
        byte[] hash = digest.digest();
        StringBuilder sb = new StringBuilder(hash.length * 2);
        for (byte b : hash) sb.append(String.format(Locale.US, "%02x", b));
        return sb.toString();
    }

    private static int compareVersion(String a, String b) {
        String[] pa = a.split("\\.");
        String[] pb = b.split("\\.");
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
            return Integer.parseInt(s.replaceAll("\\D.*", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private static String sanitizeReleaseNotes(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "• 优化使用体验并修复已知问题。";
        }
        String[] lines = raw.replace("\r\n", "\n").split("\n");
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            String s = line.trim();
            if (s.isEmpty()) continue;
            if (s.startsWith("本次上传") || s.startsWith("### 本次上传")) break;
            String lower = s.toLowerCase(Locale.US);
            if (lower.contains("full changelog") || lower.contains("what's changed")
                    || lower.contains("compare/") || s.startsWith("http://") || s.startsWith("https://")) {
                continue;
            }
            // Strip inline markdown links/URLs
            s = s.replaceAll("https?://\\S+", "").trim();
            if (s.isEmpty()) continue;
            // Strip markdown headings & bold
            s = s.replaceAll("^#{1,6}\\s*", "");
            s = s.replace("**", "").trim();
            if (s.isEmpty() || s.equals("---") || s.equals("更新内容：")) continue;
            if (s.startsWith("- ") || s.startsWith("* ")) {
                s = "• " + s.substring(2).trim();
            } else if (!s.startsWith("•")) {
                s = "• " + s;
            }
            if (sb.length() > 0) sb.append('\n');
            sb.append(s);
            if (sb.length() >= 580) break;
        }
        String out = sb.toString().trim();
        if (out.isEmpty()) {
            return "• 优化使用体验并修复已知问题。";
        }
        if (out.length() > 600) {
            out = out.substring(0, 600).trim() + "...";
        }
        return out;
    }
}
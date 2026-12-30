package com.personal.calendar;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

public class HolidayStore {
    private static final String PREFS_NAME = "calendar_holiday_prefs";
    private static final String KEY_MY_HOLIDAYS_JSON = "my_holidays_json";
    private static final String KEY_HOLIDAY_URL = "holiday_json_url";
    private static final String KEY_THEME_MODE = "theme_mode";
    private static final String KEY_REGION_MODE = "region_mode";
    private static final String KEY_WEEK_START = "week_start";
    private static final String KEY_WIDGET_OPACITY = "widget_opacity";
    private static final String KEY_HOLIDAY_STATE = "holiday_state";
    private static final String KEY_COUNTDOWNS_JSON = "countdowns_json";
    private static final String TAG = "HolidayStore";

    public static class CnHoliday {
        public final String type; // "rest" or "work"
        public final String shortLabel;

        public CnHoliday(String type, String shortLabel) {
            this.type = type;
            this.shortLabel = shortLabel;
        }
    }

    private static void putCnRange(Map<String, CnHoliday> map, int year, int month, int startDay, int endDay, String type, String label) {
        for (int d = startDay; d <= endDay; d++) {
            String key = String.format(Locale.US, "%04d-%02d-%02d", year, month, d);
            map.put(key, new CnHoliday(type, label));
        }
    }

    // 将马来西亚官方 API 返回的马来文/英文假期名统一转为中文
    public static String localizeMyHoliday(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.isEmpty()) return "";

        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) > 127) {
                return s;
            }
        }

        String lower = s.toLowerCase(Locale.US);
        boolean isReplacement = lower.contains("cuti ganti")
                || lower.contains("replacement")
                || lower.contains("in lieu")
                || lower.contains("observed");
        boolean isExtra = lower.contains("cuti tambahan")
                || lower.contains("additional holiday");

        String daySuffix = "";
        if (lower.contains("hari kedua") || lower.contains("second day")
                || lower.contains("day 2") || lower.contains("2nd day") || lower.contains("kedua")) {
            daySuffix = "(次日)";
        } else if (lower.contains("hari ketiga") || lower.contains("third day")
                || lower.contains("day 3") || lower.contains("3rd day") || lower.contains("ketiga")) {
            daySuffix = "(第三日)";
        }

        String base = null;
        if (lower.contains("tahun baru cina") || lower.contains("tahun baharu cina")
                || lower.contains("chinese new year") || lower.matches(".*\bcny\b.*")) {
            base = "农历新年";
        } else if (lower.contains("awal ramadan") || lower.contains("awal ramadhan")
                || lower.contains("first day of ramadan") || lower.contains("ramadan starts")) {
            base = "斋戒月首日";
        } else if (lower.contains("malam krismas") || lower.contains("christmas eve")
                || lower.contains("cuti hari natal")) {
            base = "平安夜";
        } else if (lower.contains("krismas") || lower.contains("christmas") || lower.contains("hari natal")) {
            base = "圣诞节";
        } else if (lower.contains("thaipusam")) {
            base = "大宝森节";
        } else if (lower.contains("aidilfitri") || lower.contains("hari raya puasa")
                || lower.contains("eid al-fitr") || lower.contains("eid-ul-fitr")) {
            base = "开斋节";
        } else if (lower.contains("aidiladha") || lower.contains("hari raya haji")
                || lower.contains("hari raya korban") || lower.contains("eid al-adha") || lower.contains("eid-ul-adha")) {
            base = "哈芝节";
        } else if (lower.contains("wesak") || lower.contains("vesak")) {
            base = "卫塞节";
        } else if (lower.contains("deepavali") || lower.contains("dipavali") || lower.contains("diwali")) {
            base = "屠妖节";
        } else if (lower.contains("awal muharram") || lower.contains("maal hijrah")
                || lower.contains("islamic new year") || lower.contains("tahun baru islam")
                || lower.contains("tahun baharu islam")) {
            base = "回历新年";
        } else if (lower.contains("maulidur rasul") || lower.contains("prophet muhammad")
                || lower.contains("prophet's birthday") || lower.contains("mawlid")) {
            base = "先知诞辰";
        } else if (lower.contains("pekerja") || lower.contains("labour day")
                || lower.contains("labor day") || lower.contains("workers' day") || lower.contains("workers day")) {
            base = "劳动节";
        } else if (lower.contains("pengisytiharan")) {
            base = "独立宣布日";
        } else if (lower.contains("george town") || lower.contains("georgetown")
                || lower.contains("tapak warisan dunia")) {
            base = "乔治市世遗日";
        } else if (lower.contains("sarawak")) {
            base = "砂拉越日";
        } else if (lower.contains("kebangsaan") || lower.contains("merdeka")
                || lower.contains("national day") || lower.contains("independence day")) {
            base = "国庆日";
        } else if (lower.contains("hari malaysia") || lower.contains("malaysia day")) {
            base = "马来西亚日";
        } else if (lower.contains("almarhum sultan iskandar") || lower.contains("hari hol johor")
                || lower.contains("hari hol of johor")) {
            base = "已故柔佛苏丹忌日";
        } else if (lower.contains("almarhum sultan ahmad shah") || lower.contains("hari hol pahang")) {
            base = "彭亨苏丹忌日";
        } else if (lower.contains("hari hol")) {
            base = "苏丹忌日";
        } else if (lower.contains("yang di-pertuan agong") || lower.contains("ydp agong")
                || lower.contains("agong")) {
            base = "国家元首诞辰";
        } else if (lower.contains("sultan johor") || lower.contains("sultan of johor")) {
            base = "柔佛苏丹诞辰";
        } else if (lower.contains("yang di-pertuan besar") || lower.contains("ydpb")) {
            base = "森州统治者诞辰";
        } else if (lower.contains("raja perlis") || lower.contains("raja of perlis")) {
            base = "玻璃市拉惹诞辰";
        } else if (lower.contains("pertabalan sultan terengganu")) {
            base = "登州苏丹登基日";
        } else if (lower.contains("sultan terengganu") || lower.contains("sultan of terengganu")) {
            base = "登嘉楼苏丹诞辰";
        } else if (lower.contains("sultan kedah") || lower.contains("sultan of kedah")) {
            base = "吉打苏丹诞辰";
        } else if (lower.contains("sultan kelantan") || lower.contains("sultan of kelantan")) {
            base = "吉兰丹苏丹诞辰";
        } else if (lower.contains("sultan pahang") || lower.contains("sultan of pahang")) {
            base = "彭亨苏丹诞辰";
        } else if (lower.contains("sultan perak") || lower.contains("sultan of perak")) {
            base = "霹雳苏丹诞辰";
        } else if (lower.contains("sultan selangor") || lower.contains("sultan of selangor")) {
            base = "雪兰莪苏丹诞辰";
        } else if (lower.contains("keputeraan sultan") || lower.contains("sultan's birthday")) {
            base = "苏丹诞辰";
        } else if (lower.contains("yang di-pertua negeri")) {
            base = "州元首诞辰";
        } else if (lower.contains("wilayah persekutuan") || lower.contains("federal territory")) {
            base = "联邦直辖区日";
        } else if (lower.contains("nuzul al-quran") || lower.contains("nuzul quran")) {
            base = "古兰经降世日";
        } else if (lower.contains("israk dan mikraj") || lower.contains("isra")) {
            base = "夜行登霄节";
        } else if (lower.contains("good friday") || lower.contains("jumaat agung")) {
            base = "耶稣受难日";
        } else if (lower.contains("kaamatan") || lower.contains("menuai") || lower.contains("harvest festival")) {
            base = "丰收节";
        } else if (lower.contains("gawai")) {
            base = "达雅丰收节";
        } else if (lower.contains("arafah")) {
            base = "阿拉法日";
        } else if (lower.contains("tahun baru") || lower.contains("tahun baharu") || lower.contains("new year")) {
            base = "元旦";
        }

        if (base != null) {
            String out = base + daySuffix;
            if (isReplacement) out += "(补假)";
            else if (isExtra) out += "(额外假)";
            return out;
        }

        String cleaned = s;
        String[] prefixes = {
                "cuti ganti ", "cuti tambahan ", "cuti umum ", "cuti ",
                "perayaan ", "hari ulang tahun ", "hari ", "ulang tahun ", "rasmi ", "the "
        };
        boolean changed = true;
        while (changed) {
            changed = false;
            String cl = cleaned.toLowerCase(Locale.US);
            for (String p : prefixes) {
                if (cl.startsWith(p) && cleaned.length() > p.length()) {
                    cleaned = cleaned.substring(p.length()).trim();
                    changed = true;
                    break;
                }
            }
        }
        return cleaned.isEmpty() ? s : cleaned;
    }

    // 2026-2027 中国法定节假日及调休（国务院办公厅通知）
    public static Map<String, CnHoliday> getDefaultCnHolidays() {
        Map<String, CnHoliday> map = new HashMap<>();

        putCnRange(map, 2026, 1, 1, 3, "rest", "元旦休");
        map.put("2026-01-04", new CnHoliday("work", "调休班"));
        putCnRange(map, 2026, 2, 15, 23, "rest", "春节休");
        map.put("2026-02-14", new CnHoliday("work", "调休班"));
        map.put("2026-02-28", new CnHoliday("work", "调休班"));
        putCnRange(map, 2026, 4, 4, 6, "rest", "清明休");
        putCnRange(map, 2026, 5, 1, 5, "rest", "劳动休");
        map.put("2026-05-09", new CnHoliday("work", "调休班"));
        putCnRange(map, 2026, 6, 19, 21, "rest", "端午休");
        putCnRange(map, 2026, 9, 25, 27, "rest", "中秋休");
        putCnRange(map, 2026, 10, 1, 7, "rest", "国庆休");
        map.put("2026-09-20", new CnHoliday("work", "调休班"));
        map.put("2026-10-10", new CnHoliday("work", "调休班"));

        putCnRange(map, 2027, 1, 1, 3, "rest", "元旦休");
        putCnRange(map, 2027, 2, 5, 13, "rest", "春节休");
        map.put("2027-01-31", new CnHoliday("work", "调休班"));
        map.put("2027-02-14", new CnHoliday("work", "调休班"));
        putCnRange(map, 2027, 4, 3, 5, "rest", "清明休");
        putCnRange(map, 2027, 5, 1, 5, "rest", "劳动休");
        map.put("2027-05-08", new CnHoliday("work", "调休班"));
        map.put("2027-06-09", new CnHoliday("rest", "端午休"));
        map.put("2027-09-15", new CnHoliday("rest", "中秋休"));
        putCnRange(map, 2027, 10, 1, 7, "rest", "国庆休");
        map.put("2027-09-26", new CnHoliday("work", "调休班"));
        map.put("2027-10-09", new CnHoliday("work", "调休班"));

        return map;
    }

    // 默认内置的 2026-2027 马来西亚假期作为离线保底
    public static Map<String, String> getDefaultMyHolidays() {
        Map<String, String> map = new HashMap<>();
        map.put("2026-02-01", "大宝森节");
        map.put("2026-02-17", "农历新年");
        map.put("2026-02-18", "农历新年(次日)");
        map.put("2026-02-19", "斋戒月首日");
        map.put("2026-03-21", "开斋节");
        map.put("2026-03-22", "开斋节(次日)");
        map.put("2026-03-23", "柔佛苏丹诞辰");
        map.put("2026-05-01", "劳动节");
        map.put("2026-05-27", "哈芝节");
        map.put("2026-05-31", "卫塞节");
        map.put("2026-06-01", "国家元首诞辰");
        map.put("2026-06-17", "回历新年");
        map.put("2026-07-21", "已故柔佛苏丹忌日");
        map.put("2026-08-25", "先知诞辰");
        map.put("2026-08-31", "国庆日");
        map.put("2026-09-16", "马来西亚日");
        map.put("2026-11-08", "屠妖节");
        map.put("2026-12-25", "圣诞节");

        map.put("2027-01-22", "大宝森节");
        map.put("2027-02-06", "农历新年");
        map.put("2027-02-07", "农历新年(次日)");
        map.put("2027-02-08", "斋戒月首日");
        map.put("2027-03-10", "开斋节");
        map.put("2027-03-11", "开斋节(次日)");
        map.put("2027-03-23", "柔佛苏丹诞辰");
        map.put("2027-05-01", "劳动节");
        map.put("2027-05-17", "哈芝节");
        map.put("2027-05-20", "卫塞节");
        map.put("2027-06-06", "回历新年");
        map.put("2027-06-07", "国家元首诞辰");
        map.put("2027-07-11", "已故柔佛苏丹忌日");
        map.put("2027-08-15", "先知诞辰");
        map.put("2027-08-31", "国庆日");
        map.put("2027-09-16", "马来西亚日");
        map.put("2027-10-28", "屠妖节");
        map.put("2027-12-25", "圣诞节");
        return map;
    }

    public static Map<String, String> getMyHolidays(Context context) {
        Map<String, String> map = getDefaultMyHolidays();
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY_MY_HOLIDAYS_JSON, null);
        if (raw != null && !raw.isEmpty()) {
            try {
                JSONObject obj = new JSONObject(raw);
                if (obj.has("data") && obj.optJSONArray("data") != null) {
                    JSONArray arr = obj.getJSONArray("data");
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject item = arr.optJSONObject(i);
                        if (item != null) {
                            String d = item.optString("date", "").trim();
                            String n = item.optString("name", "").trim();
                            if (!d.isEmpty() && !n.isEmpty()) {
                                map.put(d, localizeMyHoliday(n));
                            }
                        }
                    }
                } else {
                    JSONObject myObj = obj.has("my") ? obj.getJSONObject("my") : obj;
                    Iterator<String> keys = myObj.keys();
                    while (keys.hasNext()) {
                        String k = keys.next();
                        String v = myObj.optString(k, "").trim();
                        if (!v.isEmpty()) {
                            map.put(k, localizeMyHoliday(v));
                        }
                    }
                }
            } catch (Exception e) {
                Log.w(TAG, "Failed to parse cached holidays", e);
            }
        }
        return map;
    }

    public static String getMyHolidaysJson(Context context) {
        JSONObject obj = new JSONObject();
        for (Map.Entry<String, String> e : getMyHolidays(context).entrySet()) {
            try {
                obj.put(e.getKey(), e.getValue());
            } catch (Exception ignored) {}
        }
        return obj.toString();
    }

    public static void saveMyHolidaysJson(Context context, String jsonStr) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_MY_HOLIDAYS_JSON, jsonStr)
                .apply();
    }

    public static String getHolidayUrl(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_HOLIDAY_URL, "");
    }

    public static void setHolidayUrl(Context context, String url) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_HOLIDAY_URL, url == null ? "" : url.trim())
                .apply();
    }

    public static String getThemeMode(Context context) {
        String mode = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_THEME_MODE, "auto");
        if ("light".equals(mode) || "dark".equals(mode) || "auto".equals(mode)) {
            return mode;
        }
        return "auto";
    }

    public static void setThemeMode(Context context, String mode) {
        String safe = ("light".equals(mode) || "dark".equals(mode)) ? mode : "auto";
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_THEME_MODE, safe)
                .apply();
    }

    public static String getRegionMode(Context context) {
        String region = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_REGION_MODE, "both");
        if ("both".equals(region) || "my".equals(region) || "cn".equals(region)) {
            return region;
        }
        return "both";
    }

    public static void setRegionMode(Context context, String region) {
        String safe = ("my".equals(region) || "cn".equals(region)) ? region : "both";
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_REGION_MODE, safe)
                .apply();
    }

    public static int getWeekStart(Context context) {
        int val = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_WEEK_START, 1);
        return (val == 0) ? 0 : 1;
    }

    public static void setWeekStart(Context context, int weekStart) {
        int safe = (weekStart == 0) ? 0 : 1;
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_WEEK_START, safe)
                .apply();
    }

    public static String fetchAndSave(Context context, String urlString) {
        if (urlString == null || !urlString.startsWith("http")) {
            return "ERROR:无效的网址";
        }
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlString);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setRequestMethod("GET");
            int code = conn.getResponseCode();
            if (code != 200) {
                return "ERROR:HTTP " + code;
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
            br.close();
            String body = sb.toString();
            JSONObject obj = new JSONObject(body);
            JSONObject normalized = new JSONObject();
            int count = 0;
            if (obj.has("data") && obj.optJSONArray("data") != null) {
                JSONArray arr = obj.getJSONArray("data");
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject item = arr.optJSONObject(i);
                    if (item != null) {
                        String d = item.optString("date", "").trim();
                        String n = item.optString("name", "").trim();
                        if (!d.isEmpty() && !n.isEmpty()) {
                            normalized.put(d, localizeMyHoliday(n));
                            count++;
                        }
                    }
                }
            } else {
                JSONObject myObj = obj.has("my") ? obj.getJSONObject("my") : obj;
                Iterator<String> keys = myObj.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    String v = myObj.optString(k, "").trim();
                    if (!v.isEmpty()) {
                        normalized.put(k, localizeMyHoliday(v));
                        count++;
                    }
                }
            }
            if (count == 0) {
                return "ERROR:JSON中没有找到假期数据";
            }
            JSONObject wrapper = new JSONObject();
            wrapper.put("my", normalized);
            saveMyHolidaysJson(context, wrapper.toString());
            setHolidayUrl(context, urlString);
            return "OK:" + count;
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        } finally {
            if (conn != null) conn.disconnect();
        }
    }


    public static String getWidgetOpacity(Context context) {
        String val = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_WIDGET_OPACITY, "solid");
        if ("translucent".equals(val) || "transparent".equals(val) || "solid".equals(val)) {
            return val;
        }
        return "solid";
    }

    public static void setWidgetOpacity(Context context, String mode) {
        String safe = ("translucent".equals(mode) || "transparent".equals(mode)) ? mode : "solid";
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_WIDGET_OPACITY, safe)
                .apply();
    }

    public static int resolveWidgetBgRes(Context context, boolean isDark) {
        String op = getWidgetOpacity(context);
        if ("transparent".equals(op)) {
            return isDark ? R.drawable.widget_bg_dark_transparent : R.drawable.widget_bg_light_transparent;
        }
        if ("translucent".equals(op)) {
            return isDark ? R.drawable.widget_bg_dark_translucent : R.drawable.widget_bg_light_translucent;
        }
        return isDark ? R.drawable.widget_bg_dark : R.drawable.widget_bg_light;
    }


    public static String getHolidayState(Context context) {
        String val = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_HOLIDAY_STATE, "JHR");
        if (val == null || val.trim().isEmpty()) return "JHR";
        return val.trim().toUpperCase(java.util.Locale.US);
    }

    public static void setHolidayState(Context context, String state) {
        String safe = (state != null && !state.trim().isEmpty())
                ? state.trim().toUpperCase(java.util.Locale.US)
                : "JHR";
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_HOLIDAY_STATE, safe)
                .apply();
    }

    public static String getCountdownsJson(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return sp.getString(KEY_COUNTDOWNS_JSON, "[]");
    }

    public static void saveCountdownsJson(Context context, String json) {
        SharedPreferences sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_COUNTDOWNS_JSON, json != null ? json : "[]").apply();
    }
}
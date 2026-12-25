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
import java.util.Map;

public class HolidayStore {
    private static final String PREFS_NAME = "calendar_holiday_prefs";
    private static final String KEY_MY_HOLIDAYS_JSON = "my_holidays_json";
    private static final String KEY_HOLIDAY_URL = "holiday_json_url";
    private static final String KEY_THEME_MODE = "theme_mode";
    private static final String KEY_REGION_MODE = "region_mode";
    private static final String KEY_WEEK_START = "week_start";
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
            String key = String.format(java.util.Locale.US, "%04d-%02d-%02d", year, month, d);
            map.put(key, new CnHoliday(type, label));
        }
    }

    // 2026-2027 中国法定节假日及调休（国务院办公厅通知）
    public static Map<String, CnHoliday> getDefaultCnHolidays() {
        Map<String, CnHoliday> map = new HashMap<>();

        // 2026 年（国办发明电〔2025〕7号）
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

        // 2027 年（国办发明电〔2026〕10号）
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
        map.put("2027-10-28", "屠妖节(预估)");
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
                                map.put(d, n);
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
                            map.put(k, v);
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
            JSONObject myObj = obj.has("my") ? obj.getJSONObject("my") : obj;
            if (myObj.length() == 0) {
                return "ERROR:JSON中没有找到假期数据";
            }
            saveMyHolidaysJson(context, body);
            setHolidayUrl(context, urlString);
            return "OK:" + myObj.length();
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}

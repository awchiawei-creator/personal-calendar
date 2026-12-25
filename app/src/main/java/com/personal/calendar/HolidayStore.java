package com.personal.calendar;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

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
    private static final String TAG = "HolidayStore";

    // 默认内置的 2026-2027 马来西亚（柔佛）假期作为离线保底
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
                    org.json.JSONArray arr = obj.getJSONArray("data");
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
                sb.append(line).append('
');
            }
            br.close();
            String body = sb.toString();
            // Validate JSON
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

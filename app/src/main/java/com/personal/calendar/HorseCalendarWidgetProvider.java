package com.personal.calendar;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.icu.util.ChineseCalendar;
import android.view.View;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class HorseCalendarWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_PREV_MONTH = "com.personal.calendar.ACTION_HORSE_PREV_MONTH";
    public static final String ACTION_NEXT_MONTH = "com.personal.calendar.ACTION_HORSE_NEXT_MONTH";
    public static final String ACTION_TODAY = "com.personal.calendar.ACTION_HORSE_TODAY";
    public static final String ACTION_REFRESH_HORSE_WIDGET = "com.personal.calendar.ACTION_REFRESH_HORSE_WIDGET";

    private static final String PREFS = "widget_horse_prefs";
    private static final String KEY_OFFSET_YEAR = "view_year";
    private static final String KEY_OFFSET_MONTH = "view_month";
    private static final String KEY_LAST_TODAY = "last_today_key";

    private static final int SUB_TYPE_LUNAR = 0;
    private static final int SUB_TYPE_SOLAR_TERM = 1;
    private static final int SUB_TYPE_FESTIVAL = 2;

    private static final java.util.TimeZone CHINA_JAVA_TZ = java.util.TimeZone.getTimeZone("Asia/Shanghai");
    private static final android.icu.util.TimeZone CHINA_ICU_TZ = android.icu.util.TimeZone.getTimeZone("Asia/Shanghai");

    private static final String[] WEEK_ZH = {"周日", "周一", "周二", "周三", "周四", "周五", "周六"};
    private static final String[] WEEK_EN = {"SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT"};
    private static final int[] WEEK_BG_RES = {
            R.drawable.widget_horse_wk_0,
            R.drawable.widget_horse_wk_1,
            R.drawable.widget_horse_wk_2,
            R.drawable.widget_horse_wk_3,
            R.drawable.widget_horse_wk_4,
            R.drawable.widget_horse_wk_5,
            R.drawable.widget_horse_wk_6
    };
    private static final int[] WEEK_BG_RES_DARK = {
            R.drawable.widget_horse_wk_0_dark,
            R.drawable.widget_horse_wk_1_dark,
            R.drawable.widget_horse_wk_2_dark,
            R.drawable.widget_horse_wk_3_dark,
            R.drawable.widget_horse_wk_4_dark,
            R.drawable.widget_horse_wk_5_dark,
            R.drawable.widget_horse_wk_6_dark
    };
    private static final int[] WEEK_TEXT_DARK = {
            0xFFF87171, 0xFF86EFAC, 0xFF93C5FD, 0xFFD8B4FE, 0xFFF9A8D4, 0xFFFDBA74, 0xFFA5B4FC
    };

    private static boolean isDarkTheme(Context context) {
        String mode = HolidayStore.getThemeMode(context);
        if ("dark".equals(mode)) return true;
        if ("light".equals(mode)) return false;
        int nightMask = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return nightMask == Configuration.UI_MODE_NIGHT_YES;
    }

    private static final int[] WK_BOX_IDS = {
            R.id.hwk_0, R.id.hwk_1, R.id.hwk_2, R.id.hwk_3, R.id.hwk_4, R.id.hwk_5, R.id.hwk_6
    };
    private static final int[] WK_ZH_IDS = {
            R.id.hwk_zh_0, R.id.hwk_zh_1, R.id.hwk_zh_2, R.id.hwk_zh_3, R.id.hwk_zh_4, R.id.hwk_zh_5, R.id.hwk_zh_6
    };
    private static final int[] WK_EN_IDS = {
            R.id.hwk_en_0, R.id.hwk_en_1, R.id.hwk_en_2, R.id.hwk_en_3, R.id.hwk_en_4, R.id.hwk_en_5, R.id.hwk_en_6
    };

    private static final int[][] CELL_IDS = {
            {R.id.hc_0_0, R.id.hc_0_1, R.id.hc_0_2, R.id.hc_0_3, R.id.hc_0_4, R.id.hc_0_5},
            {R.id.hc_1_0, R.id.hc_1_1, R.id.hc_1_2, R.id.hc_1_3, R.id.hc_1_4, R.id.hc_1_5},
            {R.id.hc_2_0, R.id.hc_2_1, R.id.hc_2_2, R.id.hc_2_3, R.id.hc_2_4, R.id.hc_2_5},
            {R.id.hc_3_0, R.id.hc_3_1, R.id.hc_3_2, R.id.hc_3_3, R.id.hc_3_4, R.id.hc_3_5},
            {R.id.hc_4_0, R.id.hc_4_1, R.id.hc_4_2, R.id.hc_4_3, R.id.hc_4_4, R.id.hc_4_5},
            {R.id.hc_5_0, R.id.hc_5_1, R.id.hc_5_2, R.id.hc_5_3, R.id.hc_5_4, R.id.hc_5_5},
            {R.id.hc_6_0, R.id.hc_6_1, R.id.hc_6_2, R.id.hc_6_3, R.id.hc_6_4, R.id.hc_6_5}
    };

    private static final int[][] NUM_IDS = {
            {R.id.hn_0_0, R.id.hn_0_1, R.id.hn_0_2, R.id.hn_0_3, R.id.hn_0_4, R.id.hn_0_5},
            {R.id.hn_1_0, R.id.hn_1_1, R.id.hn_1_2, R.id.hn_1_3, R.id.hn_1_4, R.id.hn_1_5},
            {R.id.hn_2_0, R.id.hn_2_1, R.id.hn_2_2, R.id.hn_2_3, R.id.hn_2_4, R.id.hn_2_5},
            {R.id.hn_3_0, R.id.hn_3_1, R.id.hn_3_2, R.id.hn_3_3, R.id.hn_3_4, R.id.hn_3_5},
            {R.id.hn_4_0, R.id.hn_4_1, R.id.hn_4_2, R.id.hn_4_3, R.id.hn_4_4, R.id.hn_4_5},
            {R.id.hn_5_0, R.id.hn_5_1, R.id.hn_5_2, R.id.hn_5_3, R.id.hn_5_4, R.id.hn_5_5},
            {R.id.hn_6_0, R.id.hn_6_1, R.id.hn_6_2, R.id.hn_6_3, R.id.hn_6_4, R.id.hn_6_5}
    };

    private static final int[][] SUB_IDS = {
            {R.id.hs_0_0, R.id.hs_0_1, R.id.hs_0_2, R.id.hs_0_3, R.id.hs_0_4, R.id.hs_0_5},
            {R.id.hs_1_0, R.id.hs_1_1, R.id.hs_1_2, R.id.hs_1_3, R.id.hs_1_4, R.id.hs_1_5},
            {R.id.hs_2_0, R.id.hs_2_1, R.id.hs_2_2, R.id.hs_2_3, R.id.hs_2_4, R.id.hs_2_5},
            {R.id.hs_3_0, R.id.hs_3_1, R.id.hs_3_2, R.id.hs_3_3, R.id.hs_3_4, R.id.hs_3_5},
            {R.id.hs_4_0, R.id.hs_4_1, R.id.hs_4_2, R.id.hs_4_3, R.id.hs_4_4, R.id.hs_4_5},
            {R.id.hs_5_0, R.id.hs_5_1, R.id.hs_5_2, R.id.hs_5_3, R.id.hs_5_4, R.id.hs_5_5},
            {R.id.hs_6_0, R.id.hs_6_1, R.id.hs_6_2, R.id.hs_6_3, R.id.hs_6_4, R.id.hs_6_5}
    };

    private static final String[] LUNAR_MONTHS = {
            "正月", "二月", "三月", "四月", "五月", "六月",
            "七月", "八月", "九月", "十月", "冬月", "腊月"
    };

    private static final String[] LUNAR_DAYS = {
            "", "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
            "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
            "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"
    };

    private static final String[] SOLAR_TERMS = {
            "小寒", "大寒", "立春", "雨水", "惊蛰", "春分",
            "清明", "谷雨", "立夏", "小满", "芒种", "夏至",
            "小暑", "大暑", "立秋", "处暑", "白露", "秋分",
            "寒露", "霜降", "立冬", "小雪", "大雪", "冬至"
    };

    private static final double[] ST_C_20 = {
            6.11, 20.84, 4.6295, 19.4599, 6.3826, 21.4155,
            5.59, 20.888, 6.318, 21.86, 6.5, 22.2,
            7.928, 23.65, 8.35, 23.95, 8.44, 23.822,
            9.098, 24.218, 8.218, 23.08, 7.9, 22.6
    };

    private static final double[] ST_C_21 = {
            5.4055, 20.12, 3.87, 18.73, 5.63, 20.646,
            4.81, 20.1, 5.52, 21.04, 5.678, 21.37,
            7.108, 22.83, 7.5, 23.13, 7.646, 23.042,
            8.318, 23.438, 7.438, 22.36, 7.18, 21.94
    };

    private static final Map<String, String> SOLAR_FESTIVALS = new HashMap<>();
    private static final Map<String, String> LUNAR_FESTIVALS = new HashMap<>();
    private static final Map<Integer, Map<String, String>> SOLAR_TERM_CACHE = new ConcurrentHashMap<>();

    static {
        SOLAR_FESTIVALS.put("1-1", "元旦");
        SOLAR_FESTIVALS.put("2-14", "情人节");
        SOLAR_FESTIVALS.put("3-8", "妇女节");
        SOLAR_FESTIVALS.put("5-1", "劳动节");
        SOLAR_FESTIVALS.put("6-1", "儿童节");
        SOLAR_FESTIVALS.put("10-1", "国庆节");
        SOLAR_FESTIVALS.put("12-25", "圣诞节");

        LUNAR_FESTIVALS.put("1-1", "春节");
        LUNAR_FESTIVALS.put("1-15", "元宵节");
        LUNAR_FESTIVALS.put("5-5", "端午节");
        LUNAR_FESTIVALS.put("7-7", "七夕");
        LUNAR_FESTIVALS.put("7-15", "中元节");
        LUNAR_FESTIVALS.put("8-15", "中秋节");
        LUNAR_FESTIVALS.put("9-9", "重阳节");
        LUNAR_FESTIVALS.put("12-8", "腊八节");
        LUNAR_FESTIVALS.put("12-23", "北小年");
        LUNAR_FESTIVALS.put("12-24", "南小年");
    }

    private static class LunarCellInfo {
        final String text;
        final int type;
        LunarCellInfo(String text, int type) {
            this.text = text;
            this.type = type;
        }
    }

    private static Map<String, String> getSolarTermsForYear(int year) {
        Map<String, String> cached = SOLAR_TERM_CACHE.get(year);
        if (cached != null) return cached;
        Map<String, String> map = new HashMap<>();
        double[] cArr = (year >= 2000) ? ST_C_21 : ST_C_20;
        int y = year % 100;
        for (int i = 0; i < 24; i++) {
            int m = i / 2;
            int day = (int) Math.floor(y * 0.2422 + cArr[i]) - Math.floorDiv(y - 1, 4);
            if (year >= 2000) {
                if (i == 0 && year == 2019) day -= 1;
                if (i == 1 && year == 2082) day += 1;
                if (i == 3 && year == 2026) day -= 1;
                if (i == 10 && year == 2008) day += 1;
                if (i == 16 && year == 2026) day = 7;
            }
            String key = String.format(Locale.US, "%04d-%02d-%02d", year, m + 1, day);
            map.put(key, SOLAR_TERMS[i]);
        }
        SOLAR_TERM_CACHE.put(year, map);
        return map;
    }

    private static LunarCellInfo getLunarCellInfo(int y, int m, int d, Calendar probeCal, ChineseCalendar lunarCal) {
        probeCal.clear();
        probeCal.set(y, m, d, 12, 0, 0);
        lunarCal.setTimeInMillis(probeCal.getTimeInMillis());
        int lMonthIdx = lunarCal.get(android.icu.util.Calendar.MONTH);
        int lDay = lunarCal.get(android.icu.util.Calendar.DAY_OF_MONTH);
        boolean isLeap = lunarCal.get(android.icu.util.Calendar.IS_LEAP_MONTH) == 1;

        probeCal.add(Calendar.DAY_OF_MONTH, 1);
        lunarCal.setTimeInMillis(probeCal.getTimeInMillis());
        boolean isEve = (lunarCal.get(android.icu.util.Calendar.IS_LEAP_MONTH) == 0)
                && (lunarCal.get(android.icu.util.Calendar.MONTH) == 0)
                && (lunarCal.get(android.icu.util.Calendar.DAY_OF_MONTH) == 1);

        int lMonthNum = lMonthIdx + 1;
        String monthName = (lMonthIdx >= 0 && lMonthIdx < 12) ? LUNAR_MONTHS[lMonthIdx] : (lMonthNum + "月");
        String monthText = isLeap ? ("闰" + monthName) : monthName;
        String dayText = (lDay >= 1 && lDay < LUNAR_DAYS.length) ? LUNAR_DAYS[lDay] : String.valueOf(lDay);

        String lFest = "";
        if (!isLeap) {
            if (isEve) lFest = "除夕";
            else {
                String found = LUNAR_FESTIVALS.get(lMonthNum + "-" + lDay);
                if (found != null) lFest = found;
            }
        }
        String sFest = SOLAR_FESTIVALS.get((m + 1) + "-" + d);
        if (sFest == null) sFest = "";
        String key = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
        String solarTerm = getSolarTermsForYear(y).get(key);
        if (solarTerm == null) solarTerm = "";

        String fest = !lFest.isEmpty() ? lFest : sFest;
        if (!fest.isEmpty()) return new LunarCellInfo(fest, SUB_TYPE_FESTIVAL);
        if (!solarTerm.isEmpty()) return new LunarCellInfo(solarTerm, SUB_TYPE_SOLAR_TERM);
        return new LunarCellInfo(lDay == 1 ? monthText : dayText, SUB_TYPE_LUNAR);
    }

    private static String shortenMyHoliday(String hol) {
        String localized = HolidayStore.localizeMyHoliday(hol);
        String shortHol = localized
                .replace("(次日)", "")
                .replace("(第三日)", "")
                .replace("(预估)", "")
                .replace("(补假)", "")
                .replace("(额外假)", "")
                .trim();
        if ("农历新年".equals(shortHol)) return "新年";
        if ("大宝森节".equals(shortHol)) return "大宝森";
        if ("柔佛苏丹诞辰".equals(shortHol)) return "苏丹诞";
        if ("已故柔佛苏丹忌日".equals(shortHol)) return "苏丹忌";
        if ("国家元首诞辰".equals(shortHol)) return "元首诞";
        if ("斋戒月首日".equals(shortHol)) return "斋戒月";
        if ("马来西亚日".equals(shortHol)) return "大马日";
        if ("回历新年".equals(shortHol)) return "回历年";
        if ("先知诞辰".equals(shortHol)) return "先知诞";
        if ("夜行登霄节".equals(shortHol)) return "登霄节";
        if (shortHol.length() > 3) {
            boolean ascii = true;
            for (int k = 0; k < shortHol.length(); k++) {
                if (shortHol.charAt(k) > 127) { ascii = false; break; }
            }
            return ascii ? shortHol.replaceAll("\\s+", "").substring(0, Math.min(5, shortHol.replaceAll("\\s+", "").length())) : shortHol.substring(0, 3);
        }
        return shortHol;
    }

    private static String formatTodayKey(Calendar cal) {
        return String.format(Locale.US, "%04d-%02d-%02d",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
    }

    private static void syncRolloverIfNewDay(SharedPreferences prefs, Calendar today) {
        String todayKey = formatTodayKey(today);
        if (!todayKey.equals(prefs.getString(KEY_LAST_TODAY, ""))) {
            prefs.edit()
                    .putString(KEY_LAST_TODAY, todayKey)
                    .putInt(KEY_OFFSET_YEAR, today.get(Calendar.YEAR))
                    .putInt(KEY_OFFSET_MONTH, today.get(Calendar.MONTH))
                    .apply();
        }
    }

    public static void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        if (manager == null) return;
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, HorseCalendarWidgetProvider.class));
        if (ids == null) return;
        for (int id : ids) {
            updateWidget(context, manager, id);
        }
    }

    private static PendingIntent makeBroadcast(Context context, String action, int reqCode) {
        Intent i = new Intent(context, HorseCalendarWidgetProvider.class);
        i.setAction(action);
        return PendingIntent.getBroadcast(context, reqCode, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateWidget(context, manager, id);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent.getAction();
        if (action == null) return;

        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Calendar today = Calendar.getInstance();

        if (ACTION_PREV_MONTH.equals(action)) {
            syncRolloverIfNewDay(prefs, today);
            int y = prefs.getInt(KEY_OFFSET_YEAR, today.get(Calendar.YEAR));
            int m = prefs.getInt(KEY_OFFSET_MONTH, today.get(Calendar.MONTH)) - 1;
            if (m < 0) { m = 11; y -= 1; }
            prefs.edit().putString(KEY_LAST_TODAY, formatTodayKey(today)).putInt(KEY_OFFSET_YEAR, y).putInt(KEY_OFFSET_MONTH, m).apply();
            refreshAll(context);
        } else if (ACTION_NEXT_MONTH.equals(action)) {
            syncRolloverIfNewDay(prefs, today);
            int y = prefs.getInt(KEY_OFFSET_YEAR, today.get(Calendar.YEAR));
            int m = prefs.getInt(KEY_OFFSET_MONTH, today.get(Calendar.MONTH)) + 1;
            if (m > 11) { m = 0; y += 1; }
            prefs.edit().putString(KEY_LAST_TODAY, formatTodayKey(today)).putInt(KEY_OFFSET_YEAR, y).putInt(KEY_OFFSET_MONTH, m).apply();
            refreshAll(context);
        } else if (ACTION_TODAY.equals(action)) {
            prefs.edit().putString(KEY_LAST_TODAY, formatTodayKey(today))
                    .putInt(KEY_OFFSET_YEAR, today.get(Calendar.YEAR))
                    .putInt(KEY_OFFSET_MONTH, today.get(Calendar.MONTH)).apply();
            refreshAll(context);
        } else if (
                ACTION_REFRESH_HORSE_WIDGET.equals(action)
                        || MonthCalendarWidgetProvider.ACTION_REFRESH_WIDGET.equals(action)
                        || Intent.ACTION_DATE_CHANGED.equals(action)
                        || Intent.ACTION_TIME_CHANGED.equals(action)
                        || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                        || Intent.ACTION_BOOT_COMPLETED.equals(action)
                        || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)
        ) {
            refreshAll(context);
        }
    }

    private static void updateWidget(Context context, AppWidgetManager manager, int widgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_horse_calendar);
        String regionMode = "my";
        int weekStart = HolidayStore.getWeekStart(context);

        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Calendar today = Calendar.getInstance();
        syncRolloverIfNewDay(prefs, today);
        int tY = today.get(Calendar.YEAR);
        int tM = today.get(Calendar.MONTH);
        int tD = today.get(Calendar.DAY_OF_MONTH);

        int viewYear = prefs.getInt(KEY_OFFSET_YEAR, tY);
        int viewMonth = prefs.getInt(KEY_OFFSET_MONTH, tM);

        boolean isDark = isDarkTheme(context);
        views.setInt(R.id.horseWidgetRoot, "setBackgroundResource", isDark ? R.drawable.widget_horse_bg_dark : R.drawable.widget_horse_bg);
        views.setTextColor(R.id.horseWidgetTitle, Color.parseColor(isDark ? "#F3F4F6" : "#0F172A"));
        views.setTextColor(R.id.horseWidgetPrev, Color.parseColor(isDark ? "#D4D4D8" : "#334155"));
        views.setTextColor(R.id.horseWidgetNext, Color.parseColor(isDark ? "#D4D4D8" : "#334155"));
        views.setInt(R.id.horseWidgetToday, "setBackgroundResource", isDark ? R.drawable.widget_horse_cell_today_dark : R.drawable.widget_horse_cell_today);
        views.setTextColor(R.id.horseWidgetToday, Color.parseColor(isDark ? "#F87171" : "#1D4ED8"));
        views.setTextViewText(R.id.horseWidgetTitle, String.format(Locale.CHINA, "%d年%d月", viewYear, viewMonth + 1));
        views.setOnClickPendingIntent(R.id.horseWidgetPrev, makeBroadcast(context, ACTION_PREV_MONTH, 501));
        views.setOnClickPendingIntent(R.id.horseWidgetNext, makeBroadcast(context, ACTION_NEXT_MONTH, 502));
        views.setOnClickPendingIntent(R.id.horseWidgetToday, makeBroadcast(context, ACTION_TODAY, 503));

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        openIntent.putExtra(MainActivity.EXTRA_TARGET_TAB, "calendar");
        PendingIntent openPi = PendingIntent.getActivity(context, 600, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.horseWidgetRoot, openPi);
        views.setOnClickPendingIntent(R.id.horseWidgetTitle, openPi);

        int[] order = (weekStart == 1) ? new int[]{1, 2, 3, 4, 5, 6, 0} : new int[]{0, 1, 2, 3, 4, 5, 6};
        int colorSun = Color.parseColor(isDark ? "#F87171" : "#DC2626");
        int colorSat = Color.parseColor(isDark ? "#93C5FD" : "#1D4ED8");
        int colorNormal = Color.parseColor(isDark ? "#F3F4F6" : "#1E293B");
        int colorSub = Color.parseColor(isDark ? "#A1A1AA" : "#475569");
        int colorAccentRed = Color.parseColor(isDark ? "#FB923C" : "#B91C1C");
        int colorHolidayNum = Color.parseColor(isDark ? "#FDE047" : "#DC2626");
        int colorHolidaySub = Color.parseColor(isDark ? "#FEF08A" : "#B91C1C");

        for (int r = 0; r < 7; r++) {
            int dow = order[r];
            views.setInt(WK_BOX_IDS[r], "setBackgroundResource", isDark ? WEEK_BG_RES_DARK[dow] : WEEK_BG_RES[dow]);
            views.setTextViewText(WK_ZH_IDS[r], WEEK_ZH[dow]);
            views.setTextViewText(WK_EN_IDS[r], WEEK_EN[dow]);
            int wkColor = isDark ? WEEK_TEXT_DARK[dow] : ((dow == 0) ? colorSun : (dow == 6 ? colorSat : colorNormal));
            views.setTextColor(WK_ZH_IDS[r], wkColor);
            views.setTextColor(WK_EN_IDS[r], wkColor);
        }

        Calendar first = Calendar.getInstance();
        first.set(viewYear, viewMonth, 1);
        int firstDow = first.get(Calendar.DAY_OF_WEEK);
        int offset = (weekStart == 1)
                ? ((firstDow == Calendar.SUNDAY) ? 6 : (firstDow - Calendar.MONDAY))
                : (firstDow - Calendar.SUNDAY);
        int daysInMonth = first.getActualMaximum(Calendar.DAY_OF_MONTH);
        int numWeeks = (int) Math.ceil((offset + daysInMonth) / 7.0);

        Calendar start = (Calendar) first.clone();
        start.add(Calendar.DAY_OF_MONTH, -offset);

        Map<String, String> myHolidays = HolidayStore.getMyHolidays(context);
        Map<String, HolidayStore.CnHoliday> cnHolidays = HolidayStore.getDefaultCnHolidays();
        Calendar probeCal = Calendar.getInstance(CHINA_JAVA_TZ);
        ChineseCalendar lunarCal = new ChineseCalendar();
        lunarCal.setTimeZone(CHINA_ICU_TZ);

        for (int r = 0; r < 7; r++) {
            int dow = order[r];
            for (int w = 0; w < 6; w++) {
                if (w >= numWeeks) {
                    views.setViewVisibility(CELL_IDS[r][w], View.GONE);
                    continue;
                }
                views.setViewVisibility(CELL_IDS[r][w], View.VISIBLE);

                Calendar d = (Calendar) start.clone();
                d.add(Calendar.DAY_OF_MONTH, w * 7 + r);
                int y = d.get(Calendar.YEAR);
                int m = d.get(Calendar.MONTH);
                int day = d.get(Calendar.DAY_OF_MONTH);
                boolean inMonth = (y == viewYear && m == viewMonth);

                if (!inMonth) {
                    views.setInt(CELL_IDS[r][w], "setBackgroundResource", isDark ? R.drawable.widget_horse_cell_empty_dark : R.drawable.widget_horse_cell_empty);
                    views.setTextViewText(NUM_IDS[r][w], "");
                    views.setTextViewText(SUB_IDS[r][w], "");
                    views.setOnClickPendingIntent(CELL_IDS[r][w], openPi);
                    continue;
                }

                String key = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, day);
                boolean isToday = (y == tY && m == tM && day == tD);
                String myHol = ("my".equals(regionMode) || "both".equals(regionMode)) ? myHolidays.get(key) : null;
                HolidayStore.CnHoliday cnHol = ("cn".equals(regionMode) || "both".equals(regionMode)) ? cnHolidays.get(key) : null;
                boolean isHoliday = (myHol != null) || (cnHol != null && "rest".equals(cnHol.type));
                LunarCellInfo lunarInfo = getLunarCellInfo(y, m, day, probeCal, lunarCal);

                String subText;
                int subColor;
                if (myHol != null) {
                    subText = shortenMyHoliday(myHol);
                    subColor = colorHolidaySub;
                } else if (cnHol != null) {
                    subText = cnHol.shortLabel;
                    subColor = "rest".equals(cnHol.type) ? colorHolidaySub : colorNormal;
                } else {
                    subText = lunarInfo.text;
                    subColor = (lunarInfo.type == SUB_TYPE_FESTIVAL || lunarInfo.type == SUB_TYPE_SOLAR_TERM)
                            ? colorAccentRed : colorSub;
                }

                int numColor = isHoliday ? colorHolidayNum : (dow == 0 ? colorSun : (dow == 6 ? colorSat : colorNormal));
                if (isToday) {
                    views.setInt(CELL_IDS[r][w], "setBackgroundResource", isDark ? R.drawable.widget_horse_cell_today_dark : R.drawable.widget_horse_cell_today);
                    numColor = isDark ? colorSun : colorSat;
                } else if (isHoliday) {
                    views.setInt(CELL_IDS[r][w], "setBackgroundResource", isDark ? R.drawable.widget_horse_cell_holiday_dark : R.drawable.widget_horse_cell_holiday);
                } else {
                    views.setInt(CELL_IDS[r][w], "setBackgroundResource", isDark ? R.drawable.widget_horse_cell_bg_dark : R.drawable.widget_horse_cell_bg);
                }

                views.setTextViewText(NUM_IDS[r][w], String.valueOf(day));
                views.setTextColor(NUM_IDS[r][w], numColor);
                views.setTextViewText(SUB_IDS[r][w], subText);
                views.setTextColor(SUB_IDS[r][w], subColor);

                Intent dayIntent = new Intent(context, MainActivity.class);
                dayIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                dayIntent.putExtra(MainActivity.EXTRA_TARGET_TAB, "calendar");
                dayIntent.putExtra(MainActivity.EXTRA_TARGET_DATE, key);
                PendingIntent dayPi = PendingIntent.getActivity(context, 700 + r * 6 + w, dayIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                views.setOnClickPendingIntent(CELL_IDS[r][w], dayPi);
            }
        }

        manager.updateAppWidget(widgetId, views);
    }
}

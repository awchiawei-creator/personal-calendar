package com.personal.calendar;

import android.app.AlarmManager;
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
import android.os.Build;
import android.view.View;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MonthCalendarWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_PREV_MONTH = "com.personal.calendar.ACTION_PREV_MONTH";
    public static final String ACTION_NEXT_MONTH = "com.personal.calendar.ACTION_NEXT_MONTH";
    public static final String ACTION_TODAY = "com.personal.calendar.ACTION_TODAY";
    public static final String ACTION_REFRESH_WIDGET = "com.personal.calendar.ACTION_REFRESH_WIDGET";
    public static final String ACTION_MIDNIGHT_UPDATE = "com.personal.calendar.ACTION_MIDNIGHT_UPDATE";

    private static final String PREFS = "widget_month_prefs";
    private static final String KEY_OFFSET_YEAR = "view_year";
    private static final String KEY_OFFSET_MONTH = "view_month";
    private static final String KEY_LAST_TODAY = "last_today_key";
    private static final int REQ_MIDNIGHT_ALARM = 301;

    private static final int SUB_TYPE_LUNAR = 0;
    private static final int SUB_TYPE_SOLAR_TERM = 1;
    private static final int SUB_TYPE_FESTIVAL = 2;

    private static final java.util.TimeZone CHINA_JAVA_TZ = java.util.TimeZone.getTimeZone("Asia/Shanghai");
    private static final android.icu.util.TimeZone CHINA_ICU_TZ = android.icu.util.TimeZone.getTimeZone("Asia/Shanghai");

    private static final String[] WEEK_NAMES = {"日", "一", "二", "三", "四", "五", "六"};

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
        SOLAR_FESTIVALS.put("3-12", "植树节");
        SOLAR_FESTIVALS.put("4-1", "愚人节");
        SOLAR_FESTIVALS.put("5-1", "劳动节");
        SOLAR_FESTIVALS.put("5-4", "青年节");
        SOLAR_FESTIVALS.put("6-1", "儿童节");
        SOLAR_FESTIVALS.put("7-1", "建党节");
        SOLAR_FESTIVALS.put("8-1", "建军节");
        SOLAR_FESTIVALS.put("9-10", "教师节");
        SOLAR_FESTIVALS.put("10-1", "国庆节");
        SOLAR_FESTIVALS.put("10-31", "万圣夜");
        SOLAR_FESTIVALS.put("12-24", "平安夜");
        SOLAR_FESTIVALS.put("12-25", "圣诞节");

        LUNAR_FESTIVALS.put("1-1", "春节");
        LUNAR_FESTIVALS.put("1-15", "元宵节");
        LUNAR_FESTIVALS.put("2-2", "龙抬头");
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

    private static final int[] WEEK_HEADER_IDS = {
            R.id.w0, R.id.w1, R.id.w2, R.id.w3, R.id.w4, R.id.w5, R.id.w6
    };

    private static final int[] CELL_IDS = {
            R.id.c0, R.id.c1, R.id.c2, R.id.c3, R.id.c4, R.id.c5, R.id.c6,
            R.id.c7, R.id.c8, R.id.c9, R.id.c10, R.id.c11, R.id.c12, R.id.c13,
            R.id.c14, R.id.c15, R.id.c16, R.id.c17, R.id.c18, R.id.c19, R.id.c20,
            R.id.c21, R.id.c22, R.id.c23, R.id.c24, R.id.c25, R.id.c26, R.id.c27,
            R.id.c28, R.id.c29, R.id.c30, R.id.c31, R.id.c32, R.id.c33, R.id.c34,
            R.id.c35, R.id.c36, R.id.c37, R.id.c38, R.id.c39, R.id.c40, R.id.c41
    };

    private static final int[] NUM_IDS = {
            R.id.n0, R.id.n1, R.id.n2, R.id.n3, R.id.n4, R.id.n5, R.id.n6,
            R.id.n7, R.id.n8, R.id.n9, R.id.n10, R.id.n11, R.id.n12, R.id.n13,
            R.id.n14, R.id.n15, R.id.n16, R.id.n17, R.id.n18, R.id.n19, R.id.n20,
            R.id.n21, R.id.n22, R.id.n23, R.id.n24, R.id.n25, R.id.n26, R.id.n27,
            R.id.n28, R.id.n29, R.id.n30, R.id.n31, R.id.n32, R.id.n33, R.id.n34,
            R.id.n35, R.id.n36, R.id.n37, R.id.n38, R.id.n39, R.id.n40, R.id.n41
    };

    private static final int[] SUB_IDS = {
            R.id.s0, R.id.s1, R.id.s2, R.id.s3, R.id.s4, R.id.s5, R.id.s6,
            R.id.s7, R.id.s8, R.id.s9, R.id.s10, R.id.s11, R.id.s12, R.id.s13,
            R.id.s14, R.id.s15, R.id.s16, R.id.s17, R.id.s18, R.id.s19, R.id.s20,
            R.id.s21, R.id.s22, R.id.s23, R.id.s24, R.id.s25, R.id.s26, R.id.s27,
            R.id.s28, R.id.s29, R.id.s30, R.id.s31, R.id.s32, R.id.s33, R.id.s34,
            R.id.s35, R.id.s36, R.id.s37, R.id.s38, R.id.s39, R.id.s40, R.id.s41
    };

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
            if (isEve) {
                lFest = "除夕";
            } else {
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
        if (!fest.isEmpty()) {
            return new LunarCellInfo(fest, SUB_TYPE_FESTIVAL);
        }
        if (!solarTerm.isEmpty()) {
            return new LunarCellInfo(solarTerm, SUB_TYPE_SOLAR_TERM);
        }
        return new LunarCellInfo(lDay == 1 ? monthText : dayText, SUB_TYPE_LUNAR);
    }

    private static String formatTodayKey(Calendar cal) {
        return String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
        );
    }

    private static void syncRolloverIfNewDay(SharedPreferences prefs, Calendar today) {
        String todayKey = formatTodayKey(today);
        String lastToday = prefs.getString(KEY_LAST_TODAY, "");
        if (!todayKey.equals(lastToday)) {
            prefs.edit()
                    .putString(KEY_LAST_TODAY, todayKey)
                    .putInt(KEY_OFFSET_YEAR, today.get(Calendar.YEAR))
                    .putInt(KEY_OFFSET_MONTH, today.get(Calendar.MONTH))
                    .apply();
        }
    }

    private static PendingIntent makeMidnightAlarmIntent(Context context) {
        Intent i = new Intent(context, MonthCalendarWidgetProvider.class);
        i.setAction(ACTION_MIDNIGHT_UPDATE);
        return PendingIntent.getBroadcast(
                context,
                REQ_MIDNIGHT_ALARM,
                i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private static void cancelMidnightAlarm(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        am.cancel(makeMidnightAlarmIntent(context));
    }

    private static void scheduleMidnightAlarm(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, MonthCalendarWidgetProvider.class));
        if (ids == null || ids.length == 0) {
            cancelMidnightAlarm(context);
            return;
        }
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, 0);
        next.set(Calendar.MINUTE, 0);
        next.set(Calendar.SECOND, 2);
        next.set(Calendar.MILLISECOND, 0);
        next.add(Calendar.DAY_OF_MONTH, 1);

        PendingIntent pi = makeMidnightAlarmIntent(context);
        long triggerAt = next.getTimeInMillis();
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (am.canScheduleExactAlarms()) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
                }
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
            }
        } catch (SecurityException e) {
            try {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public void onEnabled(Context context) {
        super.onEnabled(context);
        scheduleMidnightAlarm(context);
    }

    @Override
    public void onDisabled(Context context) {
        super.onDisabled(context);
        cancelMidnightAlarm(context);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateWidget(context, manager, id);
        }
        scheduleMidnightAlarm(context);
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
            int year = prefs.getInt(KEY_OFFSET_YEAR, today.get(Calendar.YEAR));
            int month = prefs.getInt(KEY_OFFSET_MONTH, today.get(Calendar.MONTH));
            month -= 1;
            if (month < 0) { month = 11; year -= 1; }
            prefs.edit()
                    .putString(KEY_LAST_TODAY, formatTodayKey(today))
                    .putInt(KEY_OFFSET_YEAR, year)
                    .putInt(KEY_OFFSET_MONTH, month)
                    .apply();
            refreshAll(context);
        } else if (ACTION_NEXT_MONTH.equals(action)) {
            syncRolloverIfNewDay(prefs, today);
            int year = prefs.getInt(KEY_OFFSET_YEAR, today.get(Calendar.YEAR));
            int month = prefs.getInt(KEY_OFFSET_MONTH, today.get(Calendar.MONTH));
            month += 1;
            if (month > 11) { month = 0; year += 1; }
            prefs.edit()
                    .putString(KEY_LAST_TODAY, formatTodayKey(today))
                    .putInt(KEY_OFFSET_YEAR, year)
                    .putInt(KEY_OFFSET_MONTH, month)
                    .apply();
            refreshAll(context);
        } else if (ACTION_TODAY.equals(action)) {
            prefs.edit()
                    .putString(KEY_LAST_TODAY, formatTodayKey(today))
                    .putInt(KEY_OFFSET_YEAR, today.get(Calendar.YEAR))
                    .putInt(KEY_OFFSET_MONTH, today.get(Calendar.MONTH))
                    .apply();
            refreshAll(context);
            scheduleMidnightAlarm(context);
        } else if (
                ACTION_REFRESH_WIDGET.equals(action)
                        || ACTION_MIDNIGHT_UPDATE.equals(action)
                        || Intent.ACTION_DATE_CHANGED.equals(action)
                        || Intent.ACTION_TIME_CHANGED.equals(action)
                        || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                        || Intent.ACTION_BOOT_COMPLETED.equals(action)
                        || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)
                        || Intent.ACTION_CONFIGURATION_CHANGED.equals(action)
        ) {
            refreshAll(context);
            scheduleMidnightAlarm(context);
        }
    }

    private void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, MonthCalendarWidgetProvider.class));
        if (ids == null) return;
        for (int id : ids) {
            updateWidget(context, manager, id);
        }
    }

    private PendingIntent makeBroadcast(Context context, String action, int reqCode) {
        Intent i = new Intent(context, MonthCalendarWidgetProvider.class);
        i.setAction(action);
        return PendingIntent.getBroadcast(
                context, reqCode, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private boolean isDarkTheme(Context context) {
        String mode = HolidayStore.getThemeMode(context);
        if ("dark".equals(mode)) return true;
        if ("light".equals(mode)) return false;
        int nightMask = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return nightMask == Configuration.UI_MODE_NIGHT_YES;
    }

    private String shortenMyHoliday(String hol) {
        String localized = HolidayStore.localizeMyHoliday(hol);
        boolean isComp = localized.contains("(补假)");
        String shortHol = localized
                .replace("(次日)", "")
                .replace("(第三日)", "")
                .replace("(预估)", "")
                .replace("(补假)", "")
                .replace("(额外假)", "")
                .trim();

        if ("农历新年".equals(shortHol)) shortHol = "新年";
        else if ("大宝森节".equals(shortHol)) shortHol = "大宝森";
        else if ("柔佛苏丹诞辰".equals(shortHol)) shortHol = "苏丹诞";
        else if ("已故柔佛苏丹忌日".equals(shortHol)) shortHol = "苏丹忌";
        else if ("国家元首诞辰".equals(shortHol)) shortHol = "元首诞";
        else if ("斋戒月首日".equals(shortHol)) shortHol = "斋戒月";
        else if ("马来西亚日".equals(shortHol)) shortHol = "大马日";
        else if ("回历新年".equals(shortHol)) shortHol = "回历年";
        else if ("先知诞辰".equals(shortHol)) shortHol = "先知诞";
        else if ("古兰经降世日".equals(shortHol)) shortHol = "降世日";
        else if ("夜行登霄节".equals(shortHol)) shortHol = "登霄节";
        else if ("耶稣受难日".equals(shortHol)) shortHol = "受难日";
        else if ("达雅丰收节".equals(shortHol)) shortHol = "达雅节";
        else if ("联邦直辖区日".equals(shortHol)) shortHol = "直辖区";
        else if ("乔治市世遗日".equals(shortHol)) shortHol = "世遗日";
        else if ("独立宣布日".equals(shortHol)) shortHol = "宣布日";
        else if ("森州统治者诞辰".equals(shortHol)) shortHol = "森诞辰";
        else if ("玻璃市拉惹诞辰".equals(shortHol)) shortHol = "玻诞辰";
        else if ("登州苏丹登基日".equals(shortHol)) shortHol = "登基日";
        else if ("彭亨苏丹忌日".equals(shortHol)) shortHol = "彭忌日";

        boolean isAscii = true;
        for (int k = 0; k < shortHol.length(); k++) {
            if (shortHol.charAt(k) > 127) {
                isAscii = false;
                break;
            }
        }
        if (isAscii) {
            String compact = shortHol.replaceAll("\s+", "");
            if (compact.length() > 6) {
                compact = compact.substring(0, 6);
            }
            return compact;
        }
        if (isComp) {
            if (shortHol.length() >= 3) {
                return shortHol.substring(0, 2) + "补";
            }
            return shortHol + "补";
        }
        if (shortHol.length() > 3) {
            return shortHol.substring(0, 3);
        }
        return shortHol;
    }

    private void updateWidget(Context context, AppWidgetManager manager, int widgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_month_calendar);

        boolean isDark = isDarkTheme(context);
        String regionMode = "my";
        int weekStart = HolidayStore.getWeekStart(context);

        int bgRes = HolidayStore.resolveWidgetBgRes(context, isDark);
        int todayBgRes = isDark ? R.drawable.widget_today_bg_dark : R.drawable.widget_today_bg_light;
        int colorPrimaryText = Color.parseColor(isDark ? "#F5F5F7" : "#141517");
        int colorSub = Color.parseColor(isDark ? "#9CA3AF" : "#6B7280");
        int colorMutedText = Color.parseColor(isDark ? "#4B5563" : "#C0C5CE");
        int colorWeekend = Color.parseColor(isDark ? "#3B9EFF" : "#0D84FF");
        int colorPrimary = Color.parseColor(isDark ? "#3B9EFF" : "#0D84FF");
        int colorSolarTerm = Color.parseColor(isDark ? "#FBBF24" : "#D97706");
        int colorMyHoliday = Color.parseColor(isDark ? "#C4B5FD" : "#7C3AED");
        int colorCnRest = Color.parseColor(isDark ? "#34D399" : "#059669");
        int colorCnWork = Color.parseColor(isDark ? "#F87171" : "#DC2626");
        int colorTodayText = Color.WHITE;
        int colorTodaySub = Color.parseColor("#E6F2FF");

        views.setInt(R.id.widgetRoot, "setBackgroundResource", bgRes);
        views.setTextColor(R.id.widgetTitle, colorPrimaryText);
        views.setTextColor(R.id.widgetPrev, colorSub);
        views.setTextColor(R.id.widgetNext, colorSub);
        views.setTextColor(R.id.widgetToday, colorPrimary);

        int[] order = (weekStart == 1) ? new int[]{1, 2, 3, 4, 5, 6, 0} : new int[]{0, 1, 2, 3, 4, 5, 6};
        for (int i = 0; i < 7; i++) {
            int dayIdx = order[i];
            views.setTextViewText(WEEK_HEADER_IDS[i], WEEK_NAMES[dayIdx]);
            boolean wk = (dayIdx == 0 || dayIdx == 6);
            views.setTextColor(WEEK_HEADER_IDS[i], wk ? colorWeekend : colorSub);
        }

        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Calendar today = Calendar.getInstance();
        syncRolloverIfNewDay(prefs, today);
        int tY = today.get(Calendar.YEAR);
        int tM = today.get(Calendar.MONTH);
        int tD = today.get(Calendar.DAY_OF_MONTH);

        int viewYear = prefs.getInt(KEY_OFFSET_YEAR, tY);
        int viewMonth = prefs.getInt(KEY_OFFSET_MONTH, tM);

        views.setTextViewText(R.id.widgetTitle, String.format(Locale.CHINA, "%d年%d月", viewYear, viewMonth + 1));

        views.setOnClickPendingIntent(R.id.widgetPrev, makeBroadcast(context, ACTION_PREV_MONTH, 101));
        views.setOnClickPendingIntent(R.id.widgetNext, makeBroadcast(context, ACTION_NEXT_MONTH, 102));
        views.setOnClickPendingIntent(R.id.widgetToday, makeBroadcast(context, ACTION_TODAY, 103));

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        openIntent.putExtra(MainActivity.EXTRA_TARGET_TAB, "calendar");
        PendingIntent openPi = PendingIntent.getActivity(
                context, 200, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.widgetRoot, openPi);
        views.setOnClickPendingIntent(R.id.widgetTitle, openPi);

        Map<String, String> myHolidays = HolidayStore.getMyHolidays(context);
        Map<String, HolidayStore.CnHoliday> cnHolidays = HolidayStore.getDefaultCnHolidays();

        Calendar probeCal = Calendar.getInstance(CHINA_JAVA_TZ);
        ChineseCalendar lunarCal = new ChineseCalendar();
        lunarCal.setTimeZone(CHINA_ICU_TZ);

        Calendar first = Calendar.getInstance();
        first.set(viewYear, viewMonth, 1);
        int dow = first.get(Calendar.DAY_OF_WEEK);
        int offset = (weekStart == 1)
                ? ((dow == Calendar.SUNDAY) ? 6 : (dow - Calendar.MONDAY))
                : (dow - Calendar.SUNDAY);

        Calendar cursor = (Calendar) first.clone();
        cursor.add(Calendar.DAY_OF_MONTH, -offset);

        for (int i = 0; i < 42; i++) {
            int y = cursor.get(Calendar.YEAR);
            int m = cursor.get(Calendar.MONTH);
            int d = cursor.get(Calendar.DAY_OF_MONTH);
            int curDow = cursor.get(Calendar.DAY_OF_WEEK);

            boolean isCurrentMonth = (y == viewYear && m == viewMonth);
            boolean isToday = (y == tY && m == tM && d == tD);
            boolean isWeekend = (curDow == Calendar.SATURDAY || curDow == Calendar.SUNDAY);

            String key = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
            String myHol = ("my".equals(regionMode) || "both".equals(regionMode)) ? myHolidays.get(key) : null;
            HolidayStore.CnHoliday cnHol = ("cn".equals(regionMode) || "both".equals(regionMode)) ? cnHolidays.get(key) : null;
            LunarCellInfo lunarInfo = getLunarCellInfo(y, m, d, probeCal, lunarCal);

            String subText;
            int subColor;
            if (myHol != null) {
                subText = shortenMyHoliday(myHol);
                subColor = colorMyHoliday;
            } else if (cnHol != null) {
                subText = cnHol.shortLabel;
                subColor = "rest".equals(cnHol.type) ? colorCnRest : colorCnWork;
            } else {
                subText = lunarInfo.text;
                if (lunarInfo.type == SUB_TYPE_FESTIVAL) {
                    subColor = colorPrimary;
                } else if (lunarInfo.type == SUB_TYPE_SOLAR_TERM) {
                    subColor = colorSolarTerm;
                } else {
                    subColor = colorSub;
                }
            }

            views.setTextViewText(NUM_IDS[i], String.valueOf(d));
            views.setTextViewText(SUB_IDS[i], subText);
            views.setViewVisibility(SUB_IDS[i], View.VISIBLE);

            if (isToday) {
                views.setInt(CELL_IDS[i], "setBackgroundResource", todayBgRes);
                views.setTextColor(NUM_IDS[i], colorTodayText);
                views.setTextColor(SUB_IDS[i], colorTodaySub);
            } else if (myHol != null && isCurrentMonth) {
                views.setInt(CELL_IDS[i], "setBackgroundResource", isDark ? R.drawable.widget_horse_cell_holiday_dark : R.drawable.widget_horse_cell_holiday);
                views.setTextColor(NUM_IDS[i], Color.parseColor("#DC2626"));
                views.setTextColor(SUB_IDS[i], Color.parseColor("#B91C1C"));
            } else {
                views.setInt(CELL_IDS[i], "setBackgroundResource", 0);
                if (!isCurrentMonth) {
                    views.setTextColor(NUM_IDS[i], colorMutedText);
                    views.setTextColor(SUB_IDS[i], colorMutedText);
                } else {
                    views.setTextColor(NUM_IDS[i], isWeekend ? colorWeekend : colorPrimaryText);
                    views.setTextColor(SUB_IDS[i], subColor);
                }
            }

            Intent dayIntent = new Intent(context, MainActivity.class);
            dayIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            dayIntent.putExtra(MainActivity.EXTRA_TARGET_TAB, "calendar");
            dayIntent.putExtra(MainActivity.EXTRA_TARGET_DATE, key);
            PendingIntent dayPi = PendingIntent.getActivity(
                    context, 400 + i, dayIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            views.setOnClickPendingIntent(CELL_IDS[i], dayPi);
            cursor.add(Calendar.DAY_OF_MONTH, 1);
        }

        manager.updateAppWidget(widgetId, views);
    }
}

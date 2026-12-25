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
import android.view.View;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.Locale;
import java.util.Map;

public class MonthCalendarWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_PREV_MONTH = "com.personal.calendar.ACTION_PREV_MONTH";
    public static final String ACTION_NEXT_MONTH = "com.personal.calendar.ACTION_NEXT_MONTH";
    public static final String ACTION_TODAY = "com.personal.calendar.ACTION_TODAY";
    public static final String ACTION_REFRESH_WIDGET = "com.personal.calendar.ACTION_REFRESH_WIDGET";

    private static final String PREFS = "widget_month_prefs";
    private static final String KEY_OFFSET_YEAR = "view_year";
    private static final String KEY_OFFSET_MONTH = "view_month";

    private static final String[] WEEK_NAMES = {"日", "一", "二", "三", "四", "五", "六"};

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
        int year = prefs.getInt(KEY_OFFSET_YEAR, today.get(Calendar.YEAR));
        int month = prefs.getInt(KEY_OFFSET_MONTH, today.get(Calendar.MONTH));

        if (ACTION_PREV_MONTH.equals(action)) {
            month -= 1;
            if (month < 0) { month = 11; year -= 1; }
            prefs.edit().putInt(KEY_OFFSET_YEAR, year).putInt(KEY_OFFSET_MONTH, month).apply();
            refreshAll(context);
        } else if (ACTION_NEXT_MONTH.equals(action)) {
            month += 1;
            if (month > 11) { month = 0; year += 1; }
            prefs.edit().putInt(KEY_OFFSET_YEAR, year).putInt(KEY_OFFSET_MONTH, month).apply();
            refreshAll(context);
        } else if (ACTION_TODAY.equals(action)) {
            prefs.edit()
                .putInt(KEY_OFFSET_YEAR, today.get(Calendar.YEAR))
                .putInt(KEY_OFFSET_MONTH, today.get(Calendar.MONTH))
                .apply();
            refreshAll(context);
        } else if (ACTION_REFRESH_WIDGET.equals(action) || Intent.ACTION_CONFIGURATION_CHANGED.equals(action)) {
            refreshAll(context);
        }
    }

    private void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, MonthCalendarWidgetProvider.class));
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
            // 未知外文假期：绝不截断成 "Hari"，压缩空白后取最多 6 个有意义字符
            String compact = shortHol.replaceAll("\\s+", "");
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
        String regionMode = HolidayStore.getRegionMode(context); // "both" | "my" | "cn"
        int weekStart = HolidayStore.getWeekStart(context); // 1=周一, 0=周日

        // 主题配色：纯黑小米风（深色） / 纯白（浅色） + 蓝字周末
        int bgRes = isDark ? R.drawable.widget_bg_dark : R.drawable.widget_bg_light;
        int todayBgRes = isDark ? R.drawable.widget_today_bg_dark : R.drawable.widget_today_bg_light;
        int colorPrimaryText = Color.parseColor(isDark ? "#F5F5F7" : "#141517");
        int colorSub = Color.parseColor(isDark ? "#9CA3AF" : "#6B7280");
        int colorMutedText = Color.parseColor(isDark ? "#4B5563" : "#C0C5CE");
        int colorWeekend = Color.parseColor(isDark ? "#3B9EFF" : "#0D84FF");
        int colorPrimary = Color.parseColor(isDark ? "#3B9EFF" : "#0D84FF");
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
        int tY = today.get(Calendar.YEAR);
        int tM = today.get(Calendar.MONTH);
        int tD = today.get(Calendar.DAY_OF_MONTH);

        int viewYear = prefs.getInt(KEY_OFFSET_YEAR, tY);
        int viewMonth = prefs.getInt(KEY_OFFSET_MONTH, tM);

        views.setTextViewText(R.id.widgetTitle, String.format(Locale.CHINA, "%d年%d月", viewYear, viewMonth + 1));

        // 按钮事件
        views.setOnClickPendingIntent(R.id.widgetPrev, makeBroadcast(context, ACTION_PREV_MONTH, 101));
        views.setOnClickPendingIntent(R.id.widgetNext, makeBroadcast(context, ACTION_NEXT_MONTH, 102));
        views.setOnClickPendingIntent(R.id.widgetToday, makeBroadcast(context, ACTION_TODAY, 103));

        // 点击标题或卡片打开 App
        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(
            context, 200, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.widgetRoot, openPi);
        views.setOnClickPendingIntent(R.id.widgetTitle, openPi);

        // 读取马来西亚与中国假期
        Map<String, String> myHolidays = HolidayStore.getMyHolidays(context);
        Map<String, HolidayStore.CnHoliday> cnHolidays = HolidayStore.getDefaultCnHolidays();

        Calendar first = Calendar.getInstance();
        first.set(viewYear, viewMonth, 1);
        int dow = first.get(Calendar.DAY_OF_WEEK); // Sun=1, Mon=2 ... Sat=7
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

            String subText = "";
            int subColor = colorMutedText;
            if (myHol != null) {
                subText = shortenMyHoliday(myHol);
                subColor = colorMyHoliday;
            } else if (cnHol != null) {
                subText = cnHol.shortLabel;
                subColor = "rest".equals(cnHol.type) ? colorCnRest : colorCnWork;
            }

            views.setTextViewText(NUM_IDS[i], String.valueOf(d));

            if (isToday) {
                views.setInt(CELL_IDS[i], "setBackgroundResource", todayBgRes);
                views.setTextColor(NUM_IDS[i], colorTodayText);
                views.setTextColor(SUB_IDS[i], colorTodaySub);
                views.setTextViewText(SUB_IDS[i], !subText.isEmpty() ? subText : "今天");
                views.setViewVisibility(SUB_IDS[i], View.VISIBLE);
            } else {
                views.setInt(CELL_IDS[i], "setBackgroundResource", 0);
                if (!isCurrentMonth) {
                    views.setTextColor(NUM_IDS[i], colorMutedText);
                } else if (isWeekend) {
                    views.setTextColor(NUM_IDS[i], colorWeekend);
                } else {
                    views.setTextColor(NUM_IDS[i], colorPrimaryText);
                }
                if (!subText.isEmpty()) {
                    views.setTextViewText(SUB_IDS[i], subText);
                    views.setTextColor(SUB_IDS[i], subColor);
                    views.setViewVisibility(SUB_IDS[i], View.VISIBLE);
                } else {
                    views.setTextViewText(SUB_IDS[i], "");
                    views.setViewVisibility(SUB_IDS[i], View.INVISIBLE);
                }
            }

            views.setOnClickPendingIntent(CELL_IDS[i], openPi);
            cursor.add(Calendar.DAY_OF_MONTH, 1);
        }

        manager.updateAppWidget(widgetId, views);
    }
}

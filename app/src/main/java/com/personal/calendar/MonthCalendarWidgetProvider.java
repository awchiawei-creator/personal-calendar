package com.personal.calendar;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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

    private static final int[] WD_IDS = {
        R.id.wd0, R.id.wd1, R.id.wd2, R.id.wd3, R.id.wd4, R.id.wd5, R.id.wd6
    };
    private static final String[] WEEK_LABELS = {"日", "一", "二", "三", "四", "五", "六"};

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
        } else if (ACTION_REFRESH_WIDGET.equals(action)) {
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

    private String shortenHolidayName(String raw) {
        String shortHol = raw.replace("(次日)", "").replace("(预估)", "").trim();
        boolean isAscii = true;
        for (int k = 0; k < shortHol.length(); k++) {
            if (shortHol.charAt(k) > 127) {
                isAscii = false;
                break;
            }
        }
        if (isAscii) {
            int sp = shortHol.indexOf(' ');
            if (sp > 0 && sp <= 6) {
                return shortHol.substring(0, sp);
            }
            return shortHol.length() > 6 ? shortHol.substring(0, 6) : shortHol;
        }
        return shortHol.length() > 3 ? shortHol.substring(0, 3) : shortHol;
    }

    private void updateWidget(Context context, AppWidgetManager manager, int widgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_month_calendar);

        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Calendar today = Calendar.getInstance();
        int tY = today.get(Calendar.YEAR);
        int tM = today.get(Calendar.MONTH);
        int tD = today.get(Calendar.DAY_OF_MONTH);

        int viewYear = prefs.getInt(KEY_OFFSET_YEAR, tY);
        int viewMonth = prefs.getInt(KEY_OFFSET_MONTH, tM);

        // 主题配色：auto 使用 @color/@drawable 原生跟随系统深浅色；dark/light 强制切换纯黑/纯白
        String themeMode = HolidayStore.getThemeMode(context);
        int bgRes;
        int todayBgRes;
        int colorPrimaryText;
        int colorSub;
        int colorMutedText;
        int colorWeekend;
        int colorHoliday;
        int colorWork;
        int colorPrimary;

        if ("dark".equals(themeMode)) {
            bgRes = R.drawable.widget_bg_dark;
            todayBgRes = R.drawable.widget_today_bg_dark;
            colorPrimaryText = Color.parseColor("#F3F4F6");
            colorSub = Color.parseColor("#8E95A2");
            colorMutedText = Color.parseColor("#42464F");
            colorWeekend = Color.parseColor("#4E92F8");
            colorHoliday = Color.parseColor("#4E92F8");
            colorWork = Color.parseColor("#F87171");
            colorPrimary = Color.parseColor("#3B82F6");
        } else if ("light".equals(themeMode)) {
            bgRes = R.drawable.widget_bg_light;
            todayBgRes = R.drawable.widget_today_bg_light;
            colorPrimaryText = Color.parseColor("#141517");
            colorSub = Color.parseColor("#6B7280");
            colorMutedText = Color.parseColor("#C0C5CE");
            colorWeekend = Color.parseColor("#2563EB");
            colorHoliday = Color.parseColor("#2563EB");
            colorWork = Color.parseColor("#DC2626");
            colorPrimary = Color.parseColor("#2563EB");
        } else {
            bgRes = R.drawable.widget_bg;
            todayBgRes = R.drawable.widget_today_bg;
            colorPrimaryText = context.getColor(R.color.widget_text);
            colorSub = context.getColor(R.color.widget_sub);
            colorMutedText = context.getColor(R.color.widget_muted);
            colorWeekend = context.getColor(R.color.widget_weekend);
            colorHoliday = context.getColor(R.color.widget_holiday);
            colorWork = context.getColor(R.color.widget_work);
            colorPrimary = context.getColor(R.color.widget_primary);
        }

        views.setInt(R.id.widgetRoot, "setBackgroundResource", bgRes);
        views.setTextViewText(R.id.widgetTitle, String.format(Locale.CHINA, "%d年%d月", viewYear, viewMonth + 1));
        views.setTextColor(R.id.widgetTitle, colorPrimaryText);
        views.setTextColor(R.id.widgetPrev, colorSub);
        views.setTextColor(R.id.widgetNext, colorSub);
        views.setTextColor(R.id.widgetToday, colorPrimary);

        views.setOnClickPendingIntent(R.id.widgetPrev, makeBroadcast(context, ACTION_PREV_MONTH, 101));
        views.setOnClickPendingIntent(R.id.widgetNext, makeBroadcast(context, ACTION_NEXT_MONTH, 102));
        views.setOnClickPendingIntent(R.id.widgetToday, makeBroadcast(context, ACTION_TODAY, 103));

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(
            context, 200, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.widgetTitle, openPi);

        int weekStart = HolidayStore.getWeekStart(context); // 1=周一, 0=周日
        for (int i = 0; i < 7; i++) {
            int dowIdx = (weekStart + i) % 7; // 0=日..6=六
            views.setTextViewText(WD_IDS[i], WEEK_LABELS[dowIdx]);
            boolean isWk = (dowIdx == 0 || dowIdx == 6);
            views.setTextColor(WD_IDS[i], isWk ? colorWeekend : colorSub);
        }

        String region = HolidayStore.getRegion(context);
        boolean useMy = "my".equals(region) || "both".equals(region);
        boolean useCn = "cn".equals(region) || "both".equals(region);
        Map<String, String> myHolidays = useMy ? HolidayStore.getMyHolidays(context) : null;
        Map<String, String[]> cnHolidays = useCn ? HolidayStore.getDefaultCnHolidays() : null;

        Calendar first = Calendar.getInstance();
        first.set(viewYear, viewMonth, 1);
        int jsDow = first.get(Calendar.DAY_OF_WEEK) - 1; // Sun=0..Sat=6
        int offset = (jsDow - weekStart + 7) % 7;

        Calendar cursor = (Calendar) first.clone();
        cursor.add(Calendar.DAY_OF_MONTH, -offset);

        int colorTodayText = Color.WHITE;

        for (int i = 0; i < 42; i++) {
            int y = cursor.get(Calendar.YEAR);
            int m = cursor.get(Calendar.MONTH);
            int d = cursor.get(Calendar.DAY_OF_MONTH);
            int curDow = cursor.get(Calendar.DAY_OF_WEEK);

            boolean isCurrentMonth = (y == viewYear && m == viewMonth);
            boolean isToday = (y == tY && m == tM && d == tD);
            boolean isWeekend = (curDow == Calendar.SATURDAY || curDow == Calendar.SUNDAY);

            String key = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
            String myHol = (myHolidays != null) ? myHolidays.get(key) : null;
            String[] cnHol = (cnHolidays != null) ? cnHolidays.get(key) : null;

            String subLabel = "";
            int subColor = colorMutedText;
            if (myHol != null) {
                subLabel = shortenHolidayName(myHol);
                subColor = colorHoliday;
            } else if (cnHol != null) {
                if ("work".equals(cnHol[0])) {
                    subLabel = "班";
                    subColor = colorWork;
                } else {
                    subLabel = shortenHolidayName(cnHol[1]);
                    subColor = colorHoliday;
                }
            }

            views.setTextViewText(NUM_IDS[i], String.valueOf(d));

            if (isToday) {
                views.setInt(CELL_IDS[i], "setBackgroundResource", todayBgRes);
                views.setTextColor(NUM_IDS[i], colorTodayText);
                views.setTextColor(SUB_IDS[i], Color.parseColor("#E6F2FF"));
                views.setTextViewText(SUB_IDS[i], subLabel.isEmpty() ? "今天" : subLabel);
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

                if (!subLabel.isEmpty()) {
                    views.setTextColor(SUB_IDS[i], subColor);
                    views.setTextViewText(SUB_IDS[i], subLabel);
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

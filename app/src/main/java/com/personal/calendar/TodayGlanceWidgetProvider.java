package com.personal.calendar;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class TodayGlanceWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_REFRESH_TODAY_WIDGET = "com.personal.calendar.ACTION_REFRESH_TODAY_WIDGET";
    private static final String[] WEEK_CN = {"日", "一", "二", "三", "四", "五", "六"};

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            updateWidget(context, appWidgetManager, id);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent == null) return;
        String action = intent.getAction();
        if (ACTION_REFRESH_TODAY_WIDGET.equals(action)
                || MonthCalendarWidgetProvider.ACTION_REFRESH_WIDGET.equals(action)
                || Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_BOOT_COMPLETED.equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            refreshAll(context);
        }
    }

    public static void refreshAll(Context context) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(context);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(context, TodayGlanceWidgetProvider.class));
        for (int id : ids) {
            updateWidget(context, mgr, id);
        }
    }

    private static boolean isDark(Context context) {
        String mode = HolidayStore.getThemeMode(context);
        if ("dark".equals(mode)) return true;
        if ("light".equals(mode)) return false;
        int mask = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mask == Configuration.UI_MODE_NIGHT_YES;
    }

    private static String findNearestCountdownText(Context context, Calendar today) {
        try {
            String raw = HolidayStore.getCountdownsJson(context);
            if (raw == null || raw.trim().isEmpty()) return null;
            JSONArray arr = new JSONArray(raw);
            if (arr.length() == 0) return null;

            Calendar todayZero = (Calendar) today.clone();
            todayZero.set(Calendar.HOUR_OF_DAY, 0);
            todayZero.set(Calendar.MINUTE, 0);
            todayZero.set(Calendar.SECOND, 0);
            todayZero.set(Calendar.MILLISECOND, 0);
            long todayMs = todayZero.getTimeInMillis();
            long dayMs = 24L * 60L * 60L * 1000L;

            String bestTitle = null;
            long bestDiff = Long.MAX_VALUE;
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            fmt.setLenient(false);

            for (int i = 0; i < arr.length(); i++) {
                JSONObject item = arr.optJSONObject(i);
                if (item == null) continue;
                String title = item.optString("title", "").trim();
                String dateStr = item.optString("date", "").trim();
                if (title.isEmpty() || dateStr.isEmpty()) continue;
                try {
                    Calendar target = Calendar.getInstance();
                    target.setTime(fmt.parse(dateStr));
                    target.set(Calendar.HOUR_OF_DAY, 0);
                    target.set(Calendar.MINUTE, 0);
                    target.set(Calendar.SECOND, 0);
                    target.set(Calendar.MILLISECOND, 0);
                    long diff = Math.round((target.getTimeInMillis() - todayMs) / (double) dayMs);
                    if (diff >= 0 && diff < bestDiff) {
                        bestDiff = diff;
                        bestTitle = title;
                    }
                } catch (Exception ignored) {
                }
            }
            if (bestTitle != null) {
                if (bestDiff == 0) {
                    return "今日倒计时：" + bestTitle;
                }
                return "倒计时：" + bestTitle + "（还有 " + bestDiff + " 天）";
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static String findNextHolidayText(Context context, Calendar today) {
        try {
            String raw = HolidayStore.getMyHolidaysJson(context);
            if (raw == null || raw.trim().isEmpty()) return "打开查看马来西亚与农历假期";
            JSONObject obj = new JSONObject(raw);
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            String todayKey = fmt.format(today.getTime());
            if (obj.has(todayKey)) {
                return "今日假期：" + obj.optString(todayKey);
            }
            Calendar cur = (Calendar) today.clone();
            for (int i = 1; i <= 366; i++) {
                cur.add(Calendar.DAY_OF_MONTH, 1);
                String k = fmt.format(cur.getTime());
                if (obj.has(k)) {
                    return "下一假期：" + obj.optString(k) + "（还有 " + i + " 天）";
                }
            }
        } catch (Exception ignored) {
        }
        return "点击打开万年历 / 黄历 / 运势";
    }

    private static void updateWidget(Context context, AppWidgetManager mgr, int widgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_today_glance);
        boolean dark = isDark(context);

        views.setInt(R.id.tg_root, "setBackgroundResource", HolidayStore.resolveWidgetBgRes(context, dark));
        int textMain = Color.parseColor(dark ? "#F5F5F7" : "#141517");
        int textSub = Color.parseColor(dark ? "#9CA3AF" : "#6B7280");
        int accent = Color.parseColor(dark ? "#3B9EFF" : "#0D84FF");

        Calendar today = Calendar.getInstance();
        int m = today.get(Calendar.MONTH) + 1;
        int d = today.get(Calendar.DAY_OF_MONTH);
        int dow = today.get(Calendar.DAY_OF_WEEK) - 1;
        String weekLabel = (dow >= 0 && dow < WEEK_CN.length) ? ("周" + WEEK_CN[dow]) : "";

        views.setTextViewText(R.id.tg_day_num, String.valueOf(d));
        views.setTextColor(R.id.tg_day_num, accent);

        views.setTextViewText(R.id.tg_title, today.get(Calendar.YEAR) + "年" + m + "月" + d + "日 · " + weekLabel);
        views.setTextColor(R.id.tg_title, textMain);

        String cdText = findNearestCountdownText(context, today);
        views.setTextViewText(R.id.tg_sub, cdText != null ? cdText : findNextHolidayText(context, today));
        views.setTextColor(R.id.tg_sub, textSub);

        Intent calIntent = new Intent(context, MainActivity.class);
        calIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        calIntent.putExtra(MainActivity.EXTRA_TARGET_TAB, "calendar");
        PendingIntent calPi = PendingIntent.getActivity(
                context, 1301, calIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Intent almIntent = new Intent(context, MainActivity.class);
        almIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        almIntent.putExtra(MainActivity.EXTRA_TARGET_TAB, "almanac");
        PendingIntent almPi = PendingIntent.getActivity(
                context, 1302, almIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        views.setOnClickPendingIntent(R.id.tg_root, calPi);
        views.setOnClickPendingIntent(R.id.tg_day_num, almPi);
        views.setOnClickPendingIntent(R.id.tg_title, almPi);
        views.setOnClickPendingIntent(R.id.tg_sub, calPi);

        mgr.updateAppWidget(widgetId, views);
    }
}

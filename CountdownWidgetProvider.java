package com.personal.calendar;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class CountdownWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_REFRESH_COUNTDOWN_WIDGET = "com.personal.calendar.ACTION_REFRESH_COUNTDOWN_WIDGET";

    private static class Item {
        final String title;
        final String badge;
        final long sortKey;
        final boolean isCountup;

        Item(String title, String badge, long sortKey, boolean isCountup) {
            this.title = title;
            this.badge = badge;
            this.sortKey = sortKey;
            this.isCountup = isCountup;
        }
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            updateWidget(context, mgr, id);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent == null) return;
        String action = intent.getAction();
        if (ACTION_REFRESH_COUNTDOWN_WIDGET.equals(action)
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
        int[] ids = mgr.getAppWidgetIds(new ComponentName(context, CountdownWidgetProvider.class));
        if (ids == null) return;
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

    private static List<Item> loadItems(Context context) {
        List<Item> list = new ArrayList<>();
        try {
            String raw = HolidayStore.getCountdownsJson(context);
            if (raw == null || raw.trim().isEmpty()) return list;
            JSONArray arr = new JSONArray(raw);
            Calendar todayZero = Calendar.getInstance();
            todayZero.set(Calendar.HOUR_OF_DAY, 0);
            todayZero.set(Calendar.MINUTE, 0);
            todayZero.set(Calendar.SECOND, 0);
            todayZero.set(Calendar.MILLISECOND, 0);
            long todayMs = todayZero.getTimeInMillis();
            long dayMs = 24L * 60L * 60L * 1000L;
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            fmt.setLenient(false);

            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String title = o.optString("title", "").trim();
                String dateStr = o.optString("date", "").trim();
                String mode = o.optString("mode", "countdown");
                if (title.isEmpty() || dateStr.isEmpty()) continue;
                try {
                    Calendar target = Calendar.getInstance();
                    target.setTime(fmt.parse(dateStr));
                    target.set(Calendar.HOUR_OF_DAY, 0);
                    target.set(Calendar.MINUTE, 0);
                    target.set(Calendar.SECOND, 0);
                    target.set(Calendar.MILLISECOND, 0);
                    long diff = Math.round((target.getTimeInMillis() - todayMs) / (double) dayMs);
                    if ("countup".equals(mode)) {
                        long elapsed = Math.max(0, -diff);
                        list.add(new Item(title, "已" + elapsed + "天", 100000L + elapsed, true));
                    } else if (diff == 0) {
                        list.add(new Item(title, "今天", 0, false));
                    } else if (diff > 0) {
                        list.add(new Item(title, diff + "天", diff, false));
                    }
                } catch (Exception ignored) {
                }
            }
            Collections.sort(list, Comparator.comparingLong(a -> a.sortKey));
        } catch (Exception ignored) {
        }
        return list;
    }

    private static void updateWidget(Context context, AppWidgetManager mgr, int widgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_countdown);
        boolean dark = isDark(context);

        views.setInt(R.id.cd_widget_root, "setBackgroundResource", HolidayStore.resolveWidgetBgRes(context, dark));
        int textMain = Color.parseColor(dark ? "#F5F5F7" : "#141517");
        int textSub = Color.parseColor(dark ? "#9CA3AF" : "#6B7280");
        int accent = Color.parseColor(dark ? "#3B9EFF" : "#0D84FF");
        int accentAlt = Color.parseColor(dark ? "#C4B5FD" : "#7C3AED");

        views.setTextColor(R.id.cd_widget_header, accent);

        int[] rowIds = {R.id.cd_row_1, R.id.cd_row_2, R.id.cd_row_3};
        int[] titleIds = {R.id.cd_title_1, R.id.cd_title_2, R.id.cd_title_3};
        int[] daysIds = {R.id.cd_days_1, R.id.cd_days_2, R.id.cd_days_3};

        List<Item> items = loadItems(context);
        if (items.isEmpty()) {
            views.setViewVisibility(rowIds[0], View.VISIBLE);
            views.setTextViewText(titleIds[0], "暂无记录，点击添加");
            views.setTextColor(titleIds[0], textSub);
            views.setTextViewText(daysIds[0], "+");
            views.setTextColor(daysIds[0], accent);
            views.setViewVisibility(rowIds[1], View.GONE);
            views.setViewVisibility(rowIds[2], View.GONE);
        } else {
            for (int i = 0; i < 3; i++) {
                if (i < items.size()) {
                    Item it = items.get(i);
                    views.setViewVisibility(rowIds[i], View.VISIBLE);
                    views.setTextViewText(titleIds[i], it.title);
                    views.setTextColor(titleIds[i], textMain);
                    views.setTextViewText(daysIds[i], it.badge);
                    views.setTextColor(daysIds[i], it.isCountup ? accentAlt : accent);
                } else {
                    views.setViewVisibility(rowIds[i], View.GONE);
                }
            }
        }

        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        openIntent.putExtra(MainActivity.EXTRA_TARGET_TAB, "records");
        PendingIntent pi = PendingIntent.getActivity(
                context, 1401, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.cd_widget_root, pi);

        mgr.updateAppWidget(widgetId, views);
    }
}

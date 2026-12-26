package com.example.lifewidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.widget.RemoteViews;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class LifeWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        SharedPreferences prefs = context.getSharedPreferences("life", Context.MODE_PRIVATE);
        LocalDate dob = LocalDate.parse(prefs.getString("dob", "2000-01-01"));
        int years = prefs.getInt("years", 80);

        double lived = ChronoUnit.DAYS.between(dob, LocalDate.now());
        double total = ChronoUnit.DAYS.between(dob, dob.plusYears(years));
        double percent = Math.max(0, Math.min(100, lived / total * 100));

        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget);
        views.setTextViewText(R.id.lived, String.format(Locale.UK, "%.1f%% lived", percent));
        views.setTextViewText(R.id.left, String.format(Locale.UK, "%.1f%% left", 100 - percent));
        views.setImageViewBitmap(R.id.bar, drawBar(percent));

        Intent open = new Intent(context, MainActivity.class);
        views.setOnClickPendingIntent(R.id.root,
                PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE));

        for (int id : ids) manager.updateAppWidget(id, views);
    }

    private Bitmap drawBar(double percent) {
        int segments = 20;
        float width = 1000, height = 90, gap = 10;
        float size = (width - gap * (segments - 1)) / segments;

        Bitmap bitmap = Bitmap.createBitmap((int) width, (int) height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        for (int i = 0; i < segments; i++) {
            float x = i * (size + gap);
            paint.setColor(0xFF37424A);   // empty colour
            canvas.drawRoundRect(x, 0, x + size, height, 10, 10, paint);

            float fill = (float) Math.max(0, Math.min(1, percent / 100 * segments - i));
            if (fill > 0) {
                paint.setColor(0xFF4FC3F7);   // filled colour
                canvas.drawRoundRect(x, 0, x + size * fill, height, 10, 10, paint);
            }
        }
        return bitmap;
    }
}

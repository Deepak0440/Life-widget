package com.example.lifewidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.*;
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
        views.setImageViewBitmap(R.id.number, drawArt(String.format(Locale.UK, "%.1f", percent)));
        views.setImageViewBitmap(R.id.bar, drawBar(percent));
        views.setTextViewText(R.id.left, String.format(Locale.UK, "%.1f%% left", 100 - percent));

        Intent open = new Intent(context, MainActivity.class);
        views.setOnClickPendingIntent(R.id.root,
                PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE));

        for (int id : ids) manager.updateAppWidget(id, views);
    }

    private Bitmap drawArt(String number) {
        Bitmap bitmap = Bitmap.createBitmap(900, 610, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        paint.setColor(0xFFF5192F);                      // sun
        canvas.drawCircle(470, 170, 160, paint);

        int[][] puffs = {                                // cloud: x, y, size
                {290, 140, 75}, {650, 150, 70}, {230, 200, 95}, {600, 210, 95},
                {130, 240, 65}, {340, 235, 85}, {460, 255, 70}, {710, 245, 70},
                {70, 265, 40}, {790, 265, 42}};
        for (int[] p : puffs) {
            paint.setShader(new RadialGradient(p[0] + p[2] * 0.3f, p[1] - p[2] * 0.5f,
                    p[2] * 1.6f, 0xFF3C3C40, 0xFF0B0B0D, Shader.TileMode.CLAMP));
            canvas.drawCircle(p[0], p[1], p[2], paint);
        }
        paint.setShader(null);

        paint.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        paint.setTextScaleX(0.65f);
        paint.setTextSize(300);
        float numberWidth = paint.measureText(number);
        paint.setTextSize(120);
        float signWidth = paint.measureText("%");
        float x = (900 - numberWidth - signWidth) / 2;

        drawSolid(canvas, paint, number, x, 300);
        drawSolid(canvas, paint, "%", x + numberWidth, 120);
        return bitmap;
    }

    private void drawSolid(Canvas canvas, Paint paint, String text, float x, float size) {
        float y = 580;
        paint.setTextSize(size);
        paint.setStyle(Paint.Style.FILL);

        paint.setColor(0xFF050505);                      // depth
        for (int d = 10; d > 0; d--) canvas.drawText(text, x + d, y + d, paint);

        paint.setColor(0xFFB3202C);                      // red glint
        canvas.drawText(text, x - 4, y - 4, paint);

        paint.setShader(new LinearGradient(0, 360, 0, y,
                0xFF45454A, 0xFF0C0C0E, Shader.TileMode.CLAMP));
        canvas.drawText(text, x, y, paint);              // face
        paint.setShader(null);

        paint.setStyle(Paint.Style.STROKE);              // edge highlight
        paint.setStrokeWidth(3);
        paint.setColor(0x66FFFFFF);
        canvas.drawText(text, x, y, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private Bitmap drawBar(double percent) {
        Bitmap bitmap = Bitmap.createBitmap(1000, 40, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < 20; i++) {
            float x = i * 50.5f;
            paint.setColor(0xFFDDDDDD);
            canvas.drawRect(x, 0, x + 40, 40, paint);
            float fill = (float) Math.max(0, Math.min(1, percent / 5 - i));
            paint.setColor(0xFFE8192C);
            canvas.drawRect(x, 0, x + 40 * fill, 40, paint);
        }
        return bitmap;
    }
}

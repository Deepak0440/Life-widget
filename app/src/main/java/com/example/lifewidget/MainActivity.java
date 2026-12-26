package com.example.lifewidget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.*;
import java.time.LocalDate;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        SharedPreferences prefs = getSharedPreferences("life", MODE_PRIVATE);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(60, 200, 60, 60);

        TextView dobLabel = new TextView(this);
        dobLabel.setText("Date of birth");
        DatePicker picker = new DatePicker(this);
        LocalDate dob = LocalDate.parse(prefs.getString("dob", "2000-01-01"));
        picker.updateDate(dob.getYear(), dob.getMonthValue() - 1, dob.getDayOfMonth());

        TextView yearsLabel = new TextView(this);
        yearsLabel.setText("Life expectancy (years)");
        EditText years = new EditText(this);
        years.setInputType(InputType.TYPE_CLASS_NUMBER);
        years.setText(String.valueOf(prefs.getInt("years", 80)));

        Button save = new Button(this);
        save.setText("Save");
        save.setOnClickListener(v -> {
            String text = years.getText().toString();
            int y = text.matches("\\d{1,3}") ? Integer.parseInt(text) : 0;
            if (y < 1) {
                Toast.makeText(this, "Enter your life expectancy", Toast.LENGTH_SHORT).show();
                return;
            }
            LocalDate chosen = LocalDate.of(picker.getYear(), picker.getMonth() + 1, picker.getDayOfMonth());
            prefs.edit().putString("dob", chosen.toString()).putInt("years", y).apply();

            AppWidgetManager manager = AppWidgetManager.getInstance(this);
            int[] ids = manager.getAppWidgetIds(new ComponentName(this, LifeWidget.class));
            new LifeWidget().onUpdate(this, manager, ids);
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
        });

        page.addView(dobLabel);
        page.addView(picker);
        page.addView(yearsLabel);
        page.addView(years);
        page.addView(save);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);
        setContentView(scroll);
    }
}
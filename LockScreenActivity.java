package com.example.liquidglasslauncher;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LockScreenActivity extends Activity {
    private TextView clock, date;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, d MMMM", new Locale("id", "ID"));

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setPadding(dp(24), dp(60), dp(24), dp(28));
        page.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF101725, 0xFF403657, 0xFF11131E}));

        clock = new TextView(this);
        clock.setTextSize(76);
        clock.setTextColor(Color.WHITE);
        clock.setGravity(Gravity.CENTER);
        clock.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        page.addView(clock, new LinearLayout.LayoutParams(-1, -2));

        date = new TextView(this);
        date.setTextSize(18);
        date.setTextColor(0xFFE5DDF4);
        date.setGravity(Gravity.CENTER);
        page.addView(date, new LinearLayout.LayoutParams(-1, -2));

        page.addView(new TextView(this), new LinearLayout.LayoutParams(1, 0, 1));

        TextView hint = new TextView(this);
        hint.setText("Geser ke atas untuk membuka");
        hint.setTextSize(14);
        hint.setTextColor(Color.WHITE);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(dp(22), dp(14), dp(22), dp(14));
        GradientDrawable glass = new GradientDrawable();
        glass.setColor(0x44FFFFFF);
        glass.setCornerRadius(dp(28));
        glass.setStroke(dp(1), 0x66FFFFFF);
        hint.setBackground(glass);
        page.addView(hint, new LinearLayout.LayoutParams(-1, -2));

        page.setOnTouchListener(new View.OnTouchListener() {
            private float downY;
            @Override public boolean onTouch(View view, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    downY = event.getY();
                    return true;
                }
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (downY - event.getY() > dp(45)) finish();
                    return true;
                }
                return true;
            }
        });
        setContentView(page);
        refreshClock();
    }

    private void refreshClock() {
        if (isFinishing() || clock == null) return;
        Date now = new Date();
        clock.setText(timeFormat.format(now));
        date.setText(dateFormat.format(now));
        clock.postDelayed(() -> refreshClock(), 30000);
    }
}

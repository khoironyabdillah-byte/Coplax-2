package com.example.liquidglasslauncher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.text.Editable;
import android.text.TextWatcher;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout root;
    private LinearLayout grid;
    private final ArrayList<ResolveInfo> apps = new ArrayList<>();
    private final ArrayList<String> recentPackages = new ArrayList<>();
    private boolean showingLibrary = false;

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable glass(int alpha, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor((alpha << 24) | 0x00FFFFFF);
        drawable.setCornerRadius(dp(radius));
        drawable.setStroke(dp(1), 0x66FFFFFF);
        return drawable;
    }

    private TextView makeText(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private LinearLayout vertical() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF171222);
        getWindow().setNavigationBarColor(0xFF100D19);
        loadApps();
        showHome();
    }

    @Override protected void onResume() {
        super.onResume();
        loadApps();
    }

    private void loadApps() {
        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> found = getPackageManager().queryIntentActivities(query, 0);
        Collections.sort(found, (left, right) ->
                String.CASE_INSENSITIVE_ORDER.compare(
                        left.loadLabel(getPackageManager()).toString(),
                        right.loadLabel(getPackageManager()).toString()));
        apps.clear();
        apps.addAll(found);
    }

    private void setupBase() {
        root = vertical();
        root.setPadding(dp(18), dp(12), dp(18), dp(12));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF151321, 0xFF342B4A, 0xFF111A29}));
        setContentView(root);
    }

    private void showHome() {
        showingLibrary = false;
        setupBase();

        TextView status = makeText("◉  Wi-Fi     ▰  Battery", 11, 0xFFECE5FF, false);
        status.setGravity(Gravity.END);
        root.addView(status);

        TextView date = makeText(new SimpleDateFormat("EEEE, d MMMM",
                new Locale("id", "ID")).format(new Date()), 14, 0xFFD8D0E8, false);
        date.setGravity(Gravity.START);
        LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(-1, -2);
        dateParams.topMargin = dp(20);
        root.addView(date, dateParams);

        TextView clock = makeText(new SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(new Date()), 58, Color.WHITE, false);
        clock.setGravity(Gravity.START);
        root.addView(clock);

        TextView island = makeText("●  Liquid Glass  ·  Launcher aktif", 12, Color.WHITE, true);
        island.setBackground(glass(70, 28));
        LinearLayout.LayoutParams islandParams = new LinearLayout.LayoutParams(dp(230), dp(38));
        islandParams.gravity = Gravity.CENTER_HORIZONTAL;
        islandParams.topMargin = dp(10);
        root.addView(island, islandParams);
        island.setOnClickListener(view -> showNotifications());

        TextView heading = makeText("Aplikasi", 16, Color.WHITE, true);
        heading.setGravity(Gravity.START);
        heading.setPadding(0, dp(18), 0, dp(8));
        root.addView(heading);

        ScrollView appScroll = new ScrollView(this);
        grid = vertical();
        appScroll.addView(grid);
        root.addView(appScroll, new LinearLayout.LayoutParams(-1, 0, 1));
        populateGrid(apps, 4, Math.min(16, apps.size()));

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(7), dp(9), dp(7), dp(9));
        dock.setBackground(glass(65, 27));
        addDockItem(dock, "Telepon", "com.android.dialer");
        addDockItem(dock, "Chrome", "com.android.chrome");
        addDockItem(dock, "Kamera", "com.oplus.camera");
        addDockItem(dock, "WhatsApp", "com.whatsapp");
        LinearLayout.LayoutParams dockParams = new LinearLayout.LayoutParams(-1, -2);
        dockParams.topMargin = dp(8);
        root.addView(dock, dockParams);

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        actions.setPadding(0, dp(8), 0, 0);
        addAction(actions, "App Library", this::showLibrary);
        addAction(actions, "Recent", this::showRecent);
        addAction(actions, "Notifikasi", this::showNotifications);
        addAction(actions, "Kunci", this::showDemoLock);
        root.addView(actions);
    }

    private void addDockItem(LinearLayout dock, String title, String packageName) {
        TextView item = makeText(title, 11, Color.WHITE, true);
        item.setBackground(glass(45, 17));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(46), 1);
        params.setMargins(dp(3), 0, dp(3), 0);
        dock.addView(item, params);
        item.setOnClickListener(view -> launchPackage(packageName));
    }

    private void addAction(LinearLayout parent, String title, Runnable action) {
        TextView item = makeText(title, 10, Color.WHITE, true);
        item.setBackground(glass(45, 16));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(42), 1);
        params.setMargins(dp(2), 0, dp(2), 0);
        parent.addView(item, params);
        item.setOnClickListener(view -> action.run());
    }

    private void populateGrid(List<ResolveInfo> source, int columns, int limit) {
        if (grid == null) return;
        grid.removeAllViews();
        int count = Math.min(limit, source.size());
        for (int start = 0; start < count; start += columns) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER);
            int end = Math.min(start + columns, count);
            for (int index = start; index < end; index++) {
                ResolveInfo info = source.get(index);
                LinearLayout cell = vertical();
                cell.setGravity(Gravity.CENTER);
                ImageView icon = new ImageView(this);
                try {
                    icon.setImageDrawable(info.loadIcon(getPackageManager()));
                } catch (RuntimeException ignored) { }
                cell.addView(icon, new LinearLayout.LayoutParams(dp(46), dp(46)));

                TextView name = makeText(info.loadLabel(getPackageManager()).toString(),
                        10, Color.WHITE, false);
                name.setMaxLines(1);
                cell.addView(name);
                cell.setOnClickListener(view -> openApp(info));
                LinearLayout.LayoutParams cellParams =
                        new LinearLayout.LayoutParams(0, dp(76), 1);
                row.addView(cell, cellParams);
            }
            grid.addView(row);
        }
    }

    private void openApp(ResolveInfo info) {
        String packageName = info.activityInfo.packageName;
        recentPackages.remove(packageName);
        recentPackages.add(0, packageName);
        while (recentPackages.size() > 12) recentPackages.remove(recentPackages.size() - 1);

        Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
        if (launch == null) {
            Toast.makeText(this, "Aplikasi tidak dapat dibuka", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            startActivity(launch);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        } catch (RuntimeException error) {
            Toast.makeText(this, "Tidak dapat membuka aplikasi ini", Toast.LENGTH_SHORT).show();
        }
    }

    private void launchPackage(String packageName) {
        for (ResolveInfo info : apps) {
            if (info.activityInfo.packageName.equals(packageName)) {
                openApp(info);
                return;
            }
        }
        Toast.makeText(this, "Aplikasi tidak ditemukan", Toast.LENGTH_SHORT).show();
    }

    private void showLibrary() {
        showingLibrary = true;
        setupBase();
        TextView title = makeText("App Library", 27, Color.WHITE, true);
        title.setGravity(Gravity.START);
        root.addView(title);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("Cari aplikasi");
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(0xFFBDB5CA);
        search.setBackground(glass(65, 22));
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(-1, dp(48));
        searchParams.topMargin = dp(12);
        root.addView(search, searchParams);

        ScrollView scroll = new ScrollView(this);
        grid = vertical();
        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        populateGrid(apps, 4, apps.size());

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().toLowerCase(Locale.ROOT);
                ArrayList<ResolveInfo> filtered = new ArrayList<>();
                for (ResolveInfo info : apps) {
                    String name = info.loadLabel(getPackageManager()).toString().toLowerCase(Locale.ROOT);
                    if (name.contains(query)) filtered.add(info);
                }
                populateGrid(filtered, 4, filtered.size());
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        TextView back = makeText("Kembali ke Home", 14, Color.WHITE, true);
        back.setBackground(glass(60, 20));
        root.addView(back, new LinearLayout.LayoutParams(-1, dp(46)));
        back.setOnClickListener(view -> showHome());
    }

    private void showRecent() {
        setupBase();
        TextView title = makeText("Aplikasi Terbaru", 26, Color.WHITE, true);
        title.setGravity(Gravity.START);
        root.addView(title);

        if (recentPackages.isEmpty()) {
            root.addView(makeText("Aplikasi yang dibuka dari launcher akan muncul di sini.",
                    14, Color.WHITE, false));
        }
        for (String packageName : new ArrayList<>(recentPackages)) {
            try {
                CharSequence label = getPackageManager().getApplicationLabel(
                        getPackageManager().getApplicationInfo(packageName, 0));
                TextView item = makeText("▣   " + label + "     Buka", 14, Color.WHITE, true);
                item.setBackground(glass(60, 20));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(52));
                params.topMargin = dp(8);
                root.addView(item, params);
                item.setOnClickListener(view -> launchPackage(packageName));
            } catch (Exception ignored) { }
        }

        TextView back = makeText("Kembali ke Home", 14, Color.WHITE, true);
        back.setBackground(glass(60, 20));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(46));
        params.topMargin = dp(12);
        root.addView(back, params);
        back.setOnClickListener(view -> showHome());
    }

    private void showNotifications() {
        setupBase();
        TextView title = makeText("Pusat Notifikasi", 26, Color.WHITE, true);
        title.setGravity(Gravity.START);
        root.addView(title);

        TextView explain = makeText("Aktifkan akses notifikasi Android agar notifikasi baru dapat ditampilkan di sini.",
                12, 0xFFE7DFF5, false);
        explain.setGravity(Gravity.START);
        explain.setPadding(0, dp(8), 0, dp(8));
        root.addView(explain);

        TextView settings = makeText("Buka pengaturan akses notifikasi", 14, Color.WHITE, true);
        settings.setBackground(glass(70, 20));
        root.addView(settings, new LinearLayout.LayoutParams(-1, dp(46)));
        settings.setOnClickListener(view -> {
            try {
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
            } catch (RuntimeException error) {
                Toast.makeText(this, "Pengaturan notifikasi tidak tersedia", Toast.LENGTH_SHORT).show();
            }
        });

        ScrollView scroll = new ScrollView(this);
        LinearLayout list = vertical();
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        if (GlassNotificationListener.ITEMS.isEmpty()) {
            list.addView(makeText("Belum ada notifikasi yang diterima.", 14, Color.WHITE, false));
        } else {
            for (String notification : GlassNotificationListener.ITEMS) {
                TextView item = makeText(notification, 13, Color.WHITE, false);
                item.setGravity(Gravity.START);
                item.setPadding(dp(14), dp(12), dp(14), dp(12));
                item.setBackground(glass(60, 18));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
                params.topMargin = dp(8);
                list.addView(item, params);
            }
        }

        TextView back = makeText("Kembali ke Home", 14, Color.WHITE, true);
        back.setBackground(glass(60, 20));
        root.addView(back, new LinearLayout.LayoutParams(-1, dp(46)));
        back.setOnClickListener(view -> showHome());
    }

    private void showDemoLock() {
        startActivity(new Intent(this, LockScreenActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override public void onBackPressed() {
        if (showingLibrary) showHome();
        else showHome();
    }
}

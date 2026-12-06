package com.example.ios26launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    int ink = Color.WHITE;
    LinearLayout root, grid;
    TextView clock, date;
    boolean panelOpen = false;

    int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }

    GradientDrawable shape(int color, float radius, int strokeColor, int strokeWidth) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        if (strokeWidth > 0) d.setStroke(dp(strokeWidth), strokeColor);
        return d;
    }

    TextView text(String s, int size, boolean bold, int color) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(25, 28, 49));
        getWindow().setNavigationBarColor(Color.BLACK);
        getWindow().getDecorView().setSystemUiVisibility(0);
        showHome();
    }

    void showHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(22), dp(20), dp(12));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(40,49,84), Color.rgb(113,73,105), Color.rgb(28,31,50)}));
        setContentView(root);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        clock = text(new SimpleDateFormat("h:mm", Locale.getDefault()).format(new Date()), 34, true, ink);
        top.addView(clock, new LinearLayout.LayoutParams(0, -2, 1));
        TextView status = text("●  4G   ▰", 16, true, ink);
        top.addView(status);
        root.addView(top);

        date = text(new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(new Date()), 16, false, 0xFFE4E5F1);
        LinearLayout.LayoutParams dateLp = new LinearLayout.LayoutParams(-1, -2);
        dateLp.topMargin = dp(6); dateLp.bottomMargin = dp(22);
        root.addView(date, dateLp);

        TextView search = text("⌕   Search", 17, false, 0xFFECECF5);
        search.setPadding(dp(18), dp(13), dp(18), dp(13));
        search.setBackground(shape(0x553FFFFFF, 28, 0x66FFFFFF, 1));
        root.addView(search);

        TextView hint = text("Your apps", 18, true, ink);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(22); hp.bottomMargin = dp(12);
        root.addView(hint, hp);

        ScrollView scroll = new ScrollView(this);
        grid = new LinearLayout(this); grid.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        populateApps();

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(8), dp(10), dp(8), dp(10));
        dock.setBackground(shape(0x55FFFFFF, 30, 0x55FFFFFF, 1));
        String[] shortcuts = {"☎", "✉", "🌐", "⚙"};
        String[] names = {"Phone", "Messages", "Browser", "Settings"};
        for (int i=0;i<shortcuts.length;i++) {
            final String n = names[i];
            TextView item = text(shortcuts[i], 28, false, Color.WHITE);
            item.setGravity(Gravity.CENTER);
            item.setBackground(shape(0x44FFFFFF, 18, 0, 0));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(58), 1);
            p.setMargins(dp(5), 0, dp(5), 0); dock.addView(item, p);
            item.setOnClickListener(v -> launchByName(n));
        }
        LinearLayout.LayoutParams dockLp = new LinearLayout.LayoutParams(-1, -2);
        dockLp.topMargin = dp(12); root.addView(dock, dockLp);

        TextView controls = text("⌃   Control Centre", 14, true, 0xFFE7E8F2);
        controls.setGravity(Gravity.CENTER);
        controls.setPadding(0, dp(15), 0, dp(2));
        root.addView(controls);
        controls.setOnClickListener(v -> showControlCentre());
    }

    void populateApps() {
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = pm.queryIntentActivities(query, 0);
        Collections.sort(apps, (a,b) -> String.CASE_INSENSITIVE_ORDER.compare(
                a.loadLabel(pm).toString(), b.loadLabel(pm).toString()));
        int columns = 4;
        for (int i=0; i<apps.size(); i+=columns) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.TOP);
            for (int j=i; j<Math.min(i+columns, apps.size()); j++) {
                ResolveInfo ri = apps.get(j);
                LinearLayout cell = new LinearLayout(this);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setGravity(Gravity.CENTER);
                ImageView icon = new ImageView(this);
                try { icon.setImageDrawable(ri.loadIcon(pm)); } catch(Exception ignored) {}
                LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(54), dp(54));
                cell.addView(icon, ip);
                TextView label = text(ri.loadLabel(pm).toString(), 11, false, Color.WHITE);
                label.setGravity(Gravity.CENTER); label.setMaxLines(1);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.topMargin = dp(5); cell.addView(label, lp);
                cell.setOnClickListener(v -> {
                    Intent launch = new Intent(Intent.ACTION_MAIN);
                    launch.addCategory(Intent.CATEGORY_LAUNCHER);
                    launch.setClassName(ri.activityInfo.packageName, ri.activityInfo.name);
                    try { startActivity(launch); } catch(Exception ignored) {}
                });
                row.addView(cell, new LinearLayout.LayoutParams(0, dp(98), 1));
            }
            grid.addView(row);
        }
    }

    void launchByName(String name) {
        PackageManager pm = getPackageManager();
        Intent q = new Intent(Intent.ACTION_MAIN); q.addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo r : pm.queryIntentActivities(q, 0)) {
            String label = r.loadLabel(pm).toString().toLowerCase(Locale.ROOT);
            if (label.contains(name.toLowerCase(Locale.ROOT))) {
                Intent i = new Intent(Intent.ACTION_MAIN); i.addCategory(Intent.CATEGORY_LAUNCHER);
                i.setClassName(r.activityInfo.packageName, r.activityInfo.name);
                try { startActivity(i); return; } catch(Exception ignored) {}
            }
        }
        if (name.equals("Settings")) startActivity(new Intent(Settings.ACTION_SETTINGS));
        else Toast.makeText(this, name + " app not found", Toast.LENGTH_SHORT).show();
    }

    void showControlCentre() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(22), dp(20), dp(22), dp(18));
        box.setBackground(shape(0xEE202536, 30, 0x66FFFFFF, 1));
        TextView title = text("Control Centre", 23, true, Color.WHITE);
        box.addView(title);
        String[] actions = {"Internet & Wi-Fi settings", "Bluetooth settings", "Display & brightness", "Sound settings", "Open Android Settings"};
        String[] intents = {Settings.ACTION_WIFI_SETTINGS, Settings.ACTION_BLUETOOTH_SETTINGS,
                Settings.ACTION_DISPLAY_SETTINGS, Settings.ACTION_SOUND_SETTINGS, Settings.ACTION_SETTINGS};
        for (int i=0;i<actions.length;i++) {
            final String action = intents[i];
            TextView button = text("◉   " + actions[i] + "   ›", 16, true, Color.WHITE);
            button.setPadding(dp(14), dp(17), dp(12), dp(17));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
            p.topMargin = dp(9); box.addView(button, p);
            button.setBackground(shape(0x44FFFFFF, 18, 0x33FFFFFF, 1));
            button.setOnClickListener(v -> {
                try { startActivity(new Intent(action)); } catch(Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            });
        }
        new AlertDialog.Builder(this).setView(box).setNegativeButton("Close", (d,w)->d.dismiss()).show();
    }
}

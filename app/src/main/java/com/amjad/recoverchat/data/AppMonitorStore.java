package com.amjad.recoverchat.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.amjad.recoverchat.model.MonitoredApp;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;

public class AppMonitorStore {

    private static AppMonitorStore instance;
    private final SharedPreferences prefs;
    private final Gson gson = new Gson();
    private static final String KEY_MONITORED_APPS = "monitored_apps";

    private AppMonitorStore(Context context) {
        prefs = context.getSharedPreferences("recoverchat_prefs", Context.MODE_PRIVATE);
    }

    public static synchronized AppMonitorStore getInstance(Context context) {
        if (instance == null) instance = new AppMonitorStore(context.getApplicationContext());
        return instance;
    }

    public List<MonitoredApp> getMonitoredApps() {
        String json = prefs.getString(KEY_MONITORED_APPS, null);
        if (json == null) {
            // Default: WhatsApp only
            List<MonitoredApp> defaults = new ArrayList<>();
            defaults.add(new MonitoredApp("WhatsApp", "com.whatsapp", true));
            return defaults;
        }
        List<MonitoredApp> result = gson.fromJson(json,
                new TypeToken<List<MonitoredApp>>(){}.getType());
        return result != null ? result : new ArrayList<>();
    }

    public void saveMonitoredApps(List<MonitoredApp> apps) {
        prefs.edit().putString(KEY_MONITORED_APPS, gson.toJson(apps)).apply();
    }

    public boolean isAppMonitored(String packageName) {
        for (MonitoredApp app : getMonitoredApps()) {
            if (app.getPackageName().equals(packageName) && app.isEnabled()) {
                return true;
            }
        }
        return false;
    }

    public void addApp(MonitoredApp app) {
        List<MonitoredApp> list = getMonitoredApps();
        // Duplicate check
        for (MonitoredApp m : list) {
            if (m.getPackageName().equals(app.getPackageName())) return;
        }
        list.add(app);
        saveMonitoredApps(list);
    }

    public void removeApp(String packageName) {
        List<MonitoredApp> list = getMonitoredApps();
        list.removeIf(m -> m.getPackageName().equals(packageName));
        saveMonitoredApps(list);
    }

    public void toggleApp(String packageName, boolean enabled) {
        List<MonitoredApp> list = getMonitoredApps();
        for (MonitoredApp m : list) {
            if (m.getPackageName().equals(packageName)) {
                m.setEnabled(enabled);
                break;
            }
        }
        saveMonitoredApps(list);
    }
}
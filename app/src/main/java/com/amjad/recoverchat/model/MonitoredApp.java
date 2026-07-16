package com.amjad.recoverchat.model;

public class MonitoredApp {
    private String appName;
    private String packageName;
    private boolean isEnabled;

    public MonitoredApp() {}

    public MonitoredApp(String appName, String packageName, boolean isEnabled) {
        this.appName = appName;
        this.packageName = packageName;
        this.isEnabled = isEnabled;
    }

    public String getAppName() { return appName; }
    public String getPackageName() { return packageName; }
    public boolean isEnabled() { return isEnabled; }
    public void setEnabled(boolean enabled) { this.isEnabled = enabled; }
    public void setAppName(String appName) { this.appName = appName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
}
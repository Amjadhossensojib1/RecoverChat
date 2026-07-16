package com.amjad.recoverchat.ui.settingsFragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amjad.recoverchat.R;
import com.amjad.recoverchat.data.AppMonitorStore;
import com.amjad.recoverchat.data.MessageStore;
import com.amjad.recoverchat.model.MonitoredApp;
import com.amjad.recoverchat.utils.MonitoredAppAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class SettingsFragment extends Fragment {

    public static final String PREF_NAME = "app_settings";
    public static final String KEY_WHATSAPP = "monitor_whatsapp";
    public static final String KEY_WHATSAPP_BIZ = "monitor_whatsapp_business";
    public static final String KEY_TELEGRAM = "monitor_telegram";
    public static final String KEY_MESSENGER = "monitor_messenger";
    public static final String KEY_INSTAGRAM = "monitor_instagram";
    public static final String KEY_AUTO_START = "auto_start";

    private SharedPreferences prefs;
    private AppMonitorStore appMonitorStore;

    private SwitchMaterial switchWhatsApp, switchWhatsAppBusiness,
            switchTelegram, switchMessenger, switchInstagram, switchAutoStart;
    private TextView tvWhatsAppStatus, tvWhatsAppBizStatus,
            tvTelegramStatus, tvMessengerStatus, tvInstagramStatus;

    private MonitoredAppAdapter customAppAdapter;
    private List<MonitoredApp> customAppList;
    private TextView tvNoCustomApps;

    public SettingsFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        appMonitorStore = AppMonitorStore.getInstance(requireContext());

        initFixedSwitches(view);
        loadFixedSettings();
        setupFixedSwitchListeners();
        setupCustomAppsSection(view);
        setupAddButton(view);
        setupGeneralSettings(view);

        return view;
    }

    private void initFixedSwitches(View view) {
        switchWhatsApp = view.findViewById(R.id.switchWhatsApp);
        switchWhatsAppBusiness = view.findViewById(R.id.switchWhatsAppBusiness);
        switchTelegram = view.findViewById(R.id.switchTelegram);
        switchMessenger = view.findViewById(R.id.switchMessenger);
        switchInstagram = view.findViewById(R.id.switchInstagram);

        tvWhatsAppStatus = view.findViewById(R.id.tvWhatsAppStatus);
        tvWhatsAppBizStatus = view.findViewById(R.id.tvWhatsAppBizStatus);
        tvTelegramStatus = view.findViewById(R.id.tvTelegramStatus);
        tvMessengerStatus = view.findViewById(R.id.tvMessengerStatus);
        tvInstagramStatus = view.findViewById(R.id.tvInstagramStatus);
    }
    private void loadFixedSettings() {
        switchWhatsApp.setChecked(prefs.getBoolean(KEY_WHATSAPP, true));
        switchWhatsAppBusiness.setChecked(prefs.getBoolean(KEY_WHATSAPP_BIZ, false));
        switchTelegram.setChecked(prefs.getBoolean(KEY_TELEGRAM, false));
        switchMessenger.setChecked(prefs.getBoolean(KEY_MESSENGER, false));
        switchInstagram.setChecked(prefs.getBoolean(KEY_INSTAGRAM, false));

        updateStatus(tvWhatsAppStatus, switchWhatsApp.isChecked());
        updateStatus(tvWhatsAppBizStatus, switchWhatsAppBusiness.isChecked());
        updateStatus(tvTelegramStatus, switchTelegram.isChecked());
        updateStatus(tvMessengerStatus, switchMessenger.isChecked());
        updateStatus(tvInstagramStatus, switchInstagram.isChecked());
    }
    private void setupFixedSwitchListeners() {
        switchWhatsApp.setOnCheckedChangeListener((b, on) -> {
            prefs.edit().putBoolean(KEY_WHATSAPP, on).apply();
            updateStatus(tvWhatsAppStatus, on);
        });
        switchWhatsAppBusiness.setOnCheckedChangeListener((b, on) -> {
            prefs.edit().putBoolean(KEY_WHATSAPP_BIZ, on).apply();
            updateStatus(tvWhatsAppBizStatus, on);
        });
        switchTelegram.setOnCheckedChangeListener((b, on) -> {
            prefs.edit().putBoolean(KEY_TELEGRAM, on).apply();
            updateStatus(tvTelegramStatus, on);
        });
        switchMessenger.setOnCheckedChangeListener((b, on) -> {
            prefs.edit().putBoolean(KEY_MESSENGER, on).apply();
            updateStatus(tvMessengerStatus, on);
        });
        switchInstagram.setOnCheckedChangeListener((b, on) -> {
            prefs.edit().putBoolean(KEY_INSTAGRAM, on).apply();
            updateStatus(tvInstagramStatus, on);
        });
    }

    private void setupCustomAppsSection(View view) {
        tvNoCustomApps = view.findViewById(R.id.tvNoCustomApps);
        RecyclerView recycler = view.findViewById(R.id.recyclerCustomApps);
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        recycler.setNestedScrollingEnabled(false);

        customAppList = appMonitorStore.getMonitoredApps();
        customAppAdapter = new MonitoredAppAdapter(requireContext(), customAppList);
        recycler.setAdapter(customAppAdapter);

        checkCustomEmptyState();

        customAppAdapter.setOnToggleListener((app, isEnabled) -> {
            appMonitorStore.toggleApp(app.getPackageName(), isEnabled);
            Toast.makeText(getContext(),
                    app.getAppName() + (isEnabled ? " ON" : " OFF"),
                    Toast.LENGTH_SHORT).show();
        });

        customAppAdapter.setOnRemoveListener((app, position) ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Remove " + app.getAppName() + "?")
                        .setMessage("Stop monitoring deleted messages from this app?")
                        .setPositiveButton("Remove", (d, w) -> {
                            appMonitorStore.removeApp(app.getPackageName());
                            customAppAdapter.removeItem(position);
                            checkCustomEmptyState();
                            Toast.makeText(getContext(),
                                    app.getAppName() + " removed", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show()
        );
    }
    private void setupAddButton(View view) {
        MaterialButton btnAddApp = view.findViewById(R.id.btnAddApp);
        btnAddApp.setOnClickListener(v -> showAddAppDialog());
    }
    private void showAddAppDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_app, null);

        RecyclerView recyclerInstalled = dialogView.findViewById(R.id.recyclerInstalledApps);
        TextInputEditText etSearch = dialogView.findViewById(R.id.etSearchApp);
        recyclerInstalled.setLayoutManager(new LinearLayoutManager(getContext()));

        List<MonitoredApp> installedApps = getInstalledApps();
        final List<MonitoredApp> filtered = new ArrayList<>(installedApps);

        RecyclerView.Adapter<RecyclerView.ViewHolder> dialogAdapter =
                new RecyclerView.Adapter<RecyclerView.ViewHolder>() {

                    @Override
                    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
                        View v = LayoutInflater.from(parent.getContext())
                                .inflate(R.layout.item_installed_app, parent, false);
                        return new RecyclerView.ViewHolder(v) {};
                    }

                    @Override
                    public void onBindViewHolder(RecyclerView.ViewHolder holder, int pos) {
                        MonitoredApp app = filtered.get(pos);
                        TextView tvName = holder.itemView.findViewById(R.id.tvInstalledAppName);
                        ImageView img = holder.itemView.findViewById(R.id.imgInstalledAppIcon);

                        tvName.setText(app.getAppName());

                        try {
                            Drawable icon = requireContext().getPackageManager()
                                    .getApplicationIcon(app.getPackageName());
                            img.setImageDrawable(icon);
                        } catch (PackageManager.NameNotFoundException e) {
                            img.setImageResource(R.drawable.ic_default_avatar);
                        }

                        holder.itemView.setOnClickListener(v -> {
                            // Already added check
                            for (MonitoredApp m : customAppList) {
                                if (m.getPackageName().equals(app.getPackageName())) {
                                    Toast.makeText(getContext(),
                                            app.getAppName() + " already added",
                                            Toast.LENGTH_SHORT).show();
                                    return;
                                }
                            }
                            appMonitorStore.addApp(app);
                            customAppList.add(app);
                            customAppAdapter.notifyItemInserted(customAppList.size() - 1);
                            checkCustomEmptyState();
                            Toast.makeText(getContext(),
                                    app.getAppName() + " added ✓", Toast.LENGTH_SHORT).show();
                        });
                    }

                    @Override
                    public int getItemCount() { return filtered.size(); }
                };

        recyclerInstalled.setAdapter(dialogAdapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int i, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int i, int b, int c) {
                filtered.clear();
                String q = s.toString().toLowerCase();
                if (q.isEmpty()) {
                    filtered.addAll(installedApps);
                } else {
                    for (MonitoredApp app : installedApps) {
                        if (app.getAppName().toLowerCase().contains(q)) {
                            filtered.add(app);
                        }
                    }
                }
                dialogAdapter.notifyDataSetChanged();
            }
        });
        new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setNegativeButton("Close", null)
                .show();
    }
    private List<MonitoredApp> getInstalledApps() {
        List<MonitoredApp> list = new ArrayList<>();
        PackageManager pm = requireContext().getPackageManager();
        List<ApplicationInfo> apps = pm.getInstalledApplications(
                PackageManager.GET_META_DATA);

        for (ApplicationInfo info : apps) {
            if ((info.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
                String name = pm.getApplicationLabel(info).toString();
                list.add(new MonitoredApp(name, info.packageName, true));
            }
        }
        list.sort((a, b) -> a.getAppName().compareToIgnoreCase(b.getAppName()));
        return list;
    }


    private void setupGeneralSettings(View view) {
        switchAutoStart = view.findViewById(R.id.switchAutoStart);
        switchAutoStart.setChecked(prefs.getBoolean(KEY_AUTO_START, true));
        switchAutoStart.setOnCheckedChangeListener((b, on) ->
                prefs.edit().putBoolean(KEY_AUTO_START, on).apply());

        LinearLayout btnClearData = view.findViewById(R.id.btnClearData);
        btnClearData.setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Clear All Data")
                        .setMessage("This will delete all saved messages. Are you sure?")
                        .setPositiveButton("Delete", (d, w) -> {
                            MessageStore.getInstance(requireContext()).clearAllData();
                            Toast.makeText(getContext(),
                                    "All data cleared", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show()
        );
    }

    private void updateStatus(TextView tv, boolean isEnabled) {
        tv.setText(isEnabled ? "Monitoring active" : "Tap to enable");
        tv.setTextColor(isEnabled ? 0xFF4CAF50 : 0xFF9E9E9E);
    }
    private void checkCustomEmptyState() {
        if (tvNoCustomApps != null) {
            tvNoCustomApps.setVisibility(
                    customAppList.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }
}
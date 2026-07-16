package com.amjad.recoverchat.ui.permissionActivity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.amjad.recoverchat.ui.DashboardActivity.DashboardActivity;
import com.amjad.recoverchat.R;
import com.google.android.material.button.MaterialButton;

import android.Manifest;

public class PermissionActivity extends AppCompatActivity {

    private MaterialButton btnContinue, btnAllowAll;
    private Button btnRequestNotification, btnRequestMedia, btnRequestBattery, btnRequestNotificationListener;
    private TextView tvNotificationStatus, tvMediaStatus, tvBatteryStatus, tvNotificationListenerStatus;

    private boolean notificationGranted = false;
    private boolean mediaGranted = false;
    private boolean batteryOptimizationIgnored = false;
    private boolean notificationListenerEnabled = false;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                notificationGranted = granted;
                if (!granted) {
                    showToast("Notification permission denied");
                }
                updateUi();
            });

    private final ActivityResultLauncher<String> mediaPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                mediaGranted = granted;
                if (!granted) {
                    showToast("Media permission denied");
                }
                updateUi();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        checkAllPermissions();
        if (allPermissionsGranted()) {
            goToDashboard();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_permission);

        initViews();
        setupClickListeners();
        updateUi();
    }

    private void initViews() {
        btnContinue = findViewById(R.id.btnContinue);
        btnAllowAll = findViewById(R.id.btnAllowAll);
        btnRequestNotification = findViewById(R.id.btnRequestNotification);
        btnRequestMedia = findViewById(R.id.btnRequestMedia);
        btnRequestBattery = findViewById(R.id.btnRequestBattery);
        btnRequestNotificationListener = findViewById(R.id.btnRequestNotificationListener);

        tvNotificationStatus = findViewById(R.id.tvNotificationStatus);
        tvMediaStatus = findViewById(R.id.tvMediaStatus);
        tvBatteryStatus = findViewById(R.id.tvBatteryStatus);
        tvNotificationListenerStatus = findViewById(R.id.tvNotificationListenerStatus);
    }
    private void setupClickListeners() {
        btnAllowAll.setOnClickListener(v -> requestAllPermissions());
        btnRequestNotification.setOnClickListener(v -> requestNotificationPermission());
        btnRequestMedia.setOnClickListener(v -> requestMediaPermission());
        btnRequestBattery.setOnClickListener(v -> requestBatteryOptimizationExemption());
        btnRequestNotificationListener.setOnClickListener(v -> requestNotificationListenerAccess());

        btnContinue.setOnClickListener(v -> {
            if (allPermissionsGranted()) {
                goToDashboard();
            } else {
                showToast("Please grant all permissions first");
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkAllPermissions();

        if (btnContinue == null) {
            return;
        }

        if (allPermissionsGranted()) {
            goToDashboard();
            return;
        }

        updateUi();
    }
    private boolean allPermissionsGranted() {
        return notificationGranted && mediaGranted && batteryOptimizationIgnored && notificationListenerEnabled;
    }
    private void goToDashboard() {
        startActivity(new Intent(PermissionActivity.this, DashboardActivity.class));
        finish();
    }

    private void requestAllPermissions() {
        boolean hasPendingRequest = false;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                hasPendingRequest = true;
            } else {
                notificationGranted = true;
            }
        } else {
            notificationGranted = true;
        }

        String mediaPermission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            mediaPermission = Manifest.permission.READ_MEDIA_IMAGES;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            mediaPermission = Manifest.permission.READ_EXTERNAL_STORAGE;
        } else {
            mediaGranted = true;
            mediaPermission = null;
        }

        if (mediaPermission != null && ContextCompat.checkSelfPermission(this, mediaPermission)
                != PackageManager.PERMISSION_GRANTED) {
            mediaPermissionLauncher.launch(mediaPermission);
            hasPendingRequest = true;
        } else if (mediaPermission != null) {
            mediaGranted = true;
        }

        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
            Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
            hasPendingRequest = true;
        } else {
            batteryOptimizationIgnored = true;
        }

        if (!isNotificationListenerEnabled()) {
            startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
            hasPendingRequest = true;
        } else {
            notificationListenerEnabled = true;
        }

        updateUi();

        if (!hasPendingRequest) {
            if (allPermissionsGranted()) {
                showToast("All permissions already granted!");
                goToDashboard();
            } else {
                showToast("Please grant all permissions manually");
            }
        } else {
            showToast("Please grant all permissions when prompted");
        }
    }
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            } else {
                notificationGranted = true;
                updateUi();
            }
        } else {
            notificationGranted = true;
            updateUi();
        }
    }
    private void requestMediaPermission() {
        String permission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        } else {
            mediaGranted = true;
            updateUi();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            mediaPermissionLauncher.launch(permission);
        } else {
            mediaGranted = true;
            updateUi();
        }
    }

    @SuppressLint("BatteryLife")
    private void requestBatteryOptimizationExemption() {
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (pm != null && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
            Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);

        } else {
            batteryOptimizationIgnored = true;
            updateUi();
        }
    }

    private void requestNotificationListenerAccess() {
        if (!isNotificationListenerEnabled()) {
            Toast.makeText(this,
                    "Find RecoverChat in the list and turn it ON",
                    Toast.LENGTH_LONG).show();
            startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
        } else {
            notificationListenerEnabled = true;
            updateUi();
        }
    }

    private boolean isNotificationListenerEnabled() {
        String enabledListeners = Settings.Secure.getString(
                getContentResolver(), "enabled_notification_listeners");
        return enabledListeners != null && enabledListeners.contains(getPackageName());
    }

    private void checkAllPermissions() {
        // Check Notification
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationGranted = ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        } else {
            notificationGranted = true;
        }

        String mediaPermission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            mediaPermission = Manifest.permission.READ_MEDIA_IMAGES;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            mediaPermission = Manifest.permission.READ_EXTERNAL_STORAGE;
        } else {
            mediaGranted = true;
            mediaPermission = null;
        }

        if (mediaPermission != null) {
            mediaGranted = ContextCompat.checkSelfPermission(this, mediaPermission)
                    == PackageManager.PERMISSION_GRANTED;
        }

        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        batteryOptimizationIgnored = pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());

        notificationListenerEnabled = isNotificationListenerEnabled();
    }

    private void updateUi() {
        tvNotificationStatus.setText(notificationGranted ? "✓" : "✗");
        tvNotificationStatus.setBackgroundResource(notificationGranted ?
                R.drawable.status_circle_green : R.drawable.status_circle_red);

        tvMediaStatus.setText(mediaGranted ? "✓" : "✗");
        tvMediaStatus.setBackgroundResource(mediaGranted ?
                R.drawable.status_circle_green : R.drawable.status_circle_red);

        tvBatteryStatus.setText(batteryOptimizationIgnored ? "✓" : "✗");
        tvBatteryStatus.setBackgroundResource(batteryOptimizationIgnored ?
                R.drawable.status_circle_green : R.drawable.status_circle_red);

        tvNotificationListenerStatus.setText(notificationListenerEnabled ? "✓" : "✗");
        tvNotificationListenerStatus.setBackgroundResource(notificationListenerEnabled ?
                R.drawable.status_circle_green : R.drawable.status_circle_red);

        boolean allGranted = allPermissionsGranted();
        btnContinue.setEnabled(allGranted);

        btnAllowAll.setEnabled(!allGranted);

        btnRequestNotification.setEnabled(!notificationGranted);
        btnRequestMedia.setEnabled(!mediaGranted);
        btnRequestBattery.setEnabled(!batteryOptimizationIgnored);
        btnRequestNotificationListener.setEnabled(!notificationListenerEnabled);
    }
    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
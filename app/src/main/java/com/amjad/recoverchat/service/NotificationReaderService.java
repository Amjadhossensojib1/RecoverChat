package com.amjad.recoverchat.service;

import android.app.Notification;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import com.amjad.recoverchat.data.MessageStore;
import com.amjad.recoverchat.model.DeletedMessage;
import com.amjad.recoverchat.ui.settingsFragment.SettingsFragment;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class NotificationReaderService extends NotificationListenerService {

    private static final String TAG = "NotifReaderService";

    private static final String PKG_WHATSAPP = "com.whatsapp";
    private static final String PKG_WHATSAPP_BIZ = "com.whatsapp.w4b";
    private static final String PKG_TELEGRAM = "org.telegram.messenger";
    private static final String PKG_MESSENGER = "com.facebook.orca";
    private static final String PKG_INSTAGRAM = "com.instagram.android";

    private final Map<String, DeletedMessage> notificationCache = new HashMap<>();

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || sbn.getPackageName() == null) return;

        String pkg = sbn.getPackageName();

        if (!shouldMonitorApp(pkg)) return;

        Notification notification = sbn.getNotification();
        if (notification == null || notification.extras == null) return;

        if ((notification.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return;

        Bundle extras = notification.extras;
        String title = extras.getString(Notification.EXTRA_TITLE);
        CharSequence textSeq = extras.getCharSequence(Notification.EXTRA_TEXT);

        if (title == null || textSeq == null) return;

        String messageText = textSeq.toString();

        if (messageText.toLowerCase().contains("sensitive notification content hidden")) {
            Log.w(TAG, "Content hidden by privacy settings — cannot capture");
            return;
        }

        if (title.equals("WhatsApp") || title.equals("Telegram") ||
                title.equals("Messenger") || title.equals("Instagram")) {
            return;
        }

        String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
        String date = new SimpleDateFormat("dd MMMM", Locale.getDefault()).format(new Date());

        String appLabel = getAppLabel(pkg);

        DeletedMessage msg = new DeletedMessage(
                title,
                messageText,
                time,
                date,
                false
        );
        msg.setAppSource(appLabel);

        // Try to capture the sender's photo from the notification itself
        String avatarPath = extractAndSaveAvatar(notification, msg.getId());
        if (avatarPath != null) {
            msg.setAvatarPath(avatarPath);
        }

        notificationCache.put(sbn.getKey(), msg);
        Log.d(TAG, "Captured [" + appLabel + "]: " + title + " → " + messageText);
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        if (sbn == null || sbn.getPackageName() == null) return;

        String pkg = sbn.getPackageName();
        if (!shouldMonitorApp(pkg)) return;

        String key = sbn.getKey();
        DeletedMessage cachedMsg = notificationCache.get(key);

        if (cachedMsg != null) {

            cachedMsg.setDeleted(true);

            MessageStore.getInstance(getApplicationContext()).saveDeletedMessage(cachedMsg);

            NotificationEventBus.getInstance().postNewDeletedMessage(cachedMsg);

            notificationCache.remove(key);
            Log.d(TAG, "Deleted message saved: [" + cachedMsg.getAppSource() + "] "
                    + cachedMsg.getSenderName() + " → " + cachedMsg.getMessageText());
        }
    }

    // Pulls the contact photo WhatsApp (or other apps) attach to the notification
    // (Notification.EXTRA_LARGE_ICON / getLargeIcon()) and saves it as a local PNG file.
    // Returns the absolute file path, or null if no photo was available.
    private String extractAndSaveAvatar(Notification notification, String messageId) {
        try {
            Bitmap bitmap = null;

            // Modern API (Android 5.0+): Icon object
            android.graphics.drawable.Icon icon = notification.getLargeIcon();
            if (icon != null) {
                Drawable drawable = icon.loadDrawable(getApplicationContext());
                if (drawable instanceof BitmapDrawable) {
                    bitmap = ((BitmapDrawable) drawable).getBitmap();
                }
            }

            // Fallback: legacy extras key (some apps still use this)
            if (bitmap == null && notification.extras != null) {
                Object legacyIcon = notification.extras.get(Notification.EXTRA_LARGE_ICON);
                if (legacyIcon instanceof Bitmap) {
                    bitmap = (Bitmap) legacyIcon;
                }
            }

            if (bitmap == null) return null;

            File avatarDir = new File(getApplicationContext().getFilesDir(), "avatars");
            if (!avatarDir.exists()) avatarDir.mkdirs();

            File avatarFile = new File(avatarDir, "avatar_" + messageId + ".png");
            try (FileOutputStream out = new FileOutputStream(avatarFile)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            }

            return avatarFile.getAbsolutePath();

        } catch (Exception e) {
            Log.w(TAG, "Could not extract avatar from notification", e);
            return null;
        }
    }

    private boolean shouldMonitorApp(String pkg) {
        SharedPreferences settings = getSharedPreferences(
                SettingsFragment.PREF_NAME, Context.MODE_PRIVATE);

        switch (pkg) {
            case PKG_WHATSAPP:
                return settings.getBoolean(SettingsFragment.KEY_WHATSAPP, true);
            case PKG_WHATSAPP_BIZ:
                return settings.getBoolean(SettingsFragment.KEY_WHATSAPP_BIZ, false);
            case PKG_TELEGRAM:
                return settings.getBoolean(SettingsFragment.KEY_TELEGRAM, false);
            case PKG_MESSENGER:
                return settings.getBoolean(SettingsFragment.KEY_MESSENGER, false);
            case PKG_INSTAGRAM:
                return settings.getBoolean(SettingsFragment.KEY_INSTAGRAM, false);
            default:
                return false;
        }
    }

    private String getAppLabel(String pkg) {
        switch (pkg) {
            case PKG_WHATSAPP: return "WhatsApp";
            case PKG_WHATSAPP_BIZ: return "WhatsApp Business";
            case PKG_TELEGRAM: return "Telegram";
            case PKG_MESSENGER: return "Messenger";
            case PKG_INSTAGRAM: return "Instagram";
            default: return "Unknown";
        }
    }

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        Log.d(TAG, "Notification listener connected");
    }

    @Override
    public void onListenerDisconnected() {
        super.onListenerDisconnected();
        Log.d(TAG, "Notification listener disconnected");
    }
}
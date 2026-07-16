package com.amjad.recoverchat.service;

import android.os.Handler;
import android.os.Looper;

import com.amjad.recoverchat.model.DeletedMessage;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class NotificationEventBus {

    public interface Listener {
        void onNewDeletedMessage(DeletedMessage message);
    }

    private static NotificationEventBus instance;

    // Thread-safe: safe to register/unregister while an event is being dispatched
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static NotificationEventBus getInstance() {
        if (instance == null) instance = new NotificationEventBus();
        return instance;
    }

    public void register(Listener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void unregister(Listener listener) {
        listeners.remove(listener);
    }

    public void postNewDeletedMessage(DeletedMessage message) {
        // Always deliver on the main/UI thread, regardless of which thread
        // NotificationListenerService called this from.
        mainHandler.post(() -> {
            for (Listener l : listeners) {
                l.onNewDeletedMessage(message);
            }
        });
    }
}
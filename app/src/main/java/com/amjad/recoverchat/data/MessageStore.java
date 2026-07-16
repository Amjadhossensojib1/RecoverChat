package com.amjad.recoverchat.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.amjad.recoverchat.model.DeletedMessage;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class MessageStore {

    private static MessageStore instance;
    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    private static final String KEY_HOME_MESSAGES = "deleted_messages";
    private static final String KEY_MEDIA_MESSAGES = "media_messages";

    private MessageStore(Context context) {
        prefs = context.getSharedPreferences("recoverchat_prefs", Context.MODE_PRIVATE);
    }

    public static synchronized MessageStore getInstance(Context context) {
        if (instance == null) instance = new MessageStore(context.getApplicationContext());
        return instance;
    }

    // Every unsent message is stored as its OWN entry — full history is preserved.
    // Nothing is merged or overwritten here.
    public void saveDeletedMessage(DeletedMessage message) {
        List<DeletedMessage> list = getAllDeletedMessages();
        list.add(0, message); // newest first
        prefs.edit().putString(KEY_HOME_MESSAGES, gson.toJson(list)).apply();
    }

    // Raw full history — every single unsent message, all senders mixed together.
    public List<DeletedMessage> getAllDeletedMessages() {
        String json = prefs.getString(KEY_HOME_MESSAGES, null);
        if (json == null) return new ArrayList<>();
        List<DeletedMessage> result = gson.fromJson(json,
                new TypeToken<List<DeletedMessage>>(){}.getType());
        return result != null ? result : new ArrayList<>();
    }

    // For HomeFragment: one row per sender, showing only their most recent message.
    // Since getAllDeletedMessages() is already newest-first, the first occurrence
    // of each sender we hit while scanning IS their latest message.
    public List<DeletedMessage> getHomeMessages() {
        List<DeletedMessage> fullHistory = getAllDeletedMessages();
        List<DeletedMessage> grouped = new ArrayList<>();
        Set<String> seenSenders = new LinkedHashSet<>();

        for (DeletedMessage m : fullHistory) {
            String sender = m.getSenderName();
            if (sender == null) continue;
            if (seenSenders.add(sender)) {
                grouped.add(m); // first time seeing this sender = their latest message
            }
        }
        return grouped;
    }

    // For ChatDetailActivity: every message ever unsent by this specific sender,
    // newest first.
    public List<DeletedMessage> getMessagesForSender(String senderName) {
        List<DeletedMessage> result = new ArrayList<>();
        if (senderName == null) return result;

        for (DeletedMessage m : getAllDeletedMessages()) {
            if (senderName.equals(m.getSenderName())) {
                result.add(m);
            }
        }
        return result;
    }

    public void removeHomeMessage(DeletedMessage target) {
        if (target == null || target.getId() == null) return;
        List<DeletedMessage> list = getAllDeletedMessages();
        list.removeIf(m -> m.getId() != null && m.getId().equals(target.getId()));
        prefs.edit().putString(KEY_HOME_MESSAGES, gson.toJson(list)).apply();
    }

    public void removeHomeMessageByIndex(int index) {
        List<DeletedMessage> list = getAllDeletedMessages();
        if (index >= 0 && index < list.size()) {
            list.remove(index);
            prefs.edit().putString(KEY_HOME_MESSAGES, gson.toJson(list)).apply();
        }
    }

    public void saveToMedia(DeletedMessage message) {
        List<DeletedMessage> list = getAllMediaMessages();
        for (DeletedMessage m : list) {
            if (m.getId() != null && m.getId().equals(message.getId())) {
                return; // truly the same message — skip
            }
        }
        list.add(0, message);
        prefs.edit().putString(KEY_MEDIA_MESSAGES, gson.toJson(list)).apply();
    }

    public List<DeletedMessage> getAllMediaMessages() {
        String json = prefs.getString(KEY_MEDIA_MESSAGES, null);
        if (json == null) return new ArrayList<>();
        List<DeletedMessage> result = gson.fromJson(json,
                new TypeToken<List<DeletedMessage>>(){}.getType());
        return result != null ? result : new ArrayList<>();
    }

    public void clearAllData() {
        prefs.edit()
                .remove(KEY_HOME_MESSAGES)
                .remove(KEY_MEDIA_MESSAGES)
                .apply();
    }
}
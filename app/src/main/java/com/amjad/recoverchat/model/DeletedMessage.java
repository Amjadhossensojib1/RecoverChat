package com.amjad.recoverchat.model;

import java.util.UUID;

public class DeletedMessage {
    private String id;
    private String senderName;
    private String messageText;
    private String time;
    private String date;
    private boolean isDeleted;
    private String appSource;
    private String avatarPath; // local file path to the captured contact photo, may be null

    public DeletedMessage() {
        this.id = UUID.randomUUID().toString();
    }

    public DeletedMessage(String senderName, String messageText, String time,
                          String date, boolean isDeleted) {
        this.id = UUID.randomUUID().toString();
        this.senderName = senderName;
        this.messageText = messageText;
        this.time = time;
        this.date = date;
        this.isDeleted = isDeleted;
        this.appSource = "WhatsApp";
    }

    public DeletedMessage(String senderName, String messageText, String time) {
        this.id = UUID.randomUUID().toString();
        this.senderName = senderName;
        this.messageText = messageText;
        this.time = time;
        this.date = "";
        this.isDeleted = false;
        this.appSource = "WhatsApp";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSenderName() { return senderName; }
    public String getMessageText() { return messageText; }
    public String getTime() { return time; }
    public String getDate() { return date; }
    public boolean isDeleted() { return isDeleted; }
    public String getAppSource() { return appSource; }
    public String getAvatarPath() { return avatarPath; }

    public void setSenderName(String senderName) { this.senderName = senderName; }
    public void setMessageText(String messageText) { this.messageText = messageText; }
    public void setTime(String time) { this.time = time; }
    public void setDate(String date) { this.date = date; }
    public void setDeleted(boolean deleted) { this.isDeleted = deleted; }
    public void setAppSource(String appSource) { this.appSource = appSource; }
    public void setAvatarPath(String avatarPath) { this.avatarPath = avatarPath; }
}
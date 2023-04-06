package com.tomuli.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "imessage_table")
public final class IMessageEntity {
    @PrimaryKey()
    private int imessgaeID;
    private int userID;
    private String messageContent;
    private long time;

    public int getImessgaeID() {
        return imessgaeID;
    }

    public void setImessgaeID(int imessgaeID) {
        this.imessgaeID = imessgaeID;
    }

    public int getUserID() {
        return userID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public String getMessageContent() {
        return messageContent;
    }

    public void setMessageContent(String messageContent) {
        this.messageContent = messageContent;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    @Override
    public String toString() {
        return "IMessageEntity{" +
                "imessgaeID=" + imessgaeID +
                ", messageContent='" + messageContent + '\'' +
                ", time=" + time +
                '}';
    }
}

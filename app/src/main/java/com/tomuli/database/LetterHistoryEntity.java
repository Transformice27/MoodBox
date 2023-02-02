package com.tomuli.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "letter_table")
public final class LetterHistoryEntity {

    @PrimaryKey()
    private int letterID;
    private String letterJson;
    private long time;
    private int type; // 0信封， 1小说

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public int getLetterID() {
        return letterID;
    }

    public void setLetterID(int letterID) {
        this.letterID = letterID;
    }

    public String getLetterJson() {
        return letterJson;
    }

    public void setLetterJson(String letterJson) {
        this.letterJson = letterJson;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "IllustHistoryEntity{" +
                "illustID=" + letterID +
                ", illustJson='" + letterJson + '\'' +
                ", time=" + time +
                ", type=" + type +
                '}';
    }
}

package com.tomuli.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "letter_recmd_table")
public final class LetterRecmdEntity {

    public int getLetterId() {
        return letterId;
    }

    public void setLetterId(int letterId) {
        this.letterId = letterId;
    }

    public String getLetterJson() {
        return letterJson;
    }

    public void setLetterJson(String letterJson) {
        this.letterJson = letterJson;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    @PrimaryKey()
    private int letterId;
    private String letterJson;
    private long time;

    @Override
    public String toString() {
        return "IllustHistoryEntity{" +
                "letterID=" + letterId +
                ", letterJson='" + letterJson + '\'' +
                ", time=" + time +
                '}';
    }
}

package com.tomuli.model;

import java.util.Date;

public class UserDailyInfo {

    String dailyTitle;
    String date;
    String dailyContent;
    String dailyMood;

    public String getDailyTitle() {
        return dailyTitle;
    }

    public void setDailyTitle(String dailyTitle) {
        this.dailyTitle = dailyTitle;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getContent() {
        return dailyContent;
    }

    public void setContent(String dailyContent) {
        this.dailyContent = dailyContent;
    }

    public String getMood() {
        return dailyMood;
    }

    public void setMood(String dailyMood) {
        this.dailyMood = dailyMood;
    }

    public UserDailyInfo(String dailyTitle, String date, String dailyContent, String dailyMood) {
        this.dailyTitle = dailyTitle;
        this.date = date;
        this.dailyContent = dailyContent;
        this.dailyMood = dailyMood;
    }
}

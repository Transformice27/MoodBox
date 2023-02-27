package com.tomuli.models;

import android.text.TextUtils;

import java.io.Serializable;
import java.util.Calendar;

public class ProfileBean implements Serializable {
    /**
     * gender :
     * birth : 1997-10-23
     * birth_day : 10-23
     * birth_year : 1997
     * job : 艺术家
     * total_follow_users : 296
     * total_letters : 40
     * total_moodbox : 0
     * total_calendar : 0
     * total_letters_like_public : 37
     * background_image_url : null
     */

    private String gender;
    private String birth;
    private String birth_day;
    private int birth_year;
    private String job;
    private int total_follow_users;
    private int total_mypixiv_users;
    private int total_letters;
    private int total_moodbox;
    private int total_calendar;
    private int total_letters_like_public;
    private String background_image_url;

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getBirth() {
        return birth;
    }

    public void setBirth(String birth) {
        this.birth = birth;
    }

    public String getBirth_day() {
        return birth_day;
    }

    public void setBirth_day(String birth_day) {
        this.birth_day = birth_day;
    }

    public int getBirth_year() {
        return birth_year;
    }

    public void setBirth_year(int birth_year) {
        this.birth_year = birth_year;
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }

    public int getTotal_follow_users() {
        return total_follow_users;
    }

    public void setTotal_follow_users(int total_follow_users) {
        this.total_follow_users = total_follow_users;
    }

    public int getTotal_mypixiv_users() {
        return total_mypixiv_users;
    }

    public void setTotal_mypixiv_users(int total_mypixiv_users) {
        this.total_mypixiv_users = total_mypixiv_users;
    }

    public int getTotal_letters() {
        return total_letters;
    }

    public void setTotal_letters(int total_letters) {
        this.total_letters = total_letters;
    }

    public int getTotal_letters_bookmarks_public() {
        return total_letters_like_public;
    }

    public void setTotal_letters_bookmarks_public(int total_letters_like_public) {
        this.total_letters_like_public = total_letters_like_public;
    }

    public String getBackground_image_url() {
        return background_image_url;
    }

    public void setBackground_image_url(String background_image_url) {
        this.background_image_url = background_image_url;
    }

    public int getTotal_moodbox() {
        return total_moodbox;
    }

    public void setTotal_moodbox(int total_moodbox) {
        this.total_moodbox = total_moodbox;
    }

    public int getTotal_calendar() {
        return total_calendar;
    }

    public void setTotal_calendar(int total_calendar) {
        this.total_calendar = total_calendar;
    }

    public String getContent() {
        String result = "";
        if ("male".equals(gender)) {
            result += "男性";
        } else if ("female".equals(gender)) {
            result += "女性";
        } else {
            result += "未知性别";
        }

        if (birth_year > 0) {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int age = year - birth_year;

            if (!TextUtils.isEmpty(result)) {
                result = result + "/" + age + "岁";
            } else {
                result += age + "岁";
            }
        }

        if (!TextUtils.isEmpty(birth_day)) {
            if (!TextUtils.isEmpty(result)) {
                result = result + "/" + birth_day + "生日";
            } else {
                result += birth_day + "生日";
            }
        }

        if (!TextUtils.isEmpty(job)) {
            if (!TextUtils.isEmpty(result)) {
                result = result + "/" + job;
            } else {
                result += job;
            }
        }


        return result;
    }
}

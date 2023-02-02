package com.tomuli.models;

import java.io.Serializable;

public class UserBean implements Serializable, UserContainer, Starable {
    /**
     * profile_image_urls : {"px_16x16":"https://i.pximg.net/user-profile/img/2018/06/20/23/27/47/14384932_69771f95cafdac1a1d3da88fcfe4ecab_16.jpg","px_50x50":"https://i.pximg.net/user-profile/img/2018/06/20/23/27/47/14384932_69771f95cafdac1a1d3da88fcfe4ecab_50.jpg","px_170x170":"https://i.pximg.net/user-profile/img/2018/06/20/23/27/47/14384932_69771f95cafdac1a1d3da88fcfe4ecab_170.jpg"}
     * id : 31655571
     * name : details
     * account : mercisbv
     * mail_address : 290071582@qq.com
     * is_mail_authorized : true
     */

    private ProfileImageUrlsBean profile_image_urls;
    private int id;
    private String username;
    private String comment;
    private String account;
    private String password;
    private String mail_address;
    private boolean is_login;
    private boolean is_followed;
    private long last_token_time = -1;
    private boolean is_mail_authorized;

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public long getLastTokenTime() {
        return last_token_time;
    }

    public void setLastTokenTime(long lastTokenTime) {
        this.last_token_time = lastTokenTime;
    }

    public ProfileImageUrlsBean getProfile_image_urls() {
        return profile_image_urls;
    }

    public void setProfile_image_urls(ProfileImageUrlsBean profile_image_urls) {
        this.profile_image_urls = profile_image_urls;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return username;
    }

    public void setName(String username) {
        this.username = username;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getMail_address() {
        return mail_address;
    }

    public void setMail_address(String mail_address) {
        this.mail_address = mail_address;
    }

    public boolean isIs_mail_authorized() {
        return is_mail_authorized;
    }

    public void setIs_mail_authorized(boolean is_mail_authorized) {
        this.is_mail_authorized = is_mail_authorized;
    }

    public String getPassword() {
        return password;
    }

    public boolean isIs_login() {
        return is_login;
    }

    public void setIs_login(boolean is_login) {
        this.is_login = is_login;
    }

    public boolean isIs_followed() {
        return is_followed;
    }

    public void setIs_followed(boolean is_followed) {
        this.is_followed = is_followed;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public int getUserId() {
        return id;
    }

    @Override
    public int getItemID() {
        return 0;
    }

    @Override
    public void setItemID(int id) {

    }

    @Override
    public boolean isItemLiked() {
        return false;
    }

    @Override
    public void setItemLiked(boolean isLiked) {

    }

    @Override
    public String toString() {
        return "UserBean{" +
                "profile_image_urls=" + profile_image_urls +
                ", id=" + id +
                ", name='" + username + '\'' +
                ", comment='" + comment + '\'' +
                ", account='" + account + '\'' +
                ", password='" + password + '\'' +
                ", mail_address='" + mail_address + '\'' +
                ", is_login=" + is_login +
                ", lastTokenTime=" + last_token_time +
                ", is_mail_authorized=" + is_mail_authorized +
                '}';
    }
}

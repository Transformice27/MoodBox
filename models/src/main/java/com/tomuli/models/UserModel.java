package com.tomuli.models;

import java.io.Serializable;

public class UserModel extends UserHolder implements Serializable, UserContainer {

    @Override
    public int getUserId() {
        return getUser().getId();
    }

    private String access_token;
//    private String refresh_token;
    private int expires_in;

    public String getAccess_token() {
        return access_token;
    }

    public void setAccess_token(String access_token) {
        this.access_token = access_token;
    }

//    public String getRefresh_token() {
//        return refresh_token;
//    }
//
//    public void setRefresh_token(String refresh_token) {
//        this.refresh_token = refresh_token;
//    }

    public int getExpires_in() {
        return expires_in;
    }

    public void setExpires_in(int expires_in) {
        this.expires_in = expires_in;
    }

    @Override
    public String toString() {
        return "UserModel{" +
                "access_token=" + access_token +
//                ", refresh_token=" + refresh_token +
                ", expires_in='" + expires_in + '\'' +
                ", user='" + getUser().toString() + '\'' +
                '}';
    }

}

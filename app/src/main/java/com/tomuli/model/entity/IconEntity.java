package com.tomuli.model.entity;

public class IconEntity {
    private String coverUrl;
    private String plateName;

    public IconEntity() {
    }

    public IconEntity(String iUrl, String iName) {
        this.coverUrl = iUrl;
        this.plateName = iName;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public String getName() {
        return plateName;
    }

    public void setiId(String iUrl) {
        this.coverUrl = iUrl;
    }

    public void setiName(String iName) {
        this.plateName = iName;
    }
}

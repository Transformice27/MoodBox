package com.tomuli.core;

import com.tomuli.models.LettersBean;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PageData implements IDWithList<LettersBean>{

    private final String uuid;
    private String nextUrl;
    private final List<LettersBean> letterList;

    public PageData(List<LettersBean> letterList) {
        this.uuid = UUID.randomUUID().toString();
        this.nextUrl = null;
        this.letterList = new ArrayList<>(letterList);
    }

    public PageData(String uuid, String nextUrl, List<LettersBean> letterList) {
        this.uuid = uuid;
        this.nextUrl = nextUrl;
        this.letterList = new ArrayList<>(letterList);
    }

    @Override
    public String getUUID() {
        return uuid;
    }

    @Override
    public List<LettersBean> getList() {
        return letterList;
    }

    public String getNextUrl() {
        return nextUrl;
    }

    public void setNextUrl(String nextUrl) {
        this.nextUrl = nextUrl;
    }
}

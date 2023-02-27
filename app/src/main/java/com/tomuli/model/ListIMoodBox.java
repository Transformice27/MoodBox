package com.tomuli.model;

import com.tomuli.interfaces.ListShow;
import com.tomuli.models.IMoodBoxBean;

import java.io.Serializable;
import java.util.List;

public class ListIMoodBox implements ListShow<IMoodBoxBean>, Serializable {

    private String next_url;
    private List<IMoodBoxBean> moods;
    private Integer pageNum;


    public String getNext_url() {
        return next_url;
    }

    public void setNext_url(String next_url) {
        this.next_url = next_url;
    }

    public List<IMoodBoxBean> getMoods() {
        return moods;
    }

    public void setMoods(List<IMoodBoxBean> moods) {
        this.moods = moods;
    }

    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    @Override
    public List<IMoodBoxBean> getList() {
        return moods;
    }

    @Override
    public String getNextUrl() {
        return next_url;
    }
}

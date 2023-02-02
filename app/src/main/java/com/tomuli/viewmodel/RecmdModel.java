package com.tomuli.viewmodel;

import com.tomuli.models.LettersBean;

import java.util.ArrayList;
import java.util.List;

public class RecmdModel extends BaseModel<LettersBean> {

    public List<LettersBean> getRankList() {
        return rankList;
    }

    private final List<LettersBean> rankList = new ArrayList<>();

}

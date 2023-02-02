package com.tomuli.model;

import com.tomuli.models.LettersBean;

import java.util.List;

public class RecmdLetter extends ListLetter {

    public List<LettersBean> getRanking_letters() {
        return ranking_letters;
    }

    public void setRanking_letters(List<LettersBean> ranking_letters) {
        this.ranking_letters = ranking_letters;
    }

    private List<LettersBean> ranking_letters;
}

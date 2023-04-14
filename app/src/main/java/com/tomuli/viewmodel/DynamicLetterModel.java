package com.tomuli.viewmodel;

import com.tomuli.helper.DeduplicateArrayList;
import com.tomuli.models.LettersBean;

import java.util.List;

public class DynamicLetterModel extends BaseModel<LettersBean> {

    @Override
    public List<LettersBean> getContent() {
        if (content == null) {
            content = new DeduplicateArrayList<>();
        }
        return content;
    }
}

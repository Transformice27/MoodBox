package com.tomuli.model;

import java.io.File;
import java.util.List;

import okhttp3.MultipartBody;

public class LetterPublishBean {
    private String title;
    private String content;
    private List<MultipartBody.Part> files;

    public LetterPublishBean(String title, String content, List<MultipartBody.Part> files) {
        this.title = title;
        this.content = content;
        this.files = files;
    }
}

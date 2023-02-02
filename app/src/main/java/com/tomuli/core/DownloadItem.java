/*
package com.tomuli.core;

import android.text.TextUtils;

import com.tomuli.models.LettersBean;
import com.tomuli.utils.Common;

import java.io.Serializable;
import java.util.UUID;

public class DownloadItem implements Serializable {

    private String name;
    private String url;
    private String showUrl;
    private String uuid;
    private final LettersBean letter;
    private int index;
    private boolean autoSave = true;
    private int state = DownloadState.INIT;
    private boolean paused = false;
    private int nonius = 0;

    public DownloadItem(LettersBean lettersBean, int index) {
        this.letter = lettersBean;
        this.uuid = UUID.randomUUID().toString();
        if (this.letter.isGif()) {
            this.name = new FileName().zipName(lettersBean);
        } else {
            this.name = FileCreator.customFileName(lettersBean, index);
        }
        this.index = index;
        Common.showLog("随机生成一个UUID");
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public String getShowUrl() {
        return showUrl;
    }

    public void setShowUrl(String showUrl) {
        this.showUrl = showUrl;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public LettersBean getletter() {
        return letter;
    }

    public void setUrl(String url) {
        Common.showLog("DownloadItem 准备下载：" + url);
        this.url = url;
    }

    public boolean isAutoSave() {
        return autoSave;
    }

    public void setAutoSave(boolean autoSave) {
        this.autoSave = autoSave;
    }

    public boolean isSame(DownloadItem next) {
        return next != null &&
                TextUtils.equals(name, next.name) &&
                TextUtils.equals(url, next.url);
    }

    public int getState() {
        if(this.paused){
            return DownloadState.PAUSED;
        }
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public boolean isPaused(){
        return this.paused;
    }

    public int getNonius() {
        return nonius;
    }

    public void setNonius(int nonius) {
        this.nonius = nonius;
    }

    public boolean shouldStartNewDownload() {
        return this.state == DownloadState.INIT || this.state == DownloadState.FAILED;
    }

    public static class DownloadState {
        public static final int INIT = 0;
        public static final int DOWNLOADING = 1;
        public static final int SUCCESS = 2;
        public static final int FAILED = 3;
        public static final int PAUSED = 4;
    }
}
*/

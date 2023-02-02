package com.tomuli.core;

import android.content.Context;

import com.tomuli.activities.Shaft;
import com.tomuli.interfaces.Callback;
import com.tomuli.utils.Common;

import java.util.HashMap;
import java.util.Map;

import io.reactivex.disposables.Disposable;
import rxhttp.wrapper.entity.Progress;

public class Manager {

    private final Context mContext = Shaft.getContext();
    private Disposable handle = null;
    private boolean isRunning = false;

    public static Manager get() {
        return SingletonHolder.INSTANCE;
    }

    private static class SingletonHolder {
        private static final Manager INSTANCE = new Manager();
    }

    public void stopAll() {
        isRunning = false;
        if (handle != null) {
            handle.dispose();
        }
        Common.showLog("已经停止");
    }

    private int currentIllustID;

    public int getCurrentIllustID() {
        return currentIllustID;
    }

    private final Map<String, Callback<Progress>> mCallback = new HashMap<>();

    public void setCallback(Callback<Progress> callback) {
        mCallback.put("", callback);
    }

    public void setCallback(String uuid, Callback<Progress> callback) {
        mCallback.put(uuid, callback);
    }

    public Callback<Progress> getCallback(String uuid) {
        return mCallback.getOrDefault(uuid, null);
    }
}

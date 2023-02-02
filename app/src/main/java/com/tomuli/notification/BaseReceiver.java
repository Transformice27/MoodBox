package com.tomuli.notification;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.tomuli.adapters.BaseAdapter;
import com.tomuli.models.Starable;

public abstract class BaseReceiver<Item extends Starable> extends BroadcastReceiver {

    protected BaseAdapter<Item, ?> mAdapter;

    public BaseReceiver(BaseAdapter<Item, ?> adapter) {
        mAdapter = adapter;
    }

    public interface CallBack{
        void onReceive(Context context, Intent intent);
    }
}

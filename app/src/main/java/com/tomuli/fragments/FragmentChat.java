package com.tomuli.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.netease.yunxin.kit.conversationkit.ui.page.ConversationFragment;
import com.tomuli.activities.Shaft;
import com.tomuli.database.AppDatabase;
import com.tomuli.database.IMessageEntity;
import com.tomuli.utils.Common;

import java.util.List;

public class FragmentChat extends ConversationFragment {
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Common.showLog("调用此方法");
        return super.onCreateView(inflater, container, savedInstanceState);
    }

    public List<IMessageEntity> getIMessageEntities(int userID) {
        return AppDatabase.getAppDatabase(Shaft.getContext()).iMessageDao().getAllIMessagesByUserId(userID);
    }
}

/*public class FragmentChat extends BaseFragment<FragmentChatBinding> {

    @Override
    public void initLayout() {
        mLayoutID = R.layout.fragment_chat;
    }

    @Override
    public void initView() {
        if (Shaft.sUserModel.getUser() != null ) {
            NIMClient.getService(MsgService.class).queryRecentContacts()
                    .setCallback(new RequestCallbackWrapper<List<RecentContact>>() {
                        @Override
                        public void onResult(int code, List<RecentContact> recents, Throwable e) {
                            // recents参数即为最近联系人列表（最近会话列表）

                        }
                    });
        }
    }

    public List<IMessageEntity> getIMessageEntities(int userID) {
        return AppDatabase.getAppDatabase(Shaft.getContext()).iMessageDao().getAllIMessagesByUserId(userID);
    }
}*/

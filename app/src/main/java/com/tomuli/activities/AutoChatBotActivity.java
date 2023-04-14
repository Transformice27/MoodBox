package com.tomuli.activities;


import android.os.Bundle;

import androidx.fragment.app.FragmentManager;

import com.netease.yunxin.kit.chatkit.ui.ChatUIConfig;
import com.netease.yunxin.kit.chatkit.ui.builder.P2PChatFragmentBuilder;
import com.netease.yunxin.kit.chatkit.ui.page.fragment.ChatP2PFragment;
import com.netease.yunxin.kit.corekit.im.model.UserInfo;
import com.netease.yunxin.kit.corekit.im.utils.RouterConstant;

import com.tomuli.databinding.ActivityAutoChatbotBinding;
import com.tomuli.R;

public class AutoChatBotActivity extends BaseActivity<ActivityAutoChatbotBinding> {

    @Override
    protected int initLayout() {
        return R.layout.activity_auto_chatbot;
    }

    @Override
    protected void initView() {
        UserInfo userInfo = (UserInfo) getIntent().getSerializableExtra(RouterConstant.CHAT_KRY);
        if (userInfo == null) {
            finish();
        }
        FragmentManager fragmentManager = getSupportFragmentManager();
        //创建ChatP2PFragment
        P2PChatFragmentBuilder fragmentBuilder = new P2PChatFragmentBuilder();
        ChatP2PFragment chatFragment = fragmentBuilder.build();
        Bundle bundle = new Bundle();
        bundle.putSerializable(RouterConstant.CHAT_KRY, userInfo);
        chatFragment.setArguments(bundle);
        ChatUIConfig chatUIConfig = new ChatUIConfig();
        //将ChatP2PFragment加载到Activity中
        fragmentManager
                .beginTransaction()
                .add(R.id.chat_container, chatFragment)
                .commitAllowingStateLoss();

    }

    @Override
    protected void initData() {

    }
}

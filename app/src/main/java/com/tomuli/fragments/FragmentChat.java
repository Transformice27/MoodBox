package com.tomuli.fragments;

import com.tomuli.R;
import com.tomuli.databinding.FragmentChatBinding;

import cn.jiguang.imui.chatinput.ChatInputView;

public class FragmentChat extends BaseFragment<FragmentChatBinding> {

    private MsgListAdapter<JMUIMessage> mAdapter;
    private List<JMUIMessage> mData = new ArrayList<>();
    private List<Message> mMsgList = new ArrayList<>();

    @Override
    protected void initLayout() {
        mLayoutID = R.layout.fragment_chat;
    }

    @Override
    public void initView() {
        baseBind.toolbarTitle.setText(R.string.string_207);
        ChatInputView chatInputView = baseBind.chatInput;
        chatInputView.setMenuContainerHeight(softInputHeight);
    }
}

package com.tomuli.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.jaredrummler.android.colorpicker.ColorPickerDialogListener;

import com.tomuli.R;
import com.tomuli.databinding.ActivityFragmentBinding;
import com.tomuli.fragments.FragmentComment;
import com.tomuli.fragments.FragmentDaily;
import com.tomuli.fragments.FragmentFollowUser;
import com.tomuli.fragments.FragmentLogin;
import com.tomuli.fragments.FragmentPublish;
import com.tomuli.fragments.FragmentRecmdLetter;
import com.tomuli.fragments.FragmentRight;
import com.tomuli.helper.BackHandlerHelper;
import com.tomuli.utils.Params;

public class TemplateActivity extends BaseActivity<ActivityFragmentBinding> implements ColorPickerDialogListener {

    public static final String EXTRA_FRAGMENT = "dataType";
    public static final String EXTRA_KEYWORD = "keyword";
    protected Fragment childFragment;
    private String dataType;

    @Override
    protected void initBundle(Bundle bundle) {
        dataType = bundle.getString(EXTRA_FRAGMENT);
    }

    protected Fragment createNewFragment() {
        Intent intent = getIntent();
        if (!TextUtils.isEmpty(dataType)) {
            switch (dataType) {
                case "登录注册":
                    return new FragmentLogin();
                case "推荐信封":
                    return FragmentRecmdLetter.newInstance("信封");
                case "发布":
                    return new FragmentPublish();
                case "日历":
                    return new FragmentDaily();
                case "正在关注":
                    return FragmentFollowUser.newInstance(
                            getIntent().getIntExtra(Params.USER_ID, 0),
                            Params.TYPE_PUBLIC, true);
                case "动态":
                    return new FragmentRight();
                case "相关评论": {
                    String title = intent.getStringExtra(Params.LETTER_TITLE);
                    int workId = intent.getIntExtra(Params.LETTER_ID, 0);
                    return FragmentComment.newIllustInstance(workId, title);
                }
                default:
                    return new Fragment();
            }
        }
        return null;
    }

    @Override
    protected int initLayout() {
        return R.layout.activity_fragment;
    }

    @Override
    protected void initView() {

    }

    @Override
    protected void initData() {
        FragmentManager fragmentManager = getSupportFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.fragment_container);

        if (fragment == null) {
            fragment = createNewFragment();
            if (fragment != null) {
                fragmentManager.beginTransaction()
                        .add(R.id.fragment_container, fragment)
                        .commit();
                childFragment = fragment;
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (childFragment != null) {
            childFragment.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    public void onColorSelected(int dialogId, int color) {

    }

    @Override
    public void onDialogDismissed(int dialogId) {

    }

    @Override
    public void onBackPressed() {
        if (!BackHandlerHelper.handleBackPress(this)) {
            super.onBackPressed();
        }
    }
}

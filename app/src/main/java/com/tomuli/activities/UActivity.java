package com.tomuli.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;

import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.github.ybq.android.spinkit.style.Wave;
import com.google.android.material.appbar.AppBarLayout;
import com.netease.nimlib.sdk.StatusCode;
import com.netease.yunxin.kit.corekit.im.IMKitClient;
import com.netease.yunxin.kit.corekit.im.model.UserInfo;
import com.netease.yunxin.kit.corekit.im.utils.RouterConstant;
import com.netease.yunxin.kit.corekit.route.XKitRouter;
import com.tomuli.R;
import com.tomuli.databinding.ActivityNewUserBinding;
import com.tomuli.fragments.FragmentHolder;
import com.tomuli.http.NullCtrl;
import com.tomuli.http.Retro;
import com.tomuli.interfaces.Display;
import com.tomuli.models.UserDetailResponse;
import com.tomuli.models.UserFollowDetail;
import com.tomuli.utils.Common;
import com.tomuli.utils.GlideUtil;
import com.tomuli.utils.MoodBoxOperate;
import com.tomuli.utils.Params;
import com.tomuli.viewmodel.AppLevelViewModel;
import com.tomuli.viewmodel.UserViewModel;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class UActivity extends BaseActivity<ActivityNewUserBinding> implements Display<UserDetailResponse> {

    private int userID;
    private UserViewModel mUserViewModel;

    @Override
    protected int initLayout() {
        return R.layout.activity_new_user;
    }

    @Override
    protected void initView() {
        Wave wave = new Wave();
        baseBind.progress.setIndeterminateDrawable(wave);
        baseBind.toolbar.setPadding(0, Shaft.statusHeight, 0, 0);
        baseBind.toolbar.setNavigationOnClickListener(v -> finish());
        baseBind.toolbarLayout.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                final int offset = baseBind.toolbarLayout.getHeight() - Shaft.statusHeight - Shaft.toolbarHeight;
                baseBind.appBar.addOnOffsetChangedListener(new AppBarLayout.OnOffsetChangedListener() {
                    @Override
                    public void onOffsetChanged(AppBarLayout appBarLayout, int verticalOffset) {
                        if (Math.abs(verticalOffset) < 15) {
                            baseBind.centerHeader.setAlpha(1.0f);
                            baseBind.toolbarTitle.setAlpha(0.0f);
                        } else if ((offset - Math.abs(verticalOffset)) < 15) {
                            baseBind.centerHeader.setAlpha(0.0f);
                            baseBind.toolbarTitle.setAlpha(1.0f);
                        } else {
                            baseBind.centerHeader.setAlpha(1 + (float) verticalOffset / offset);
                            baseBind.toolbarTitle.setAlpha(-(float) verticalOffset / offset);
                        }
                        Common.showLog(className + verticalOffset);
                    }
                });
                baseBind.toolbarLayout.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
    }

    @Override
    protected void initBundle(Bundle bundle) {
        userID = bundle.getInt(Params.USER_ID);
    }

    @Override
    public void initModel() {
        mUserViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        mUserViewModel.getUser().observe(this, new Observer<UserDetailResponse>() {
            @Override
            public void onChanged(UserDetailResponse userDetailResponse) {
                invoke(userDetailResponse);
            }
        });
        Shaft.appViewModel.getFollowUserLiveData(userID).observe(this, new Observer<Integer>() {
            @Override
            public void onChanged(Integer integer) {
                updateFollowUserUI(integer);
            }
        });
    }

    @Override
    protected void initData() {
        baseBind.progress.setVisibility(View.VISIBLE);
        Retro.getAppApi().getUserDetail(Shaft.sUserModel.getAccess_token(), userID)
                .subscribeOn(Schedulers.newThread())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new NullCtrl<UserDetailResponse>() {
                    @Override
                    public void success(UserDetailResponse user) {
                        mUserViewModel.getUser().setValue(user);
                        Shaft.appViewModel.updateFollowUserStatus(userID, user.getUser().isIs_followed() ? AppLevelViewModel.FollowUserStatus.FOLLOWED : AppLevelViewModel.FollowUserStatus.NOT_FOLLOW);

                    }

                    @Override
                    public void must() {
                        baseBind.progress.setVisibility(View.INVISIBLE);
                    }
                });
        Retro.getAppApi().getFollowDetail(Shaft.sUserModel.getAccess_token(), userID)
                .subscribeOn(Schedulers.newThread())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new NullCtrl<UserFollowDetail>() {
                    @Override
                    public void success(UserFollowDetail userFollowDetail) {
                        //mUserViewModel.getUserFollowDetail().setValue(userFollowDetail);
                        int followStatus = AppLevelViewModel.FollowUserStatus.NOT_FOLLOW;
/*                        if (userFollowDetail.isPublicFollow()) {
                            followStatus = AppLevelViewModel.FollowUserStatus.FOLLOWED_PUBLIC;
                        } else if (userFollowDetail.isPrivateFollow()) {
                            followStatus = AppLevelViewModel.FollowUserStatus.FOLLOWED_PRIVATE;
                        } else*/
                        if (userFollowDetail.isFollow()) {
                            followStatus = AppLevelViewModel.FollowUserStatus.FOLLOWED;
                        }
                        Shaft.appViewModel.updateFollowUserStatus(userID, followStatus);
                    }
                });
    }

    @Override
    public boolean hideStatusBar() {
        return true;
    }

    @Override
    public void invoke(UserDetailResponse data) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, FragmentHolder.newInstance())
                .commitNowAllowingStateLoss();

        if (userID == Shaft.sUserModel.getUserId()) {
            baseBind.starUser.setVisibility(View.INVISIBLE);
        } else {
            baseBind.starUser.setVisibility(View.VISIBLE);
            baseBind.chatMessage.setVisibility(View.VISIBLE);

            baseBind.starUser.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Integer integerValue = Shaft.appViewModel.getFollowUserLiveData(userID).getValue();
                    if (AppLevelViewModel.FollowUserStatus.isFollowed(integerValue)) {
                        MoodBoxOperate.postUnFollowUser(data.getUser().getId());
                        data.getUser().setIs_followed(false);
                    } else {
                        MoodBoxOperate.postFollowUser(data.getUser().getId());
                        data.getUser().setIs_followed(true);
                    }
                }
            });

            baseBind.chatMessage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    //跳转到单聊界面
                    UserInfo userInfo = new UserInfo(String.valueOf(userID), data.getUser().getName(), data.getUser().getProfile_image_urls().getPx_16x16());
                    XKitRouter.withKey(RouterConstant.PATH_CHAT_P2P_PAGE).withParam(RouterConstant.CHAT_KRY, userInfo).withContext(mContext).navigate();
                }
            });
/*            baseBind.starUser.setOnLongClickListener(v1 -> {
                Integer integerValue = Shaft.appViewModel.getFollowUserLiveData(userID).getValue();
                if (!AppLevelViewModel.FollowUserStatus.isFollowed(integerValue)) {
                    data.getUser().setIs_followed(true);
                }
                MoodBoxOperate.postFollowUser(data.getUser().getId());
                return true;
            });*/
        }

        baseBind.centerHeader.setVisibility(View.VISIBLE);
        Animation animation = new AlphaAnimation(0.0f, 1.0f);
        animation.setDuration(800L);
        baseBind.centerHeader.startAnimation(animation);
        baseBind.vipImage.setVisibility(View.VISIBLE);
/*        if (data.getUser().isIs_premium()) {
            baseBind.vipImage.setVisibility(View.VISIBLE);
        } else {
            baseBind.vipImage.setVisibility(View.GONE);
        }*/
        Glide.with(mContext).load(GlideUtil.getHead(data.getUser())).into(baseBind.userHead);
        baseBind.userName.setText(data.getUser().getName());
        baseBind.userName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Common.copy(mContext, String.valueOf(data.getUser().getId()));
            }
        });
        baseBind.userName.setOnLongClickListener(new View.OnLongClickListener(){
            @Override
            public boolean onLongClick(View v) {
                Common.copy(mContext, data.getUser().getName());
                return true;
            }
        });

        baseBind.follow.setText(String.valueOf(data.getProfile().getTotal_follow_users()));
        baseBind.pFriend.setText(String.valueOf(data.getProfile().getTotal_mypixiv_users()));

        View.OnClickListener pFriend = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(mContext, TemplateActivity.class);
                intent.putExtra(Params.USER_ID, data.getUser().getId());
                intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "好友");
                startActivity(intent);
            }
        };
        baseBind.pFriend.setOnClickListener(pFriend);
        baseBind.pFriendS.setOnClickListener(pFriend);

        View.OnClickListener follow = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(mContext, TemplateActivity.class);
                intent.putExtra(Params.USER_ID, data.getUser().getId());
                intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "正在关注");
                startActivity(intent);
            }
        };
        baseBind.follow.setOnClickListener(follow);
        baseBind.followS.setOnClickListener(follow);
    }

    private void updateFollowUserUI(int status){
        if(AppLevelViewModel.FollowUserStatus.isFollowed(status)){
            baseBind.starUser.setText(R.string.string_177);
//            if(AppLevelViewModel.FollowUserStatus.isPrivateFollowed(status)){
//                baseBind.starUser.setBackgroundResource(R.drawable.follow_button_stroke_new_dotted);
//            }else{
                baseBind.starUser.setBackgroundResource(R.drawable.follow_button_stroke_new);
//            }
        }else{
            baseBind.starUser.setText(R.string.string_178);
            baseBind.starUser.setBackgroundResource(R.drawable.follow_button_stroke_new);
        }
    }
}

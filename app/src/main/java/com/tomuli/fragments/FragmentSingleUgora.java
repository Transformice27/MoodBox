package com.tomuli.fragments;

import static com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions.withCrossFade;
import static com.bumptech.glide.request.RequestOptions.bitmapTransform;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.Observer;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.qmuiteam.qmui.skin.QMUISkinManager;
import com.qmuiteam.qmui.widget.dialog.QMUIDialog;
import com.qmuiteam.qmui.widget.dialog.QMUIDialogAction;

import com.scwang.smart.refresh.header.FalsifyFooter;
import com.scwang.smart.refresh.header.FalsifyHeader;
import com.tomuli.R;
import com.tomuli.activities.Shaft;
import com.tomuli.activities.TemplateActivity;
import com.tomuli.core.Manager;
import com.tomuli.database.SearchEntity;
import com.tomuli.databinding.FragmentUgoraBinding;
import com.tomuli.dialogs.MuteDialog;
import com.tomuli.interfaces.Back;
import com.tomuli.interfaces.Callback;
import com.tomuli.models.LettersBean;
import com.tomuli.models.TagsBean;
import com.tomuli.notification.BaseReceiver;
import com.tomuli.notification.CallBackReceiver;
import com.tomuli.utils.Common;
import com.tomuli.utils.GlideUtil;
import com.tomuli.utils.MoodBoxOperate;
import com.tomuli.utils.Params;
import com.tomuli.viewmodel.AppLevelViewModel;
import com.zhy.view.flowlayout.FlowLayout;
import com.zhy.view.flowlayout.TagAdapter;
import com.zhy.view.flowlayout.TagFlowLayout;

import java.io.File;

import jp.wasabeef.glide.transformations.BlurTransformation;
import rxhttp.wrapper.entity.Progress;

/**
 * 插画详情
 */
public class FragmentSingleUgora extends BaseFragment<FragmentUgoraBinding> {

    private LettersBean letter;
    private CallBackReceiver mReceiver, mPlayReceiver;

    public static FragmentSingleUgora newInstance(LettersBean letter) {
        Bundle args = new Bundle();
        args.putSerializable(Params.CONTENT, letter);
        FragmentSingleUgora fragment = new FragmentSingleUgora();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void initBundle(Bundle bundle) {
        letter = (LettersBean) bundle.getSerializable(Params.CONTENT);
    }

    @Override
    public void initLayout() {
        mLayoutID = R.layout.fragment_ugora;
    }

    private void loadImage() {
        int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        switch (currentNightMode) {
            case Configuration.UI_MODE_NIGHT_NO:
            case Configuration.UI_MODE_NIGHT_UNDEFINED:
                Glide.with(mContext)
                        .load(GlideUtil.getSquare(letter))
                        .apply(bitmapTransform(new BlurTransformation(25, 3)))
                        .transition(withCrossFade())
                        .into(baseBind.bgImage);
                break;
            case Configuration.UI_MODE_NIGHT_YES:
                baseBind.bgImage.setImageResource(R.color.black);
                break;
        }

        int imageSize = (mContext.getResources().getDisplayMetrics().widthPixels -
                2 * mContext.getResources().getDimensionPixelSize(R.dimen.twelve_dp));
        ViewGroup.LayoutParams params = baseBind.letterImage.getLayoutParams();
        params.height = imageSize * letter.getHeight() / letter.getWidth();
        params.width = imageSize;
        baseBind.letterImage.setLayoutParams(params);

        Glide.with(mContext)
                .asDrawable()
                .load(GlideUtil.getLargeImage(letter))
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(new SimpleTarget<Drawable>() {
                    @Override
                    public void onResourceReady(@NonNull Drawable resource, @Nullable Transition<? super Drawable> transition) {
                        baseBind.letterImage.setImageDrawable(resource);
                    }
                });
    }

    @Override
    protected void initData() {
        if (letter != null) {
            loadImage();
        }

        {
            IntentFilter intentFilter = new IntentFilter();
            mReceiver = new CallBackReceiver(new BaseReceiver.CallBack() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    Bundle bundle = intent.getExtras();
                    if (bundle != null) {
                        int id = bundle.getInt(Params.ID);
                        if (letter.getId() == id) {
                            boolean isLiked = bundle.getBoolean(Params.IS_LIKED);
                            if (isLiked) {
                                letter.setIs_liked(true);
                                baseBind.postLike.setImageResource(R.drawable.ic_favorite_red_24dp);
                            } else {
                                letter.setIs_liked(false);
                                baseBind.postLike.setImageResource(R.drawable.ic_favorite_black_24dp);
                            }
                        }
                    }
                }
            });
            intentFilter.addAction(Params.LIKED_LETTER);
            LocalBroadcastManager.getInstance(mContext).registerReceiver(mReceiver, intentFilter);
        }

        {
            IntentFilter intentFilter = new IntentFilter();
            mPlayReceiver = new CallBackReceiver(new BaseReceiver.CallBack() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    baseBind.progressLayout.donutProgress.setVisibility(View.GONE);
                    Bundle bundle = intent.getExtras();
                    if (bundle != null) {
                        int id = bundle.getInt(Params.ID);
                        if (letter.getId() == id) {
//                            nowPlayGif();
                            Common.showToast(R.string.string_close_1);
                        }
                    }
                }
            });
            intentFilter.addAction(Params.PLAY_GIF);
            LocalBroadcastManager.getInstance(mContext).registerReceiver(mPlayReceiver, intentFilter);
        }

        MoodBoxOperate.setBack(letter.getId(), new Back() {
            @Override
            public void invoke(float progress) {
                baseBind.progressLayout.donutProgress.setProgress((float) (Math.round(progress * 100)));
            }
        });

//        File gifFile = new LegacyFile().gifResultFile(mContext, letter);
//        if (gifFile.exists() && gifFile.length() > 1024) {
//            Common.showLog(letter.getTitle() + " GIF文件已存在，直接播放");
//            baseBind.playGif.setVisibility(View.INVISIBLE);
//            baseBind.progressLayout.donutProgress.setVisibility(View.INVISIBLE);
//            Glide.with(mContext)
//                    .load(gifFile)
//                    .into(baseBind.letterImage);
//        }
    }

    @Override
    public void onDestroy() {
        try {
            LocalBroadcastManager.getInstance(mContext).unregisterReceiver(mReceiver);
            LocalBroadcastManager.getInstance(mContext).unregisterReceiver(mPlayReceiver);
        } catch (Exception e) {
            e.printStackTrace();
        }
        super.onDestroy();
    }

    /*public void nowPlayGif() {
        File gifFile = LegacyFile.gifResultFile(mContext, letter);
        MoodBoxOperate.setBack(letter.getId(), new Back() {
            @Override
            public void invoke(float progress) {
                baseBind.progressLayout.donutProgress.setProgress((float) (Math.round(progress * 100)));
            }
        });
        Common.showLog("nowPlayGif " + gifFile.getPath());
        if (gifFile.exists() && gifFile.length() > 1024) {
            Common.showLog("GIF文件已存在，直接播放");
            baseBind.playGif.setVisibility(View.INVISIBLE);
            baseBind.progressLayout.donutProgress.setVisibility(View.INVISIBLE);
            Glide.with(mContext)
                    .asGif()
                    .load(gifFile)
                    .placeholder(baseBind.letterImage.getDrawable())
                    .into(baseBind.letterImage);
        } else {
            boolean hasDownload = Shaft.getMMKV().decodeBool(Params.ILLUST_ID + "_" + letter.getId());
            File zipFile = LegacyFile.gifZipFile(mContext, letter);
            if (hasDownload && zipFile.exists() && zipFile.length() > 1024) {
                baseBind.playGif.setVisibility(View.INVISIBLE);
                baseBind.progressLayout.donutProgress.setVisibility(View.VISIBLE);
                MoodBoxOperate.unzipAndPlay(mContext, letter);
            } else {
                Common.showToast("获取GIF信息");
                baseBind.progress.setVisibility(View.VISIBLE);
                MoodBoxOperate.getGifInfo(letter, new ErrorCtrl<GifResponse>() {
                    @Override
                    public void next(GifResponse gifResponse) {
                        baseBind.progress.setVisibility(View.INVISIBLE);
                        Cache.get().saveModel(Params.ILLUST_ID + "_" + letter.getId(), gifResponse);
                        Common.showToast("下载GIF文件");
                        DownloadItem downloadItem = IllustDownload.downloadGif(gifResponse, letter);
                        Manager.get().setCallback(downloadItem.getUuid(), new Callback<Progress>() {
                            @Override
                            public void doSomething(Progress t) {
                                try {
                                    if (letter.getId() == Manager.get().getCurrentIllustID()) {
                                        baseBind.playGif.setVisibility(View.INVISIBLE);
                                        baseBind.progressLayout.donutProgress.setVisibility(View.VISIBLE);
                                        baseBind.progressLayout.donutProgress.setProgress(t.getProgress());
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                    }
                });
            }
        }
    }*/

    @Override
    public void initView() {
        if (letter == null) {
            return;
        }

        baseBind.toolbar.setNavigationOnClickListener(v -> mActivity.finish());

        if (letter.getId() == 0) {
            baseBind.toolbar.setTitle(R.string.string_206);
            baseBind.refreshLayout.setVisibility(View.INVISIBLE);
            return;
        }

        if (letter.getId() == Manager.get().getCurrentIllustID()) {
            Manager.get().setCallback(new Callback<Progress>() {
                @Override
                public void doSomething(Progress t) {
                    try {
                        if (letter.getId() == Manager.get().getCurrentIllustID()) {
                            baseBind.playGif.setVisibility(View.INVISIBLE);
                            baseBind.progressLayout.donutProgress.setVisibility(View.VISIBLE);
                            baseBind.progressLayout.donutProgress.setProgress(t.getProgress());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }


        baseBind.playGif.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                nowPlayGif();
                Common.showToast(R.string.string_close_1);
            }
        });

        baseBind.refreshLayout.setVisibility(View.VISIBLE);
        baseBind.refreshLayout.setEnableLoadMore(true);
        baseBind.refreshLayout.setRefreshHeader(new FalsifyHeader(mContext));
        baseBind.refreshLayout.setRefreshFooter(new FalsifyFooter(mContext));
        // baseBind.toolbar.setTitle(letter.getTitle());
        baseBind.title.setText(letter.getTitle());
        baseBind.title.setOnLongClickListener(v -> {
            Common.copy(mContext, letter.getTitle());
            return true;
        });

        baseBind.toolbar.inflateMenu(R.menu.share);
        baseBind.toolbar.getMenu().findItem(R.id.action_show_original).setVisible(false);
        baseBind.toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem menuItem) {
                if (menuItem.getItemId() == R.id.action_share) {
                    /*new ShareIllust(mContext, letter) {
                        @Override
                        public void onPrepare() {

                        }
                    }.execute();*/
                    Common.showToast(R.string.string_close_1);
                    return true;
                } else if (menuItem.getItemId() == R.id.action_dislike) {
                    MuteDialog muteDialog = MuteDialog.newInstance(letter);
                    muteDialog.show(getChildFragmentManager(), "MuteDialog");
                    return true;
                } else if (menuItem.getItemId() == R.id.action_show_original) {
//                    baseBind.recyclerView.setAdapter(new IllustAdapter(mContext, letter,
//                            recyHeight, true));
                    Common.showToast(R.string.string_close_1);
                    return true;
                } else if (menuItem.getItemId() == R.id.action_mute_letter) {
                    MoodBoxOperate.muteLetter(letter);
                    return true;
                }
                return false;
            }
        });

        baseBind.download.setOnClickListener(v -> {
            /*File gifFile = LegacyFile.gifResultFile(mContext, letter);
            if (gifFile.exists() && gifFile.length() > 1024) {
                OutPut.outPutGif(mContext, gifFile, letter);
                if(Shaft.sSettings.isAutoPostLikeWhenDownload() && !letter.isIs_bookmarked()){
                    MoodBoxOperate.postLikeDefaultStarType(letter);
                }
            } else {
                IllustDownload.downloadGif(letter);
                Common.showToast("已经加入下载队列");
            }*/
            Common.showToast(R.string.string_close_1);
        });
        baseBind.userName.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                Common.copy(mContext, String.valueOf(letter.getUser().getName()));
                return true;
            }
        });
        baseBind.related.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(mContext, TemplateActivity.class);
                intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "相关作品");
                intent.putExtra(Params.ILLUST_ID, letter.getId());
                intent.putExtra(Params.ILLUST_TITLE, letter.getTitle());
                startActivity(intent);
            }
        });
        baseBind.comment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(mContext, TemplateActivity.class);
                intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "相关评论");
                intent.putExtra(Params.ILLUST_ID, letter.getId());
                intent.putExtra(Params.ILLUST_TITLE, letter.getTitle());
                startActivity(intent);
            }
        });
        baseBind.letterLike.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(mContext, TemplateActivity.class);
                intent.putExtra(Params.CONTENT, letter);
                intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "喜欢这个作品的用户");
                startActivity(intent);
            }
        });
        if (letter.isIs_liked()) {
            baseBind.postLike.setImageResource(R.drawable.ic_favorite_red_24dp);
        } else {
            baseBind.postLike.setImageResource(R.drawable.ic_favorite_black_24dp);
        }
        baseBind.postLike.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (letter.isIs_liked()) {
                    baseBind.postLike.setImageResource(R.drawable.ic_favorite_black_24dp);
                } else {
                    baseBind.postLike.setImageResource(R.drawable.ic_favorite_red_24dp);
                }
                MoodBoxOperate.postLikeDefaultStarType(letter);
            }
        });
        baseBind.postLike.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                Intent intent = new Intent(mContext, TemplateActivity.class);
                intent.putExtra(Params.ILLUST_ID, letter.getId());
                intent.putExtra(Params.DATA_TYPE, Params.TYPE_LETTER);
                intent.putExtra(Params.TAG_NAMES, letter.getTagNames());
                intent.putExtra(Params.LAST_CLASS, getClass().getSimpleName());
                intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "按标签收藏");
                startActivity(intent);
                return true;
            }
        });
        baseBind.userHead.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /*Intent intent = new Intent(mContext, UserActivity.class);
                intent.putExtra(Params.USER_ID, letter.getUser().getId());
                startActivity(intent);*/
                Common.showToast(R.string.string_close_1);
            }
        });
        baseBind.userName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /*Intent intent = new Intent(mContext, UserActivity.class);
                intent.putExtra(Params.USER_ID, letter.getUser().getId());
                startActivity(intent);*/
                Common.showToast(R.string.string_close_1);
            }
        });

        baseBind.follow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Integer integerValue = Shaft.appViewModel.getFollowUserLiveData(letter.getUser().getId()).getValue();
                if (AppLevelViewModel.FollowUserStatus.isFollowed(integerValue)) {
                    MoodBoxOperate.postUnFollowUser(letter.getUser().getId());
                    letter.getUser().setIs_followed(false);
                } else {
                    MoodBoxOperate.postFollowUser(letter.getUser().getId(), Params.TYPE_PUBLIC);
                    letter.getUser().setIs_followed(true);
                }
            }
        });

        baseBind.follow.setOnLongClickListener(v1 -> {
            Integer integerValue = Shaft.appViewModel.getFollowUserLiveData(letter.getUser().getId()).getValue();
            if (!AppLevelViewModel.FollowUserStatus.isFollowed(integerValue)) {
                letter.getUser().setIs_followed(true);
            }
            MoodBoxOperate.postFollowUser(letter.getUser().getId(), Params.TYPE_PRIVATE);
            return true;
        });

        Glide.with(mContext)
                .load(GlideUtil.getUrl(letter.getUser().getProfile_image_urls().getMedium()))
                .into(baseBind.userHead);

        baseBind.userName.setText(letter.getUser().getName());

        SpannableString sizeString = new SpannableString(getString(R.string.string_193, letter.getWidth(), letter.getHeight()));
        int currentPrimaryColorId = Common.resolveThemeAttribute(mContext, androidx.appcompat.R.attr.colorPrimary);
        sizeString.setSpan(new ForegroundColorSpan(currentPrimaryColorId),
                sizeString.length()-letter.getSize().length(), sizeString.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        baseBind.letterPx.setText(sizeString);

        baseBind.letterTag.setAdapter(new TagAdapter<TagsBean>(letter.getTags()) {
            @Override
            public View getView(FlowLayout parent, int position, TagsBean s) {
                TextView tv = (TextView) LayoutInflater.from(mContext).inflate(R.layout.recy_single_line_text_new,
                        parent, false);
                String tag = s.getName();
/*                if (!TextUtils.isEmpty(s.getTranslated_name())) {
                    tag = tag + "/" + s.getTranslated_name();
                }*/
                tv.setText(tag);
                return tv;
            }
        });
        baseBind.letterTag.setOnTagClickListener(new TagFlowLayout.OnTagClickListener() {
            @Override
            public boolean onTagClick(View view, int position, FlowLayout parent) {
                /*Intent intent = new Intent(mContext, SearchActivity.class);
                intent.putExtra(Params.KEY_WORD, letter.getTags().get(position).getName());
                intent.putExtra(Params.INDEX, 0);
                startActivity(intent);*/
                Common.showToast(R.string.string_close_1);
                return true;
            }
        });
        baseBind.letterTag.setOnTagLongClickListener(new TagFlowLayout.OnTagLongClickListener() {
            @Override
            public boolean onTagLongClick(View view, int position, FlowLayout parent) {
                // 弹出菜单：固定+复制
                /*String tagName = letter.getTags().get(position).getName();
                SearchEntity searchEntity = MoodBoxOperate.getSearchHistory(tagName, SEARCH_TYPE_DB_KEYWORD);
                boolean isPinned = searchEntity != null && searchEntity.isPinned();
                new QMUIDialog.MessageDialogBuilder(mContext)
                        .setTitle(tagName)
                        .setSkinManager(QMUISkinManager.defaultInstance(mContext))
                        .addAction(isPinned ? getString(R.string.string_443) : getString(R.string.string_442), new QMUIDialogAction.ActionListener() {
                            @Override
                            public void onClick(QMUIDialog dialog, int index) {
                                MoodBoxOperate.insertPinnedSearchHistory(tagName, SEARCH_TYPE_DB_KEYWORD, !isPinned);
                                Common.showToast(R.string.operate_success);
                                dialog.dismiss();
                            }
                        })
                        .addAction(getString(R.string.string_120), new QMUIDialogAction.ActionListener() {
                            @Override
                            public void onClick(QMUIDialog dialog, int index) {
                                Common.copy(mContext, tagName);
                                dialog.dismiss();
                            }
                        })
                        .create()
                        .show();*/
                Common.showToast(R.string.string_close_1);
                return true;
            }
        });

        if (!TextUtils.isEmpty(letter.getCaption())) {
            baseBind.description.setVisibility(View.VISIBLE);
            baseBind.description.setHtml(letter.getCaption());
        } else {
            baseBind.description.setVisibility(View.GONE);
        }
        baseBind.letterDate.setText(Common.getLocalYYYYMMDDHHMMString(letter.getCreate_date()));
        baseBind.letterView.setText(String.valueOf(letter.getTotal_view()));
        baseBind.letterLike.setText(String.valueOf(letter.getTotal_like()));

        SpannableString userString = new SpannableString(getString(R.string.string_195, letter.getUser().getId()));
        userString.setSpan(new ForegroundColorSpan(currentPrimaryColorId),
                userString.length()-String.valueOf(letter.getUser().getId()).length(), userString.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        baseBind.userId.setText(userString);
        baseBind.userId.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Common.copy(mContext, String.valueOf(letter.getUser().getId()));
            }
        });
        SpannableString letterString = new SpannableString(getString(R.string.string_194, letter.getId()));
        letterString.setSpan(new ForegroundColorSpan(currentPrimaryColorId),
                letterString.length()-String.valueOf(letter.getId()).length(), letterString.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        baseBind.letterId.setText(letterString);
        baseBind.letterId.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Common.copy(mContext, String.valueOf(letter.getId()));
            }
        });

        Shaft.appViewModel.getFollowUserLiveData(letter.getUser().getId()).observe(this, new Observer<Integer>() {
            @Override
            public void onChanged(Integer integer) {
                updateFollowUserUI(integer);
            }
        });
    }

    @Override
    public void vertical() {
        //竖屏
        ViewGroup.LayoutParams headParams = baseBind.head.getLayoutParams();
        headParams.height = Shaft.statusHeight + Shaft.toolbarHeight;
        baseBind.head.setLayoutParams(headParams);
        baseBind.toolbar.setPadding(0, Shaft.statusHeight, 0, 0);
    }

    @Override
    public void horizon() {
        //横屏
        ViewGroup.LayoutParams headParams = baseBind.head.getLayoutParams();
        headParams.height = Shaft.statusHeight * 3 / 5 + Shaft.toolbarHeight;
        baseBind.head.setLayoutParams(headParams);
    }

    private void updateFollowUserUI(int status){
        if(AppLevelViewModel.FollowUserStatus.isFollowed(status)){
            baseBind.follow.setText(R.string.string_177);
        }else{
            baseBind.follow.setText(R.string.string_178);
        }
    }
}

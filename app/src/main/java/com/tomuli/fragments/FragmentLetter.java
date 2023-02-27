package com.tomuli.fragments;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.Observer;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.qmuiteam.qmui.skin.QMUISkinManager;
import com.qmuiteam.qmui.widget.dialog.QMUIDialog;
import com.qmuiteam.qmui.widget.dialog.QMUIDialogAction;
import com.scwang.smart.refresh.layout.SmartRefreshLayout;
import com.tomuli.R;
import com.tomuli.activities.BaseActivity;
import com.tomuli.activities.Shaft;
import com.tomuli.activities.TemplateActivity;
import com.tomuli.adapters.LetterAdapter;
import com.tomuli.dialogs.MuteDialog;
import com.tomuli.models.LettersBean;
import com.tomuli.models.TagsBean;
import com.tomuli.notification.BaseReceiver;
import com.tomuli.notification.CallBackReceiver;
import com.tomuli.utils.Common;
import com.tomuli.utils.DensityUtil;
import com.tomuli.utils.GlideUtil;
import com.tomuli.utils.MoodBoxOperate;
import com.tomuli.utils.Params;
import com.tomuli.viewmodel.AppLevelViewModel;
import com.zhy.view.flowlayout.FlowLayout;
import com.zhy.view.flowlayout.TagAdapter;
import com.zhy.view.flowlayout.TagFlowLayout;
import com.tomuli.databinding.FragmentLetterBinding;

public class FragmentLetter extends SwipeFragment<FragmentLetterBinding> {

    private LettersBean letter;

    public static FragmentLetter newInstance(LettersBean lettersBean) {
        Bundle args = new Bundle();
        args.putSerializable(Params.CONTENT, lettersBean);
        FragmentLetter fragment = new FragmentLetter();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void initBundle(Bundle bundle) {
        letter = (LettersBean) bundle.getSerializable(Params.CONTENT);
    }

    @Override
    public void initLayout() {
        mLayoutID = R.layout.fragment_letter;
    }

    @Override
    protected void initView() {
        if (letter.getId() == 0 || !letter.isVisible()) {
            Common.showToast(R.string.string_206);
            new Handler().postDelayed(this::finish, 1000);
            return;
        }

        /*if (letter.getSeries() != null && !TextUtils.isEmpty(letter.getSeries().getTitle())) {
            ClickableSpan clickableSpan = new ClickableSpan() {
                @Override
                public void onClick(View widget) {
                    Intent intent = new Intent(mContext, TemplateActivity.class);
                    intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "漫画系列详情");
                    intent.putExtra(Params.MANGA_SERIES_ID, letter.getSeries().getId());
                    startActivity(intent);
                }

                @Override
                public void updateDrawState(TextPaint ds) {
                    ds.setColor(Common.resolveThemeAttribute(mContext, androidx.appcompat.R.attr.colorPrimary));
                }
            };
            SpannableString spannableString;
            String seriesString = getString(R.string.string_229);
            spannableString = new SpannableString(String.format("@%s %s",
                    seriesString, letter.getTitle()));
            spannableString.setSpan(clickableSpan, 0, seriesString.length() + 1,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            baseBind.title.setMovementMethod(LinkMovementMethod.getInstance());
            baseBind.title.setText(spannableString);
        } else {
            baseBind.title.setText(letter.getTitle());
        }*/
        baseBind.title.setText(letter.getTitle());

        baseBind.title.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                Common.copy(mContext, letter.getTitle());
                return true;
            }
        });
        baseBind.toolbar.inflateMenu(R.menu.share);
        baseBind.toolbar.setNavigationOnClickListener(v -> mActivity.finish());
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
                } else if (menuItem.getItemId() == R.id.action_share_image) {
                    /*Glide.with(mContext)
                            .asBitmap()
                            .load(new GlideUrlChild(IllustDownload.getUrl(letter, 0, Params.IMAGE_RESOLUTION_LARGE)))
                            .listener(new RequestListener<Bitmap>() {
                                @Override
                                public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Bitmap> target, boolean isFirstResource) {
                                    return false;
                                }

                                @Override
                                public boolean onResourceReady(Bitmap resource, Object model, Target<Bitmap> target, DataSource dataSource, boolean isFirstResource) {
                                    Uri uri = Common.copyBitmapToImageCacheFolder(resource, letter.getId() + ".png");
                                    if(uri != null){
                                        Intent shareIntent = new Intent();
                                        shareIntent.setAction(Intent.ACTION_SEND);
                                        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                                        shareIntent.setDataAndType(uri, mContext.getContentResolver().getType(uri));
                                        shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
                                        startActivity(Intent.createChooser(shareIntent, getString(R.string.share)));
                                    }
                                    return true;
                                }
                            }).submit();*/
                    Common.showToast(R.string.string_close_1);

                } else if (menuItem.getItemId() == R.id.action_dislike) {
                    MuteDialog muteDialog = MuteDialog.newInstance(letter);
                    muteDialog.show(getChildFragmentManager(), "MuteDialog");
                    return true;
                } else if (menuItem.getItemId() == R.id.action_copy_link) {
                    /*String url = URL_Head + letter.getId();
                    Common.copy(mContext, url);*/
                    Common.showToast(R.string.string_close_1);
                    return true;
                } else if (menuItem.getItemId() == R.id.action_show_original) {
                    baseBind.recyclerView.setAdapter(new LetterAdapter(mActivity, FragmentLetter.this, letter,
                            recyHeight, true));
                    return true;
                } else if (menuItem.getItemId() == R.id.action_mute_letter) {
                    MoodBoxOperate.muteLetter(letter);
                    return true;
                }
                return false;
            }
        });
        if (letter.isIs_liked()) {
            baseBind.postLike.setImageResource(R.drawable.ic_favorite_red_24dp);
        } else {
            baseBind.postLike.setImageResource(R.drawable.ic_favorite_grey_24dp);
        }
        baseBind.postLike.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (letter.isIs_liked()) {
                    baseBind.postLike.setImageResource(R.drawable.ic_favorite_grey_24dp);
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
        baseBind.letterTag.setAdapter(new TagAdapter<TagsBean>(letter.getTags()) {
            @Override
            public View getView(FlowLayout parent, int position, TagsBean s) {
                TextView tv = (TextView) LayoutInflater.from(mContext).inflate(R.layout.recy_single_line_text_new,
                        parent, false);
                String tag = s.getName();
                /*if (!TextUtils.isEmpty(s.getTranslated_name())) {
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
        baseBind.letterTag.setOnTagLongClickListener(new TagFlowLayout.OnTagLongClickListener(){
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
//        baseBind.letterSize.setText(getString(R.string.string_193, letter.getWidth(), letter.getHeight()));
        baseBind.letterId.setText(getString(R.string.string_194, letter.getId()));
        baseBind.userId.setText(getString(R.string.string_195, letter.getUser().getId()));

        final BottomSheetBehavior<?> sheetBehavior = BottomSheetBehavior.from(baseBind.coreLinear);

        baseBind.coreLinear.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                final int realHeight = baseBind.bottomBar.getHeight() +
                        baseBind.viewDivider.getHeight() +
                        baseBind.secondLinear.getHeight();
                final int maxHeight = getResources().getDisplayMetrics().heightPixels * 3 / 4;
                ViewGroup.LayoutParams params = baseBind.coreLinear.getLayoutParams();
                int slideMaxHeight = Math.min(realHeight, maxHeight);
                params.height = slideMaxHeight;
                baseBind.coreLinear.setLayoutParams(params);

                final int bottomCardHeight = baseBind.bottomBar.getHeight();
                final int deltaY = slideMaxHeight - baseBind.bottomBar.getHeight();
                sheetBehavior.setPeekHeight(bottomCardHeight, true);

                //设置占位view大小
                ViewGroup.LayoutParams headParams = baseBind.helperView.getLayoutParams();
                headParams.height = bottomCardHeight - DensityUtil.dp2px(16.0f);
                baseBind.helperView.setLayoutParams(headParams);

                sheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
                    @Override
                    public void onStateChanged(@NonNull View bottomSheet, int newState) {

                    }

                    @Override
                    public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                        baseBind.refreshLayout.setTranslationY(-deltaY * slideOffset * 0.7f);
                    }
                });

                baseBind.recyclerView.setLayoutManager(new LinearLayoutManager(mContext));

                recyHeight = baseBind.recyclerView.getHeight();
                LetterAdapter adapter = new LetterAdapter(mActivity, FragmentLetter.this, letter, recyHeight, false);
                baseBind.recyclerView.setAdapter(adapter);
                baseBind.coreLinear.getViewTreeObserver().removeOnGlobalLayoutListener(this);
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
        if (!TextUtils.isEmpty(letter.getCaption())) {
            baseBind.description.setVisibility(View.VISIBLE);
            baseBind.description.setHtml(letter.getCaption());
        } else {
            baseBind.description.setVisibility(View.GONE);
        }
        View.OnClickListener toUserActivityListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /*Intent intent = new Intent(mContext, UserActivity.class);
                intent.putExtra(Params.USER_ID, letter.getUser().getId());
                startActivity(intent);*/
                Common.showToast(R.string.string_close_1);
            }
        };
        baseBind.relaLetterBrief.setOnClickListener(toUserActivityListener);
        baseBind.userName.setOnClickListener(toUserActivityListener);
        baseBind.userName.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                Common.copy(mContext, letter.getUser().getName());
                return true;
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

        baseBind.userName.setText(letter.getUser().getName());
        Common.showLog("date" + letter.getCreate_date());
        Common.showLog("formeddate" + Common.getLocalYYYYMMDDHHMMString(letter.getCreate_date()));
        baseBind.postTime.setText(String.format("%s投递", Common.getLocalYYYYMMDDHHMMString(letter.getCreate_date())));
        baseBind.totalView.setText(String.valueOf(letter.getTotal_view()));
        baseBind.totalLike.setText(String.valueOf(letter.getTotal_like()));
        baseBind.download.setChangeAlphaWhenPress(true);
        baseBind.related.setChangeAlphaWhenPress(true);
        baseBind.comment.setChangeAlphaWhenPress(true);
        baseBind.download.setOnClickListener(v -> {
            /*if (letter.getPage_count() == 1) {
                IllustDownload.downloadIllustFirstPage(letter, (BaseActivity<?>) mContext);
            } else {
                IllustDownload.downloadIllustAllPages(letter, (BaseActivity<?>) mContext);
            }
            checkDownload();
            if (Shaft.sSettings.isAutoPostLikeWhenDownload() && !letter.isIs_bookmarked()) {
                MoodBoxOperate.postLikeDefaultStarType(letter);
            }*/
            Common.showToast(R.string.string_close_2);
        });

        baseBind.download.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                String[] IMG_RESOLUTION_TITLE = new String[]{
                        getString(R.string.string_280),
                        getString(R.string.string_281),
                        getString(R.string.string_282),
                        getString(R.string.string_283)
                };
                String[] IMG_RESOLUTION = new String[]{
                        Params.IMAGE_RESOLUTION_ORIGINAL,
                        Params.IMAGE_RESOLUTION_LARGE,
                        Params.IMAGE_RESOLUTION_MEDIUM,
                        Params.IMAGE_RESOLUTION_SQUARE_MEDIUM
                };
                new QMUIDialog.CheckableDialogBuilder(mContext)
                        .setSkinManager(QMUISkinManager.defaultInstance(mContext))
                        .addItems(IMG_RESOLUTION_TITLE, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                /*if (letter.getPage_count() == 1) {
                                    IllustDownload.downloadIllustFirstPageWithResolution(letter, IMG_RESOLUTION[which], (BaseActivity<?>) mContext);
                                } else {
                                    IllustDownload.downloadIllustAllPagesWithResolution(letter, IMG_RESOLUTION[which], (BaseActivity<?>) mContext);
                                }*/
                                Common.showToast(R.string.string_close_2);
                                dialog.dismiss();
                            }
                        })
                        .create()
                        .show();
                return true;
            }
        });
        baseBind.letterId.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Common.copy(mContext, String.valueOf(letter.getId()));
            }
        });
        baseBind.userId.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Common.copy(mContext, String.valueOf(letter.getUser().getId()));
            }
        });
        Glide.with(mContext)
                .load(GlideUtil.getUrl(letter.getUser().getProfile_image_urls().getMedium()))
                .error(R.drawable.no_profile)
                .into(baseBind.userHead);

        Shaft.appViewModel.getFollowUserLiveData(letter.getUser().getId()).observe(this, new Observer<Integer>() {
            @Override
            public void onChanged(Integer integer) {
                updateFollowUserUI(integer);
            }
        });
    }

    private CallBackReceiver mReceiver;

    @Override
    public void onResume() {
        super.onResume();
//        checkDownload();
    }

    private int recyHeight = 0;

    /*private void checkDownload() {
        if (Common.isIllustDownloaded(letter)) {
            baseBind.download.setText(R.string.string_337);
        } else {
            baseBind.download.setText(R.string.string_72);
        }
    }*/

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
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
                            int beforeStarCount = letter.getTotal_like();
                            int afterStarCount = beforeStarCount + 1;
                            letter.setTotal_like(afterStarCount);
                            baseBind.totalLike.setText(String.valueOf(afterStarCount));
                        } else {
                            letter.setIs_liked(false);
                            baseBind.postLike.setImageResource(R.drawable.ic_favorite_grey_24dp);
                            int beforeStarCount = letter.getTotal_like();
                            int afterStarCount = beforeStarCount - 1;
                            letter.setTotal_like(afterStarCount);
                            baseBind.totalLike.setText(String.valueOf(afterStarCount));
                        }
                    }
                }
            }
        });
        intentFilter.addAction(Params.LIKED_LETTER);
        LocalBroadcastManager.getInstance(mContext).registerReceiver(mReceiver, intentFilter);
    }

    @Override
    public void onDestroy() {
        if (mReceiver != null) {
            LocalBroadcastManager.getInstance(mContext).unregisterReceiver(mReceiver);
        }
        super.onDestroy();
    }

    @Override
    public void onDestroyView() {
        try {
            if (baseBind != null && baseBind.recyclerView != null) {
                baseBind.recyclerView.setAdapter(null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        super.onDestroyView();
    }

    @Override
    public void vertical() {
        //竖屏
        baseBind.toolbar.setPadding(0, Shaft.statusHeight, 0, 0);
    }

    @Override
    public SmartRefreshLayout getSmartRefreshLayout() {
        return baseBind.refreshLayout;
    }

    private void updateFollowUserUI(int status){
        if(AppLevelViewModel.FollowUserStatus.isFollowed(status)){
            baseBind.follow.setText(R.string.string_177);
        }else{
            baseBind.follow.setText(R.string.string_178);
        }
    }
}

package com.tomuli.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.viewpager.widget.ViewPager;

import com.tomuli.R;
import com.tomuli.core.Container;
import com.tomuli.core.Mapper;
import com.tomuli.core.PageData;
import com.tomuli.databinding.ActivityViewPagerBinding;
import com.tomuli.fragments.FragmentImageDetail;
import com.tomuli.fragments.FragmentLetter;
import com.tomuli.fragments.FragmentSingleLetter;
import com.tomuli.fragments.FragmentSingleUgora;
import com.tomuli.helper.DeduplicateArrayList;
import com.tomuli.http.NullCtrl;
import com.tomuli.http.Retro;
import com.tomuli.model.ListLetter;
import com.tomuli.models.LettersBean;
import com.tomuli.utils.Common;
import com.tomuli.utils.MoodBoxOperate;
import com.tomuli.utils.Params;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

public class VActivity extends BaseActivity<ActivityViewPagerBinding> {

    private String pageUUID = "";
    private int index = 0;

    @Override
    protected void initBundle(Bundle bundle) {
        pageUUID = bundle.getString(Params.PAGE_UUID);
        index = bundle.getInt(Params.POSITION);
    }

    @Override
    protected int initLayout() {
        return R.layout.activity_view_pager;
    }

    @Override
    protected void initView() {
        PageData pageData = Container.get().getPage(pageUUID);
        if (pageData != null) {
            baseBind.viewPager.setAdapter(new FragmentStatePagerAdapter(getSupportFragmentManager(), 0) {
                @NonNull
                @Override
                public Fragment getItem(int position) {
                    LettersBean LettersBean = pageData.getList().get(position);
                    if (LettersBean.getId() == 0 || !LettersBean.isVisible()) {
                        return FragmentImageDetail.newInstance(LettersBean.getImage_urls().getMaxImage());
                    } else if (LettersBean.isGif()) {
                        return FragmentSingleUgora.newInstance(LettersBean);
                    } else {
                        if (Shaft.sSettings.isUseFragmentIllust()) {
                            return FragmentLetter.newInstance(LettersBean);
                        } else {
                            return FragmentSingleLetter.newInstance(LettersBean);
                        }
                    }
                }

                @Override
                public int getCount() {
                    return pageData.getList().size();
                }

                @Nullable
                @org.jetbrains.annotations.Nullable
                @Override
                public Parcelable saveState() {
                    Bundle bundle = (Bundle) super.saveState();
                    if (bundle != null) {
                        bundle.putParcelableArray("states", null);
                    }
                    return bundle;
                }
            });
            baseBind.viewPager.setOffscreenPageLimit(2);

            ViewPager.OnPageChangeListener listener = new ViewPager.OnPageChangeListener() {
                @Override
                public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

                }

                @Override
                public void onPageSelected(int position) {
                    Common.showLog("Container onPageSelected " + position);
                    if (Common.isEmpty(pageData.getList())) {
                        return;
                    }

                    if (position >= pageData.getList().size()) {
                        return;
                    }

                    if (Shaft.sSettings.isSaveViewHistory()) {
                        MoodBoxOperate.insertIllustViewHistory(pageData.getList().get(position));
                    }

                    if (position == (pageData.getList().size() - 1) || position == (pageData.getList().size() - 2)) {
                        String nextUrl = pageData.getNextUrl();
                        if (!TextUtils.isEmpty(nextUrl)) {
                            if (!Container.get().isNetworking()) {
                                Common.showLog("Container 去请求下一页 " + nextUrl);
                                Retro.getAppApi().getNextLetter(Shaft.sUserModel.getAccess_token(), nextUrl)
                                        .subscribeOn(Schedulers.newThread())
                                        .observeOn(AndroidSchedulers.mainThread())
                                        .subscribe(new NullCtrl<ListLetter>() {
                                            @Override
                                            public void success(ListLetter listLetter) {
                                                Mapper mapper = new Mapper<ListLetter>();
                                                listLetter = (ListLetter) mapper.apply(listLetter);
                                                Common.showLog("Container 下一页请求成功 ");
                                                Intent intent = new Intent(Params.FRAGMENT_ADD_DATA);
                                                intent.putExtra(Params.PAGE_UUID, pageUUID);
                                                intent.putExtra(Params.CONTENT, listLetter);
                                                LocalBroadcastManager.getInstance(Shaft.getContext()).sendBroadcast(intent);

                                                // pageData.getList().addAll(listLetter.getList());
                                                DeduplicateArrayList.addAllWithNoRepeat(pageData.getList(), listLetter.getList());
                                                pageData.setNextUrl(listLetter.getNextUrl());
                                                if (baseBind.viewPager.getAdapter() != null) {
                                                    baseBind.viewPager.getAdapter().notifyDataSetChanged();
                                                }
                                            }

                                            @Override
                                            public void must() {
                                                super.must();
                                                Container.get().setNetworking(false);
                                            }

                                            @Override
                                            public void subscribe(Disposable d) {
                                                super.subscribe(d);
                                                Container.get().setNetworking(true);
                                            }
                                        });
                            } else {
                                Common.showLog("Container 不去请求下一页 00");
                            }
                        } else {
                            Common.showLog("Container 不去请求下一页 11");
                        }
                    }
                }

                @Override
                public void onPageScrollStateChanged(int state) {

                }
            };
            baseBind.viewPager.addOnPageChangeListener(listener);

            if(index < pageData.getList().size()){
                baseBind.viewPager.setCurrentItem(index);
            }

            if(index == 0){
                baseBind.viewPager.post(() -> listener.onPageSelected(baseBind.viewPager.getCurrentItem()));
            }
        } else {
            finish();
        }
    }

    @Override
    protected void initData() {

    }

    @Override
    protected void onDestroy() {
        MoodBoxOperate.clearBack();
        super.onDestroy();
    }

    @Override
    protected void onPause() {
        //通知外界列表，滚动到正确的位置
        Intent intent = new Intent(Params.FRAGMENT_SCROLL_TO_POSITION);
        intent.putExtra(Params.INDEX, baseBind.viewPager.getCurrentItem());
        intent.putExtra(Params.PAGE_UUID, pageUUID);
        LocalBroadcastManager.getInstance(Shaft.getContext()).sendBroadcast(intent);
        super.onPause();
    }

    @Override
    public boolean hideStatusBar() {
        return true;
    }
}

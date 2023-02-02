package com.tomuli.fragments;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.CallSuper;
import androidx.databinding.ViewDataBinding;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.scwang.smart.refresh.footer.ClassicsFooter;
import com.scwang.smart.refresh.header.FalsifyFooter;
import com.tomuli.R;
import com.tomuli.adapters.BaseAdapter;
import com.tomuli.adapters.EventAdapter;
import com.tomuli.adapters.IAdapter;
import com.tomuli.core.Container;
import com.tomuli.core.PageData;
import com.tomuli.core.RemoteRepo;
import com.tomuli.http.NullCtrl;
import com.tomuli.interfaces.ListShow;
import com.tomuli.model.ListLetter;
import com.tomuli.models.Starable;
import com.tomuli.notification.BaseReceiver;
import com.tomuli.notification.CallBackReceiver;
import com.tomuli.notification.CommonReceiver;
import com.tomuli.utils.Common;
import com.tomuli.utils.Params;

import java.util.List;

/**
 * 联网获取xx列表，
 *
 * @param <Layout>   这个列表的LayoutBinding
 * @param <Response> 这次请求的Response
 * @param <Item>     这个列表的单个Item实体类
 */
public abstract class NetListFragment<Layout extends ViewDataBinding,
        Response extends ListShow<Item>, Item> extends ListFragment<Layout, Item> {

    protected RemoteRepo<Response> mRemoteRepo;
    protected Response mResponse;
    protected BroadcastReceiver mReceiver = null, dataReceiver = null, scrollReceiver = null;
    protected boolean isLoading = false;

    @Override
    public void fresh() {
        if (!mRemoteRepo.localData()) {
            emptyRela.setVisibility(View.INVISIBLE);
            if(isLoading) return;
            isLoading = true;
            mRemoteRepo.getFirstData(new NullCtrl<Response>() {
                @Override
                public void success(Response response) {
                    Common.showLog("trace 000");
                    Common.showLog("处理响应");
                    if (!isAdded()) {
                        return;
                    }
                    Common.showLog("trace 111");
                    mResponse = response;
                    tryCatchResponse(mResponse);
                    List<Item> mResponseList = mResponse.getList();
                    if (!Common.isEmpty(mResponseList)) {
                        Common.showLog("trace 222 " + mAdapter.getItemCount());
                        beforeFirstLoad(mResponseList);
                        int beforeLoadSize = getStartSize();
                        mModel.load(mResponseList, true);
                        if (mRemoteRepo.hasEffectiveUserFollowStatus()) {
                            mModel.tidyAppViewModel();
                        }
                        allItems = mModel.getContent();
                        int afterLoadSize = getStartSize();
                        onFirstLoaded(mResponseList);
                        mRecyclerView.setVisibility(View.VISIBLE);
                        emptyRela.setVisibility(View.INVISIBLE);
                        mAdapter.notifyItemRangeInserted(beforeLoadSize, afterLoadSize - beforeLoadSize);
                        Common.showLog("trace 777 " + mAdapter.getItemCount() + " allItems.size():" + allItems.size() + " modelSize:" + mModel.getContent().size());
                    } else {
                        Common.showLog("trace 333");
                        mRecyclerView.setVisibility(View.INVISIBLE);
                        emptyRela.setVisibility(View.VISIBLE);
                    }
                    Common.showLog("trace 444");
                    mRemoteRepo.setNextUrl(mResponse.getNextUrl());
                    mAdapter.setNextUrl(mResponse.getNextUrl());
                    if (!TextUtils.isEmpty(mResponse.getNextUrl())) {
                        Common.showLog("trace 555");
                        mRefreshLayout.setRefreshFooter(new ClassicsFooter(mContext));
                    } else {
                        Common.showLog("trace 666");
                        mRefreshLayout.setRefreshFooter(new FalsifyFooter(mContext));
                    }
                }

                @Override
                public void must(boolean isSuccess) {
                    Common.showLog("结束" + isSuccess);
                    mRefreshLayout.finishRefresh(isSuccess);
                    isLoading = false;
                }

                @Override
                public void onError(Throwable e) {
                    super.onError(e);
                    Common.showLog("失败");
                    mRecyclerView.setVisibility(View.INVISIBLE);
                    emptyRela.setVisibility(View.VISIBLE);
                }
            });
        } else {
            showDataBase();
        }
    }

    private void tryCatchResponse(Response response) {
        try {
            onResponse(response);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void loadMore() {
        if (!TextUtils.isEmpty(mRemoteRepo.getNextUrl())) {
            if(isLoading) return;
            isLoading = true;
            mRemoteRepo.getNextData(new NullCtrl<Response>() {
                @Override
                public void success(Response response) {
                    if (!isAdded()) {
                        return;
                    }
                    mResponse = response;
                    List<Item> mResponseList = mResponse.getList();
                    if (!Common.isEmpty(mResponseList)) {
                        beforeNextLoad(mResponseList);
                        int beforeLoadSize = getStartSize();
                        mModel.load(mResponseList, false);
                        if (mRemoteRepo.hasEffectiveUserFollowStatus()) {
                            mModel.tidyAppViewModel(mResponseList);
                        }
                        allItems = mModel.getContent();
                        int afterLoadSize = getStartSize();
                        onNextLoaded(mResponseList);
                        mAdapter.notifyItemRangeInserted(beforeLoadSize, afterLoadSize - beforeLoadSize);
                    }
                    mRemoteRepo.setNextUrl(mResponse.getNextUrl());
                    mAdapter.setNextUrl(mResponse.getNextUrl());
                    if (!TextUtils.isEmpty(mResponse.getNextUrl())) {
                        mRefreshLayout.setRefreshFooter(new ClassicsFooter(mContext));
                    } else {
                        mRefreshLayout.setRefreshFooter(new FalsifyFooter(mContext));
                    }
                }

                @Override
                public void must(boolean isSuccess) {
                    mRefreshLayout.finishLoadMore(isSuccess);
                    isLoading = false;
                }
            });
        } else {
            if (mRemoteRepo.showNoDataHint()) {
                Common.showToast(getString(R.string.string_224));
            }
            mRefreshLayout.finishLoadMore();
        }
    }

    @Override
    protected void initData() {
        mRemoteRepo = (RemoteRepo<Response>) mModel.getBaseRepo();
        super.initData();
    }

    /**
     * FragmentR页面，调试过程中不需要每次都刷新，就调用这个方法来加载数据。只是为了方便测试
     */
    public void showDataBase() {
    }

    public void onResponse(Response response) {

    }

    @CallSuper
    @Override
    public void onAdapterPrepared() {
        mAdapter.setUuid(uuid);
        //注册本地广播
        if (mAdapter instanceof IAdapter || mAdapter instanceof EventAdapter) {
            {
                IntentFilter intentFilter = new IntentFilter();
                mReceiver = new CommonReceiver((BaseAdapter<Starable, ?>) mAdapter);
                intentFilter.addAction(Params.LIKED_LETTER);
                LocalBroadcastManager.getInstance(mContext).registerReceiver(mReceiver, intentFilter);
            }
            if (mAdapter instanceof IAdapter) {
                addPageLoadReceiver();
                addPageScrollReceiver();
            }
        }/* else if (mAdapter instanceof UAdapter || mAdapter instanceof UserHAdapter || mAdapter instanceof SimpleUserAdapter) {
            IntentFilter intentFilter = new IntentFilter();
            mReceiver = new CommonReceiver((BaseAdapter<Starable, ?>) mAdapter);
            intentFilter.addAction(Params.LIKED_USER);
            LocalBroadcastManager.getInstance(mContext).registerReceiver(mReceiver, intentFilter);
        } else if (mAdapter instanceof NAdapter) {
            IntentFilter intentFilter = new IntentFilter();
            mReceiver = new CommonReceiver((BaseAdapter<Starable, ?>) mAdapter);
            intentFilter.addAction(Params.LIKED_NOVEL);
            LocalBroadcastManager.getInstance(mContext).registerReceiver(mReceiver, intentFilter);
        }*/

        // 预加载
        if (mAdapter instanceof IAdapter) {
            mAdapter.onPreload = this::loadMore;
        }
    }

    @Override
    public void onDestroy() {
        if (mReceiver != null) {
            LocalBroadcastManager.getInstance(mContext).unregisterReceiver(mReceiver);
        }
        if (dataReceiver != null) {
            LocalBroadcastManager.getInstance(mContext).unregisterReceiver(dataReceiver);
        }
        if (scrollReceiver != null) {
            LocalBroadcastManager.getInstance(mContext).unregisterReceiver(scrollReceiver);
        }
        super.onDestroy();
    }

    private void addPageLoadReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        dataReceiver = new CallBackReceiver(new BaseReceiver.CallBack() {
            @Override
            public void onReceive(Context context, Intent intent) {
                Bundle bundle = intent.getExtras();
                if (bundle != null) {
                    //接受VActivity传过来的ListIllust 数据
                    final String intentUUID = intent.getStringExtra(Params.PAGE_UUID);
                    PageData pageData = Container.get().getPage(intentUUID);
                    if (pageData != null && TextUtils.equals(pageData.getUUID(), uuid)) {
                        ListLetter listLetter = (ListLetter) bundle.getSerializable(Params.CONTENT);
                        if (listLetter != null && !Common.isEmpty(listLetter.getList())) {
                            if (!isAdded()) {
                                return;
                            }
                            mResponse = (Response) listLetter;
                            List<Item> mResponseList = mResponse.getList();
                            if (!Common.isEmpty(mResponseList)) {
                                beforeNextLoad(mResponseList);
                                int beforeLoadSize = getStartSize();
                                mModel.load(mResponseList, false);
                                if (mRemoteRepo.hasEffectiveUserFollowStatus()) {
                                    mModel.tidyAppViewModel(mResponseList);
                                }
                                allItems = mModel.getContent();
                                int afterLoadSize = getStartSize();
                                onNextLoaded(mResponseList);
                                mAdapter.notifyItemRangeInserted(beforeLoadSize, afterLoadSize - beforeLoadSize);
                            }
                            mRemoteRepo.setNextUrl(mResponse.getNextUrl());
                            mAdapter.setNextUrl(mResponse.getNextUrl());
                            if (!TextUtils.isEmpty(mResponse.getNextUrl())) {
                                mRefreshLayout.setRefreshFooter(new ClassicsFooter(mContext));
                            } else {
                                mRefreshLayout.setRefreshFooter(new FalsifyFooter(mContext));
                            }
                        }
                    }
                }
            }
        });
        intentFilter.addAction(Params.FRAGMENT_ADD_DATA);
        LocalBroadcastManager.getInstance(mContext).registerReceiver(dataReceiver, intentFilter);
    }

    private void addPageScrollReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        scrollReceiver = new CallBackReceiver(new BaseReceiver.CallBack() {
            @Override
            public void onReceive(Context context, Intent intent) {
                Bundle bundle = intent.getExtras();
                if (bundle != null) {
                    int index = bundle.getInt(Params.INDEX);
                    String pageUUID = bundle.getString(Params.PAGE_UUID);
                    if (TextUtils.equals(pageUUID, uuid)) {
                        try {
                            mRecyclerView.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    mRecyclerView.smoothScrollToPosition(index + mAdapter.headerSize());
                                }
                            }, 200L);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        });
        intentFilter.addAction(Params.FRAGMENT_SCROLL_TO_POSITION);
        LocalBroadcastManager.getInstance(mContext).registerReceiver(scrollReceiver, intentFilter);
    }
}

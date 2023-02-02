package com.tomuli.fragments;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.scwang.smart.refresh.header.FalsifyFooter;
import com.tomuli.R;
import com.tomuli.activities.Shaft;
import com.tomuli.adapters.BaseAdapter;
import com.tomuli.adapters.IAdapterWithHeadView;
import com.tomuli.core.RemoteRepo;
import com.tomuli.core.RxRun;
import com.tomuli.core.RxRunnable;
import com.tomuli.core.TryCatchObserverImpl;
import com.tomuli.database.AppDatabase;
import com.tomuli.database.LetterRecmdEntity;
import com.tomuli.databinding.FragmentBaseListBinding;
import com.tomuli.databinding.RecyLetterStaggerBinding;
import com.tomuli.helper.StaggeredManager;
import com.tomuli.http.NullCtrl;
import com.tomuli.model.ListLetter;
import com.tomuli.model.RecmdLetter;
import com.tomuli.models.LettersBean;
import com.tomuli.notification.BaseReceiver;
import com.tomuli.notification.CallBackReceiver;
import com.tomuli.repo.RecmdLetterRepo;
import com.tomuli.utils.Common;
import com.tomuli.utils.DensityUtil;
import com.tomuli.utils.Params;
import com.tomuli.view.SpacesItemWithHeadDecoration;
import com.tomuli.viewmodel.RecmdModel;
import com.tomuli.viewmodel.BaseModel;

import java.util.ArrayList;
import java.util.List;

public class FragmentRecmdLetter extends NetListFragment<FragmentBaseListBinding,
        RecmdLetter, LettersBean> {

    private String dataType;
    private List<LetterRecmdEntity> localData;
    private BroadcastReceiver relatedReceiver;

    public static FragmentRecmdLetter newInstance(String dataType) {
        Bundle args = new Bundle();
        args.putString(Params.DATA_TYPE, dataType);
        FragmentRecmdLetter fragment = new FragmentRecmdLetter();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void initBundle(Bundle bundle) {
        dataType = bundle.getString(Params.DATA_TYPE);
    }

    @Override
    public Class<? extends BaseModel<LettersBean>> modelClass() {
        return RecmdModel.class;
    }

    @Override
    public RemoteRepo<ListLetter> repository() {
        return new RecmdLetterRepo(dataType);
    }

    @Override
    public BaseAdapter<LettersBean, RecyLetterStaggerBinding> adapter() {
        Common.showLog("adapter开始");

        return new IAdapterWithHeadView(allItems, mContext, dataType).setShowRelated(Shaft.sSettings.isShowRelatedWhenStar());
    }

    @Override
    public void onAdapterPrepared() {
        Common.showLog("onAdapterPrepared开始");

        super.onAdapterPrepared();
        IntentFilter intentFilter = new IntentFilter();
        relatedReceiver = new CallBackReceiver(new BaseReceiver.CallBack() {
            @Override
            public void onReceive(Context context, Intent intent) {
                Bundle bundle = intent.getExtras();
                if (bundle != null) {
                    int index = bundle.getInt(Params.INDEX);
                    ListLetter listLetter = (ListLetter) bundle.getSerializable(Params.CONTENT);
                    System.out.println(bundle.getSerializable(Params.CONTENT));
                    if (listLetter != null){
                        System.out.println(listLetter.getLetters());
                        if (!Common.isEmpty(listLetter.getList())) {
                            if (!isAdded()) {
                                return;
                            }
                            List<LettersBean> temp = new ArrayList<>();
                            for (int i = 0; i < listLetter.getList().size(); i++) {
                                listLetter.getList().get(i).setRelated(true);
                                if (i < 5) {
                                    temp.add(listLetter.getList().get(i));
                                } else {
                                    break;
                                }
                            }

                            if (!Common.isEmpty(temp)) {
                                if (index < allItems.size()) {
                                    mModel.load(temp, index);
//                                    Common.showToast(index);
                                    mAdapter.notifyItemRangeInserted(index + 1, temp.size());
                                    mAdapter.notifyItemRangeChanged(index + 1, allItems.size() - index - 1);
                                }
                            }
                        }
                    }
                }
            }
        });
        intentFilter.addAction(Params.FRAGMENT_ADD_RELATED_DATA);
        LocalBroadcastManager.getInstance(mContext).registerReceiver(relatedReceiver, intentFilter);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (relatedReceiver != null) {
            LocalBroadcastManager.getInstance(mContext).unregisterReceiver(relatedReceiver);
        }
    }

    @Override
    public void initRecyclerView() {
        StaggeredManager layoutManager =
                new StaggeredManager(Shaft.sSettings.getLineCount(), StaggeredGridLayoutManager.VERTICAL);
        layoutManager.setGapStrategy(StaggeredGridLayoutManager.GAP_HANDLING_NONE);
        baseBind.recyclerView.setLayoutManager(layoutManager);
        baseBind.recyclerView.addItemDecoration(new SpacesItemWithHeadDecoration(DensityUtil.dp2px(8.0f)));
    }

    @Override
    public String getToolbarTitle() {
        return getString(R.string.string_239) + dataType;
    }

    @Override
    public boolean showToolbar() {
        return getString(R.string.string_240).equals(dataType);
    }

    @Override
    public void onFirstLoaded(List<LettersBean> lettersBean) {
        Common.showLog("数据初始化");
        ((RecmdModel) mModel).getRankList().clear();
        RxRun.runOn(new RxRunnable<Void>() {
            @Override
            public Void execute() {
                if (allItems != null) {
                    if (allItems.size() >= 20) {
                        for (int i = 0; i < 20; i++) {
                            insertViewHistory(allItems.get(i));
                        }
                    } else {
                        for (int i = 0; i < allItems.size(); i++) {
                            insertViewHistory(allItems.get(i));
                        }
                    }
                }
                return null;
            }
        }, new TryCatchObserverImpl<>());
        ((RecmdModel) mModel).getRankList().addAll(mResponse.getRanking_letters());
        ((IAdapterWithHeadView) mAdapter).setHeadData(((RecmdModel) mModel).getRankList());
        mModel.tidyAppViewModel(((RecmdModel) mModel).getRankList());
    }

    private void insertViewHistory(LettersBean lettersBean) {
        LetterRecmdEntity letterRecmdEntity = new LetterRecmdEntity();
        letterRecmdEntity.setLetterId(lettersBean.getId());
        letterRecmdEntity.setLetterJson(Shaft.sGson.toJson(lettersBean));
        letterRecmdEntity.setTime(System.currentTimeMillis());
        AppDatabase.getAppDatabase(Shaft.getContext()).recmdDao().insert(letterRecmdEntity);
    }

    @Override
    public void showDataBase() {
        if (Common.isEmpty(localData)) {
            Common.showLog("localData为空");
            return;
        }
        RxRun.runOn(new RxRunnable<List<LettersBean>>() {
            @Override
            public List<LettersBean> execute() throws Exception {
                Thread.sleep(100);
                List<LettersBean> temp = new ArrayList<>();
                for (int i = 0; i < localData.size(); i++) {
                    LettersBean illustsBean = Shaft.sGson.fromJson(
                            localData.get(i).getLetterJson(), LettersBean.class);
/*                    if (!IllustNovelFilter.judge(illustsBean)) {
                        temp.add(illustsBean);
                    }*/
                }
                Common.showLog(temp.get(0).toString());
                return temp;
            }
        }, new NullCtrl<List<LettersBean>>() {
            @Override
            public void success(List<LettersBean> lettersBean) {
                allItems.addAll(lettersBean);
                ((RecmdModel) mModel).getRankList().addAll(lettersBean);
                mModel.tidyAppViewModel(lettersBean);
                ((IAdapterWithHeadView) mAdapter).setHeadData(((RecmdModel) mModel).getRankList());
                mAdapter.notifyItemRangeInserted(mAdapter.headerSize(), allItems.size());
            }

            @Override
            public void must(boolean isSuccess) {
                baseBind.refreshLayout.finishRefresh(isSuccess);
                baseBind.refreshLayout.setRefreshFooter(new FalsifyFooter(mContext));
            }
        });
    }
}

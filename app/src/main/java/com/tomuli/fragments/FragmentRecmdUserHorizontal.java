package com.tomuli.fragments;

import android.content.Intent;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.tomuli.R;
import com.tomuli.activities.Shaft;
import com.tomuli.activities.UserActivity;
import com.tomuli.adapters.BaseAdapter;
import com.tomuli.adapters.UserHAdapter;
import com.tomuli.core.BaseRepo;
import com.tomuli.core.RxRun;
import com.tomuli.core.RxRunnable;
import com.tomuli.database.AppDatabase;
import com.tomuli.database.LetterRecmdEntity;
import com.tomuli.databinding.FragmentUserHorizontalBinding;
import com.tomuli.databinding.RecyUserPreviewHorizontalBinding;
import com.tomuli.http.NullCtrl;
import com.tomuli.interfaces.OnItemClickListener;
import com.tomuli.model.ListUser;
import com.tomuli.models.LettersBean;
import com.tomuli.models.UserPreviewsBean;
import com.tomuli.repo.RecmdUserRepo;
import com.tomuli.utils.DensityUtil;
import com.tomuli.utils.Params;
import com.tomuli.view.LinearItemHorizontalDecoration;

import java.util.ArrayList;
import java.util.List;

import jp.wasabeef.recyclerview.animators.BaseItemAnimator;
import jp.wasabeef.recyclerview.animators.FadeInLeftAnimator;


public class FragmentRecmdUserHorizontal extends NetListFragment<FragmentUserHorizontalBinding,
        ListUser, UserPreviewsBean> {

    @Override
    public void initLayout() {
        mLayoutID = R.layout.fragment_user_horizontal;
    }

    @Override
    public BaseAdapter<UserPreviewsBean, RecyUserPreviewHorizontalBinding> adapter() {
        return new UserHAdapter(allItems, mContext).setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(View v, int position, int viewType) {
                Intent intent = new Intent(mContext, UserActivity.class);
                intent.putExtra(Params.USER_ID, allItems.get(position).getUser().getId());
                startActivity(intent);
            }
        });
    }

    @Override
    public BaseRepo repository() {
        return new RecmdUserRepo(true);
    }

    @Override
    public BaseItemAnimator animation() {
        FadeInLeftAnimator fade = new FadeInLeftAnimator();
        fade.setAddDuration(animateDuration);
        fade.setRemoveDuration(animateDuration);
        fade.setMoveDuration(animateDuration);
        fade.setChangeDuration(animateDuration);
        return fade;
    }

    @Override
    public void onFirstLoaded(List<UserPreviewsBean> userPreviewsBeans) {
        mRefreshLayout.setEnableRefresh(false);
        mRefreshLayout.setEnableLoadMore(false);
    }

    @Override
    public void initRecyclerView() {
        baseBind.recyclerView.addItemDecoration(new LinearItemHorizontalDecoration(
                DensityUtil.dp2px(12.0f)));
        LinearLayoutManager manager = new LinearLayoutManager(mContext,
                LinearLayoutManager.HORIZONTAL, false);
        baseBind.recyclerView.setLayoutManager(manager);
        baseBind.recyclerView.setHasFixedSize(true);
    }

    @Override
    public void showDataBase() {
        RxRun.runOn(new RxRunnable<List<LettersBean>>() {
            @Override
            public List<LettersBean> execute() throws Exception {
                List<LetterRecmdEntity> entities = AppDatabase.getAppDatabase(mContext).recmdDao().getAll();
                Thread.sleep(100);
                List<LettersBean> temp = new ArrayList<>();
                for (int i = 0; i < entities.size(); i++) {
                    LettersBean illustsBean = Shaft.sGson.fromJson(
                            entities.get(i).getLetterJson(), LettersBean.class);
                    temp.add(illustsBean);
                }
                return temp;
            }
        }, new NullCtrl<List<LettersBean>>() {
            @Override
            public void success(List<LettersBean> illustsBeans) {
                for (LettersBean illustsBean : illustsBeans) {
                    UserPreviewsBean userPreviewsBean = new UserPreviewsBean();
                    userPreviewsBean.setUser(illustsBean.getUser());
                    allItems.add(userPreviewsBean);
                }
                mAdapter.notifyItemRangeInserted(mAdapter.headerSize(), allItems.size());
            }

            @Override
            public void must(boolean isSuccess) {
                baseBind.refreshLayout.finishRefresh(isSuccess);
                baseBind.refreshLayout.setEnableRefresh(false);
                baseBind.refreshLayout.setEnableLoadMore(false);
            }
        });
    }
}

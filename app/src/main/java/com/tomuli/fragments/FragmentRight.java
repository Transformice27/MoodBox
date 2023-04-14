package com.tomuli.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.databinding.ViewDataBinding;
import androidx.fragment.app.FragmentTransaction;


import com.scwang.smart.refresh.header.FalsifyFooter;
import com.tomuli.R;
import com.tomuli.activities.MainActivity;
import com.tomuli.activities.Shaft;
import com.tomuli.activities.TemplateActivity;
import com.tomuli.adapters.BaseAdapter;
import com.tomuli.adapters.IAdapter;
import com.tomuli.core.BaseRepo;
import com.tomuli.core.RxRun;
import com.tomuli.core.RxRunnable;
import com.tomuli.database.AppDatabase;
import com.tomuli.database.LetterRecmdEntity;
import com.tomuli.databinding.FragmentNewRightBinding;
import com.tomuli.http.NullCtrl;
import com.tomuli.model.ListLetter;
import com.tomuli.models.LettersBean;
import com.tomuli.repo.RightRepo;
import com.tomuli.utils.Common;
import com.tomuli.utils.Params;
import com.tomuli.view.OnCheckChangeListener;
import com.tomuli.viewmodel.DynamicLetterModel;
import com.tomuli.viewmodel.BaseModel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class FragmentRight extends NetListFragment<FragmentNewRightBinding, ListLetter, LettersBean> {

    private FragmentRecmdUserHorizontal headerFragment;

    @Override
    public void initLayout() {
        mLayoutID = R.layout.fragment_new_right;
    }

    @Override
    public Class<? extends BaseModel> modelClass() {
        return DynamicLetterModel.class;
    }

    @Override
    public BaseAdapter<?, ? extends ViewDataBinding> adapter() {
        return new IAdapter(allItems, mContext);
    }

    @Override
    public void initView() {
        super.initView();

/*        if (Dev.hideMainActivityStatus) {
            ViewGroup.LayoutParams headParams = baseBind.head.getLayoutParams();
            headParams.height = Shaft.statusHeight;
            baseBind.head.setLayoutParams(headParams);
        }*/

        baseBind.toolbar.inflateMenu(R.menu.fragment_left);
/*        baseBind.toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mActivity instanceof MainActivity) {
                    ((MainActivity) mActivity).getDrawer().openDrawer(GravityCompat.START, true);
                }
            }
        });*/
/*        baseBind.toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.action_search) {
                    Intent intent = new Intent(mContext, TemplateActivity.class);
                    intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "搜索");
                    startActivity(intent);
                    return true;
                }
                return false;
            }
        });*/
        baseBind.seeMore.setOnClickListener(v -> {
            Intent intent = new Intent(mContext, TemplateActivity.class);
            intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "推荐用户");
            if (headerFragment != null && headerFragment.allItems != null && headerFragment.allItems.size() > 0) {
                Bundle bundle = new Bundle();
                bundle.putSerializable(Params.USER_MODEL, (Serializable) headerFragment.allItems);
                intent.putExtra(Params.USER_MODEL, bundle);
                intent.putExtra(Params.URL, headerFragment.mRemoteRepo.getNextUrl());
            }
            startActivity(intent);
        });
        baseBind.glareLayout.setListener(new OnCheckChangeListener() {
            final String[] types = {Params.TYPE_ALL, Params.TYPE_PUBLIC, Params.TYPE_PRIVATE};
            @Override
            public void onSelect(int index, View view) {
                Common.showLog("glareLayout onSelect " + index);
                if (index < types.length) {
                    restrict = types[index];
                }
                ((RightRepo) mRemoteRepo).setRestrict(restrict);
                forceRefresh();
            }

            @Override
            public void onReselect(int index, View view) {
                Common.showLog("glareLayout onReselect " + index);
                forceRefresh();
            }
        });
        baseBind.dynamicTitleLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scrollToTop();
            }
        });
    }

    @Override
    public BaseRepo repository() {
        return new RightRepo(restrict);
    }

    @Override
    public void initRecyclerView() {
        staggerRecyclerView();
    }

    @Override
    public void lazyData() {
        super.lazyData();

        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        FragmentRecmdUserHorizontal recmdUser = new FragmentRecmdUserHorizontal();
        headerFragment = recmdUser;
        transaction.add(R.id.user_recmd_fragment, recmdUser, "FragmentRecmdUserHorizontal");
        transaction.commitNowAllowingStateLoss();

        baseBind.refreshLayout.autoRefresh();
    }

    @Override
    public boolean autoRefresh() {
        return false;
    }

    private String restrict = Params.TYPE_ALL;

    @Override
    public void showDataBase() {
        RxRun.runOn(new RxRunnable<List<LettersBean>>() {
            @Override
            public List<LettersBean> execute() throws Exception {
                Thread.sleep(100);
                List<LetterRecmdEntity> entities = AppDatabase.getAppDatabase(mContext).recmdDao().getAll();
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
                allItems.addAll(illustsBeans);
                mAdapter.notifyItemRangeInserted(mAdapter.headerSize(), allItems.size());
            }

            @Override
            public void must(boolean isSuccess) {
                baseBind.refreshLayout.finishRefresh(isSuccess);
                baseBind.refreshLayout.setRefreshFooter(new FalsifyFooter(mContext));
            }
        });
    }

    @Override
    public void forceRefresh() {
        emptyRela.setVisibility(View.INVISIBLE);
        super.forceRefresh();
    }
}

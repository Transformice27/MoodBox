package com.tomuli.fragments;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.widget.Toolbar;

import com.tomuli.R;
import com.tomuli.adapters.BaseAdapter;
import com.tomuli.adapters.IAdapter;
import com.tomuli.core.RemoteRepo;
import com.tomuli.database.AppDatabase;
import com.tomuli.databinding.FragmentBaseListBinding;
import com.tomuli.databinding.RecyLetterStaggerBinding;
import com.tomuli.feature.FeatureEntity;
import com.tomuli.model.ListLetter;
import com.tomuli.models.LettersBean;
import com.tomuli.repo.UserLetterRepo;
import com.tomuli.utils.Common;
import com.tomuli.utils.Params;

/**
 * 某人创作的信封
 */
public class FragmentUserLetter extends NetListFragment<FragmentBaseListBinding, ListLetter, LettersBean> {

    private int userID;
    private boolean showToolbar = false;

    public static FragmentUserLetter newInstance(int userID, boolean paramShowToolbar) {
        Bundle args = new Bundle();
        args.putInt(Params.USER_ID, userID);
        args.putBoolean(Params.FLAG, paramShowToolbar);
        FragmentUserLetter fragment = new FragmentUserLetter();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void initBundle(Bundle bundle) {
        userID = bundle.getInt(Params.USER_ID);
        showToolbar = bundle.getBoolean(Params.FLAG);
    }

    @Override
    public RemoteRepo<ListLetter> repository() {
        return new UserLetterRepo(userID);
    }

    @Override
    public BaseAdapter<LettersBean, RecyLetterStaggerBinding> adapter() {
        return new IAdapter(allItems, mContext);
    }

    @Override
    public void initView() {
        super.initView();
        baseBind.toolbar.inflateMenu(R.menu.local_save);
        baseBind.toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getItemId() == R.id.action_bookmark) {
                    FeatureEntity entity = new FeatureEntity();
                    entity.setUuid(userID + "");
                    entity.setShowToolbar(showToolbar);
                    entity.setDataType("信封");
                    entity.setIllustJson(Common.cutToJson(allItems));
                    entity.setUserID(userID);
                    entity.setDateTime(System.currentTimeMillis());
                    AppDatabase.getAppDatabase(mContext).historyDao().insertFeature(entity);
                    Common.showToast("已收藏到精华");
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public boolean showToolbar() {
        return showToolbar;
    }

    @Override
    public String getToolbarTitle() {
        if (showToolbar) {
            return getString(R.string.string_246);
        } else {
            return super.getToolbarTitle();
        }
    }

    @Override
    public void initRecyclerView() {
        staggerRecyclerView();
    }
}

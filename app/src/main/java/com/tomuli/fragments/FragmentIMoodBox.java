package com.tomuli.fragments;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.widget.Toolbar;

import com.tomuli.R;
import com.tomuli.adapters.BaseAdapter;
import com.tomuli.adapters.IAdapter;
import com.tomuli.adapters.IMoodBoxAdapter;
import com.tomuli.core.RemoteRepo;
import com.tomuli.database.AppDatabase;
import com.tomuli.databinding.FragmentBaseListBinding;
import com.tomuli.databinding.RecyLetterStaggerBinding;
import com.tomuli.databinding.RecySingleLineTextNewBinding;
import com.tomuli.feature.FeatureEntity;
import com.tomuli.model.ListIMoodBox;
import com.tomuli.models.IMoodBoxBean;
import com.tomuli.repo.MoodBoxListRepo;
import com.tomuli.utils.Common;
import com.tomuli.utils.Params;

public class FragmentIMoodBox extends NetListFragment<FragmentBaseListBinding, ListIMoodBox, IMoodBoxBean>{

    private int userID;
    private boolean showToolbar = false;

    public static FragmentIMoodBox newInstance(int userID, boolean paramShowToolbar) {
        Bundle args = new Bundle();
        args.putInt(Params.USER_ID, userID);
        args.putBoolean(Params.FLAG, paramShowToolbar);
        FragmentIMoodBox fragment = new FragmentIMoodBox();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void initBundle(Bundle bundle) {
        userID = bundle.getInt(Params.USER_ID);
        showToolbar = bundle.getBoolean(Params.FLAG);
    }

    @Override
    public BaseAdapter<IMoodBoxBean, RecySingleLineTextNewBinding> adapter() {
        return new IMoodBoxAdapter(allItems, mContext);
    }

    @Override
    public RemoteRepo<ListIMoodBox> repository() {
        return new MoodBoxListRepo(userID);
    }

    @Override
    public void initView() {
        super.initView();
    }

    @Override
    public boolean showToolbar() {
        return showToolbar;
    }
}

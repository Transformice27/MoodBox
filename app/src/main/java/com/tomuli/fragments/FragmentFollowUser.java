package com.tomuli.fragments;

import android.os.Bundle;

import com.tomuli.R;
import com.tomuli.adapters.BaseAdapter;
import com.tomuli.adapters.UAdapter;
import com.tomuli.core.RemoteRepo;
import com.tomuli.databinding.FragmentBaseListBinding;
import com.tomuli.databinding.RecyUserPreviewBinding;
import com.tomuli.model.ListUser;
import com.tomuli.models.UserPreviewsBean;
import com.tomuli.repo.FollowUserRepo;
import com.tomuli.utils.Params;


public class FragmentFollowUser extends NetListFragment<FragmentBaseListBinding,
        ListUser, UserPreviewsBean> {

    private int userID;
    private String starType;
    private boolean showToolbar = false;

    public static FragmentFollowUser newInstance(int userID, String starType, boolean pShowToolbar) {
        Bundle args = new Bundle();
        args.putInt(Params.USER_ID, userID);
        args.putString(Params.STAR_TYPE, starType);
        args.putBoolean(Params.FLAG, pShowToolbar);
        FragmentFollowUser fragment = new FragmentFollowUser();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void initBundle(Bundle bundle) {
        userID = bundle.getInt(Params.USER_ID);
        starType = bundle.getString(Params.STAR_TYPE);
        showToolbar = bundle.getBoolean(Params.FLAG);
    }

    @Override
    public RemoteRepo<ListUser> repository() {
        return new FollowUserRepo(userID, starType);
    }

    @Override
    public BaseAdapter<UserPreviewsBean, RecyUserPreviewBinding> adapter() {
        return new UAdapter(allItems, mContext);
    }

    @Override
    public boolean showToolbar() {
        return showToolbar;
    }

    @Override
    public String getToolbarTitle() {
        return getString(R.string.string_232);
    }
}

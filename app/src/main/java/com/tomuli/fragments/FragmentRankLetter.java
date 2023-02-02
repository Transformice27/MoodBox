package com.tomuli.fragments;

import android.os.Bundle;

import com.tomuli.adapters.BaseAdapter;
import com.tomuli.adapters.IAdapter;
import com.tomuli.core.RemoteRepo;
import com.tomuli.databinding.FragmentBaseListBinding;
import com.tomuli.databinding.RecyLetterStaggerBinding;
import com.tomuli.model.ListLetter;
import com.tomuli.models.LettersBean;
import com.tomuli.repo.RankLetterRepo;
import com.tomuli.utils.Params;


/**
 * illust / manga 排行榜都用这个
 */
public class FragmentRankLetter extends NetListFragment<FragmentBaseListBinding,
        ListLetter, LettersBean> {

    private static final String[] API_TITLES = new String[]{"day", "week",
            "month"};
    private static final String[] API_TITLES_MANGA = new String[]{"day_manga",
            "week_manga", "month_manga"};


    private int mIndex = -1;
    private boolean isManga = false;
    private String queryDate = "";

    public static FragmentRankLetter newInstance(int index, String date, boolean isManga) {
        Bundle args = new Bundle();
        args.putInt(Params.INDEX, index);
        args.putBoolean(Params.MANGA, isManga);
        args.putString(Params.DAY, date);
        FragmentRankLetter fragment = new FragmentRankLetter();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void initBundle(Bundle bundle) {
        mIndex = bundle.getInt(Params.INDEX);
        queryDate = bundle.getString(Params.DAY);
        isManga = bundle.getBoolean(Params.MANGA);
    }

    @Override
    public boolean showToolbar() {
        return false;
    }

    @Override
    public RemoteRepo<ListLetter> repository() {
        return new RankLetterRepo(isManga ? API_TITLES_MANGA[mIndex] : API_TITLES[mIndex], queryDate);
    }

    @Override
    public BaseAdapter<LettersBean, RecyLetterStaggerBinding> adapter() {
        return new IAdapter(allItems, mContext);
    }

    @Override
    public void initRecyclerView() {
        staggerRecyclerView();
    }
}

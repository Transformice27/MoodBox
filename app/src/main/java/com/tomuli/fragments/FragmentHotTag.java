package com.tomuli.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.GridLayoutManager;

import com.tomuli.R;
import com.tomuli.adapters.BaseAdapter;
import com.tomuli.adapters.TagAdapter;
import com.tomuli.core.RemoteRepo;
import com.tomuli.databinding.FragmentBaseListBinding;
import com.tomuli.databinding.RecyTagGridBinding;
import com.tomuli.interfaces.OnItemClickListener;
import com.tomuli.model.ListTrendingtag;
import com.tomuli.repo.HotTagRepo;
import com.tomuli.utils.Common;
import com.tomuli.utils.DensityUtil;
import com.tomuli.utils.Params;
import com.tomuli.view.TagItemDecoration;

public class FragmentHotTag extends NetListFragment<FragmentBaseListBinding,
        ListTrendingtag, ListTrendingtag.TrendTagsBean> {

    private String contentType = "";

    public static FragmentHotTag newInstance(String type) {
        Bundle args = new Bundle();
        args.putString(Params.CONTENT_TYPE, type);
        FragmentHotTag fragment = new FragmentHotTag();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void initBundle(Bundle bundle) {
        contentType = bundle.getString(Params.CONTENT_TYPE);
    }

    @Override
    public void initRecyclerView() {
        GridLayoutManager manager = new GridLayoutManager(mContext, 3);
        manager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                if (position == 0) {
                    return 3;
                } else {
                    return 1;
                }
            }
        });
        baseBind.recyclerView.setLayoutManager(manager);
        baseBind.recyclerView.addItemDecoration(new TagItemDecoration(
                3, DensityUtil.dp2px(1.0f), false));
    }

    @Override
    public RemoteRepo<ListTrendingtag> repository() {
        return new HotTagRepo(contentType);
    }

    @Override
    public BaseAdapter<ListTrendingtag.TrendTagsBean, RecyTagGridBinding> adapter() {
        return new TagAdapter(allItems, mContext).setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(View v, int position, int viewType) {
                Common.showToast(R.string.string_close_1);
                /*Intent intent = new Intent(mContext, SearchActivity.class);
                intent.putExtra(Params.KEY_WORD, allItems.get(position).getTag());
                intent.putExtra(Params.INDEX, Params.TYPE_LETTER.equals(contentType) ? 0 : 1);
                startActivity(intent);*/
            }
        });
    }

    @Override
    public boolean showToolbar() {
        return false;
    }
}

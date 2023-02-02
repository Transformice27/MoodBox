package com.tomuli.adapters;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;

import com.bumptech.glide.Glide;
import com.tomuli.R;
import com.tomuli.databinding.RecyTagGridBinding;
import com.tomuli.model.ListTrendingtag;
import com.tomuli.models.LettersBean;
import com.tomuli.utils.Common;
import com.tomuli.utils.GlideUtil;

import java.util.ArrayList;
import java.util.List;

public class TagAdapter extends BaseAdapter<ListTrendingtag.TrendTagsBean, RecyTagGridBinding> {

    private static final float HEADER_RATIO = 0.66f;
    private static final float CONTENT_RATIO = 1.0f;

    public TagAdapter(List<ListTrendingtag.TrendTagsBean> targetList, Context context) {
        super(targetList, context);
    }

    @Override
    public void initLayout() {
        mLayoutID = R.layout.recy_tag_grid;
    }

    @Override
    public void bindData(ListTrendingtag.TrendTagsBean target, ViewHolder<RecyTagGridBinding> bindView, int position) {
        if (position == 0) {
            bindView.baseBind.illustImage.setHeightRatio(HEADER_RATIO);
            Glide.with(mContext)
                    .load(GlideUtil.getLargeImage(allItems.get(position).getLetter()))
                    .placeholder(R.color.light_bg)
                    .into(bindView.baseBind.illustImage);
        } else {
            bindView.baseBind.illustImage.setHeightRatio(CONTENT_RATIO);
            Glide.with(mContext)
                    .load(GlideUtil.getMediumImg(allItems.get(position).getLetter()))
                    .placeholder(R.color.light_bg)
                    .into(bindView.baseBind.illustImage);
        }

        if (TextUtils.isEmpty(allItems.get(position).getName())) {
            bindView.baseBind.chineseTitle.setText("");
        } else {
            bindView.baseBind.chineseTitle.setText(String.format("#%s", allItems.get(position).getName()));
        }
        bindView.baseBind.title.setText(String.format("#%s", allItems.get(position).getTag()));

        bindView.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
//                startDownload();
                Common.showToast(R.string.string_close_1);
                return true;
            }
        });
        if (mOnItemClickListener != null) {
            bindView.itemView.setOnClickListener(v -> mOnItemClickListener.onItemClick(v, position, 0));
        }
    }

/*    @Override
    public Context getContext() {
        return mContext;
    }

    @Override
    public List<LettersBean> getLetterList() {
        List<LettersBean> tempList = new ArrayList<>();
        for (int i = 0; i < allItems.size(); i++) {
            tempList.add(allItems.get(i).getLetter());
        }
        return tempList;
    }*/
}

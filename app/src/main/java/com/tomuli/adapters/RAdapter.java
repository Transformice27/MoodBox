package com.tomuli.adapters;

import android.content.Context;

import com.bumptech.glide.Glide;
import com.tomuli.R;
import com.tomuli.databinding.RecyRankLetterHorizontalBinding;
import com.tomuli.models.LettersBean;
import com.tomuli.utils.GlideUtil;

import java.util.List;

public class RAdapter extends BaseAdapter<LettersBean, RecyRankLetterHorizontalBinding> {

    public RAdapter(List<LettersBean> targetList, Context context) {
        super(targetList, context);
    }

    @Override
    public void initLayout() {
        mLayoutID = R.layout.recy_rank_letter_horizontal;
    }

    @Override
    public void bindData(LettersBean target, ViewHolder<RecyRankLetterHorizontalBinding> bindView, int position) {
        bindView.baseBind.title.setText(allItems.get(position).getTitle());
        bindView.baseBind.author.setText(allItems.get(position).getUser().getName());
        Glide.with(mContext).load(GlideUtil.getUrl(allItems.get(position)
                .getImage_urls().getMedium()))
                .placeholder(R.color.light_bg).into(bindView.baseBind.illustImage);
        Glide.with(mContext).load(GlideUtil.getUrl(allItems.get(position)
                .getUser().getProfile_image_urls().getMedium()))
                .placeholder(R.color.light_bg).error(R.drawable.no_profile).into(bindView.baseBind.userHead);
        if (mOnItemClickListener != null) {
            bindView.itemView.setOnClickListener(v -> mOnItemClickListener.onItemClick(v, position, 0));
        }
    }
}

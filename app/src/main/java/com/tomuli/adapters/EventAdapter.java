package com.tomuli.adapters;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;

import com.bumptech.glide.Glide;
import com.tomuli.R;
import com.tomuli.databinding.RecyUserEventBinding;
import com.tomuli.models.LettersBean;
import com.tomuli.utils.GlideUtil;

import java.util.List;

//你所关注用户的动态
public class EventAdapter extends BaseAdapter<LettersBean, RecyUserEventBinding> {

    private final int imageSize;

    public EventAdapter(List<LettersBean> targetList, Context context) {
        super(targetList, context);
        imageSize = mContext.getResources().getDisplayMetrics().widthPixels;
    }

    @Override
    public void initLayout() {
        mLayoutID = R.layout.recy_user_event;
    }

    @Override
    public void bindData(LettersBean target, ViewHolder<RecyUserEventBinding> bindView, int position) {
        ViewGroup.LayoutParams params = bindView.baseBind.illustImage.getLayoutParams();
        params.height = imageSize * 2 / 3;
        params.width = imageSize;
        bindView.baseBind.illustImage.setLayoutParams(params);
        bindView.baseBind.userName.setText(allItems.get(position).getUser().getName());
        bindView.baseBind.star.setText(allItems.get(position).isIs_liked() ?
                mContext.getString(R.string.string_179) :
                mContext.getString(R.string.string_180));
        if (!TextUtils.isEmpty(target.getCaption())) {
            bindView.baseBind.description.setVisibility(View.VISIBLE);
            bindView.baseBind.description.setHtml(target.getCaption());
        } else {
            bindView.baseBind.description.setVisibility(View.GONE);
        }
        if (!TextUtils.isEmpty(allItems.get(position).getCreate_date())) {
            bindView.baseBind.postTime.setText(String.format("%s发布", allItems.get(position).getCreate_date().substring(0, 16)));
        }

        Glide.with(mContext).load(GlideUtil.getUrl(allItems.get(position)
                .getUser().getProfile_image_urls().getMedium())).into(bindView.baseBind.userHead);
        Glide.with(mContext).load(GlideUtil.getLargeImage(allItems.get(position)))
                .placeholder(R.color.light_bg)
                .into(bindView.baseBind.illustImage);
        if (mOnItemClickListener != null) {
            bindView.itemView.setOnClickListener(v -> mOnItemClickListener.onItemClick(v, position, 0));
            bindView.baseBind.userHead.setOnClickListener(v -> mOnItemClickListener.onItemClick(v, position, 1));
            bindView.baseBind.more.setOnClickListener(v -> mOnItemClickListener.onItemClick(v, position, 4));
            bindView.baseBind.download.setOnClickListener(v -> mOnItemClickListener.onItemClick(v, position, 2));
            bindView.baseBind.star.setOnClickListener(v -> {
                bindView.baseBind.star.setText(allItems.get(position).isIs_liked() ?
                        mContext.getString(R.string.string_180) :
                        mContext.getString(R.string.string_179));
                mOnItemClickListener.onItemClick(v, position, 3);
            });
        }
    }
}

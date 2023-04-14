package com.tomuli.adapters;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.tomuli.R;
import com.tomuli.databinding.RecyUserPreviewBinding;
import com.tomuli.interfaces.FullClickListener;
import com.tomuli.models.LettersBean;
import com.tomuli.models.UserPreviewsBean;
import com.tomuli.utils.Common;
import com.tomuli.utils.GlideUtil;
import com.tomuli.utils.MoodBoxOperate;
import com.tomuli.utils.Params;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class UAdapter extends BaseAdapter<UserPreviewsBean, RecyUserPreviewBinding> {

    private final int imageSize;
    private FullClickListener mFullClickListener;

    public UAdapter(List<UserPreviewsBean> targetList, Context context) {
        super(targetList, context);
        imageSize = (mContext.getResources().getDisplayMetrics().widthPixels -
                2 * mContext.getResources().getDimensionPixelSize(R.dimen.eight_dp)) / 3;
        handleClick();
    }

    @Override
    public void initLayout() {
        mLayoutID = R.layout.recy_user_preview;
    }

    @Override
    public void bindData(UserPreviewsBean target, ViewHolder<RecyUserPreviewBinding> bindView, int position) {
        ViewGroup.LayoutParams params = bindView.baseBind.userShowOne.getLayoutParams();
        params.height = imageSize;
        params.width = imageSize;
        bindView.baseBind.userShowOne.setLayoutParams(params);
        bindView.baseBind.userShowTwo.setLayoutParams(params);
        bindView.baseBind.userShowThree.setLayoutParams(params);
        bindView.baseBind.userName.setText(target.getUser().getName());
        bindView.baseBind.userShowOne.setImageResource(android.R.color.transparent);
        bindView.baseBind.userShowTwo.setImageResource(android.R.color.transparent);
        bindView.baseBind.userShowThree.setImageResource(android.R.color.transparent);

        final List<ImageView> views = Arrays.asList(bindView.baseBind.userShowOne, bindView.baseBind.userShowTwo, bindView.baseBind.userShowThree);
        final List<Serializable> shows = new ArrayList<>(target.getLetters().subList(0, Math.min(3, target.getLetters().size())));
        if (shows.size() < 3) {
            shows.addAll(target.getNovels().subList(0, Math.min(3 - shows.size(), target.getNovels().size())));
        }
        for (int i = 0; i < 3; i++) {
            Serializable item = i < shows.size() ? shows.get(i) : null;
            Object model = null;
            if (item instanceof LettersBean) {
                model = GlideUtil.getMediumImg((LettersBean) shows.get(i));
            }
            /*else if (item instanceof NovelBean) {
                model = GlideUtil.getUrl(((NovelBean) shows.get(i)).getImage_urls().getMedium());
            }*/
            Glide.with(mContext).load(model)
                    .placeholder(R.color.light_bg)
                    .into(views.get(i));
        }

        Glide.with(mContext).load(GlideUtil.getUrl(allItems.get(position)
                .getUser().getProfile_image_urls().getMedium())).error(R.drawable.no_profile).into(bindView.baseBind.userHead);
        Common.showLog("关注：" + allItems.get(position).getUser().isIs_followed());
        bindView.baseBind.postLikeUser.setText(allItems.get(position).getUser().isIs_followed() ?
                mContext.getString(R.string.post_unfollow) : mContext.getString(R.string.post_follow));


        if (mFullClickListener != null) {
            bindView.itemView.setOnClickListener(v ->
                    mFullClickListener.onItemClick(v, position, 0));

            bindView.baseBind.postLikeUser.setOnClickListener(v ->
                    mFullClickListener.onItemClick(bindView.baseBind.postLikeUser, position, 1));

            bindView.baseBind.postLikeUser.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    mFullClickListener.onItemLongClick(bindView.baseBind.postLikeUser, position, 1);
                    return true;
                }
            });
        }
    }

    public UAdapter setFullClickListener(FullClickListener fullClickListener) {
        mFullClickListener = fullClickListener;
        return this;
    }

    private void handleClick() {
        setFullClickListener(new FullClickListener() {
            @Override
            public void onItemClick(View v, int position, int viewType) {
                if (viewType == 0) { //普通item
                    Common.showLog("allItemUser:" + allItems.get(position).toString());
                    Common.showUser(mContext, allItems.get(position));
                } else if (viewType == 1) { //关注按钮
                    if (allItems.get(position).getUser().isIs_followed()) {
                        MoodBoxOperate.postUnFollowUser(allItems.get(position).getUser().getId());
                        Button postFollow = ((Button) v);
                        allItems.get(position).getUser().setIs_followed(false);
                        postFollow.setText(mContext.getString(R.string.post_follow));
                        Common.showLog("关注了");
                    } else {
                        MoodBoxOperate.postFollowUser(allItems.get(position).getUser().getId());
                        allItems.get(position).getUser().setIs_followed(true);
                        Button postFollow = ((Button) v);
                        postFollow.setText(mContext.getString(R.string.post_unfollow));
                        Common.showLog("取消关注了");
                    }
                }
            }

            @Override
            public void onItemLongClick(View v, int position, int viewType) {
                MoodBoxOperate.postFollowUser(allItems.get(position).getUser().getId());
                Button postFollow = ((Button) v);
                postFollow.setText(mContext.getString(R.string.post_unfollow));
            }
        });
    }

    @Override
    public void setLiked(int id, boolean isLike) {
        if (id == 0) {
            return;
        }

        if (allItems == null || allItems.size() == 0) {
            return;
        }

        for (int i = 0; i < allItems.size(); i++) {
            if (allItems.get(i).getUser().getId() == id) {
                //设置这个用户为已关注状态
                allItems.get(i).getUser().setIs_followed(isLike);
                if (headerSize() != 0) {//如果有header
                    notifyItemChanged(i + headerSize());
                } else { //没有header
                    notifyItemChanged(i);
                }
                break;
            }
        }
    }
}

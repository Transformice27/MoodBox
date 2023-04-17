package com.tomuli.adapters;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupWindow;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.target.Target;
import com.qmuiteam.qmui.util.QMUIDisplayHelper;
import com.qmuiteam.qmui.widget.popup.QMUIPopup;
import com.qmuiteam.qmui.widget.popup.QMUIPopups;
import com.tomuli.R;
import com.tomuli.activities.Shaft;
import com.tomuli.activities.TemplateActivity;
import com.tomuli.activities.VActivity;
import com.tomuli.core.Container;
import com.tomuli.core.PageData;
import com.tomuli.databinding.RecyLetterStaggerBinding;
import com.tomuli.dialogs.MuteDialog;
import com.tomuli.interfaces.OnItemClickListener;
import com.tomuli.interfaces.OnItemLongClickListener;
import com.tomuli.models.LettersBean;
import com.tomuli.utils.GlideUtil;
import com.tomuli.utils.Params;

import java.util.List;
import java.util.Locale;


public class IAdapter extends BaseAdapter<LettersBean, RecyLetterStaggerBinding> {

    private static final float MIN_HEIGHT_RATIO = 0.4f;
    private static final float MAX_HEIGHT_RATIO = 3.0f;

    public IAdapter(List<LettersBean> targetList, Context context) {
        super(targetList, context);
        handleClick();
        handleLongClick();
    }

    @Override
    public void initLayout() {
        mLayoutID = R.layout.recy_letter_stagger;
    }

    @Override
    public void bindData(LettersBean target, ViewHolder<RecyLetterStaggerBinding> bindView, int position) {

        float ratio = 1.0f * target.getHeight() / target.getWidth();
        if (ratio > MAX_HEIGHT_RATIO) {
            ratio = MAX_HEIGHT_RATIO;
            bindView.baseBind.illustImage.setHeightRatioAndScaleType(ratio, ImageView.ScaleType.CENTER_CROP);
        } else if (ratio < MIN_HEIGHT_RATIO) {
            ratio = MIN_HEIGHT_RATIO;
            bindView.baseBind.illustImage.setHeightRatioAndScaleType(ratio, ImageView.ScaleType.CENTER_CROP);
        } else {
            bindView.baseBind.illustImage.setHeightRatioAndScaleType(ratio, ImageView.ScaleType.FIT_CENTER);
        }

        if (target.isIs_liked()) {
            bindView.baseBind.likeButton.setImageTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(mContext, R.color.has_liked)));
        } else {
            bindView.baseBind.likeButton.setImageTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(mContext, R.color.not_liked)));
        }
        bindView.baseBind.likeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (target.isIs_liked()) {
                    bindView.baseBind.likeButton.setImageTintList(
                            ColorStateList.valueOf(ContextCompat.getColor(mContext, R.color.not_liked)));
                } else {
                    bindView.baseBind.likeButton.setImageTintList(
                            ColorStateList.valueOf(ContextCompat.getColor(mContext, R.color.has_liked)));
                }
/*                if (Shaft.sSettings.isPrivateStar()) {
                    PixivOperate.postLike(target, Params.TYPE_PRIVATE, showRelated, (position + 2));
                } else {
                    PixivOperate.postLike(target, Params.TYPE_PUBLIC, showRelated, (position + 2));
                }*/
            }
        });
        bindView.baseBind.likeButton.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                Intent intent = new Intent(mContext, TemplateActivity.class);
                intent.putExtra(Params.LETTER_ID, target.getId());
                intent.putExtra(Params.DATA_TYPE, Params.TYPE_LETTER);
                intent.putExtra(Params.TAG_NAMES, target.getTagNames());
                intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "按标签收藏");
                mContext.startActivity(intent);
                return true;
            }
        });

//        GlideUrl imgUrl = Shaft.sSettings.isShowLargeThumbnailImage() ? GlideUtil.getLargeImage(target) : GlideUtil.getMediumImg(target);
        GlideUrl imgUrl = GlideUtil.getMediumImg(target);

        RequestBuilder<Drawable> requestBuilder = Glide.with(mContext)
                .load(imgUrl);
        if (ratio == MIN_HEIGHT_RATIO || ratio == MAX_HEIGHT_RATIO) {
            requestBuilder
                    .override(Target.SIZE_ORIGINAL, Target.SIZE_ORIGINAL)
                    .centerCrop()
                    .placeholder(R.color.second_light_bg)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .error(getBuilder(target))
                    .into(bindView.baseBind.illustImage);
        } else {
            requestBuilder
                    .fitCenter()
                    .placeholder(R.color.second_light_bg)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .error(getBuilder(target))
                    .into(bindView.baseBind.illustImage);
        }

        if (target.getPage_count() == 1) {
            bindView.baseBind.pSize.setVisibility(View.GONE);
        } else {
            bindView.baseBind.pSize.setVisibility(View.VISIBLE);
            bindView.baseBind.pSize.setText(String.format(Locale.getDefault(), "%dP", target.getPage_count()));
        }
        bindView.baseBind.pGif.setVisibility(target.isGif() ? View.VISIBLE : View.GONE);
        bindView.itemView.setOnClickListener(view -> {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(view, position, 0);
            }
        });
        bindView.itemView.setOnLongClickListener(view -> {
            if(mOnItemLongClickListener != null){
                mOnItemLongClickListener.onItemLongClick(view, position, 0);
                return true;
            }
            return false;
        });
        if (target.isRelated()) {
            bindView.baseBind.pRelated.setVisibility(View.VISIBLE);
        } else {
            bindView.baseBind.pRelated.setVisibility(View.GONE);
        }
    }

    public RequestBuilder<Drawable> getBuilder(LettersBean illust) {
        return Glide.with(mContext)
                .load(GlideUtil.getMediumImg(illust))
                .placeholder(R.color.second_light_bg)
                .transition(DrawableTransitionOptions.withCrossFade());
    }

    private void handleClick() {
        setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(View v, int position, int viewType) {
                final PageData pageData = new PageData(uuid, nextUrl, allItems);
                Container.get().addPageToMap(pageData);

                Intent intent = new Intent(mContext, VActivity.class);
                intent.putExtra(Params.POSITION, position);
                intent.putExtra(Params.PAGE_UUID, pageData.getUUID());
                mContext.startActivity(intent);
            }
        });
    }

    private void handleLongClick() {
        setOnItemLongClickListener(new OnItemLongClickListener() {
            @Override
            public void onItemLongClick(View v, int position, int viewType) {
                LettersBean letter = allItems.get(position);
                View popView = View.inflate(mContext, R.layout.pop_window_2, null);

                QMUIPopup mNormalPopup = QMUIPopups.popup(mContext)
                        .preferredDirection(QMUIPopup.DIRECTION_BOTTOM)
                        .view(popView)
                        .dimAmount(0.5f)
                        .edgeProtection(QMUIDisplayHelper.dp2px(mContext, 20))
                        .offsetX(QMUIDisplayHelper.dp2px(mContext, 20))
                        .offsetYIfBottom(QMUIDisplayHelper.dp2px(mContext, 5))
                        .shadow(true)
                        .arrow(true)
                        .bgColor(mContext.getResources().getColor(R.color.fragment_center))
                        .animStyle(QMUIPopup.ANIM_GROW_FROM_RIGHT)
                        .onDismiss(new PopupWindow.OnDismissListener() {
                            @Override
                            public void onDismiss() {
                            }
                        })
                        .show(v);

                popView.findViewById(R.id.mute_setting).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        MuteDialog muteDialog = MuteDialog.newInstance(letter);
                        muteDialog.show(((FragmentActivity) mContext).getSupportFragmentManager(), "MuteDialog");
                        mNormalPopup.dismiss();
                    }
                });
                popView.findViewById(R.id.show_comment).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(mContext, TemplateActivity.class);
                        intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "相关评论");
                        intent.putExtra(Params.LETTER_ID, letter.getId());
                        intent.putExtra(Params.LETTER_TITLE, letter.getTitle());
                        mContext.startActivity(intent);
                        mNormalPopup.dismiss();
                    }
                });
            }
        });
    }

    private boolean showRelated = false;

    public boolean isShowRelated() {
        return showRelated;
    }

    public IAdapter setShowRelated(boolean showRelated) {
        this.showRelated = showRelated;
        return this;
    }
}

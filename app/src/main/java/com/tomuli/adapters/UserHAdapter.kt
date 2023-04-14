package com.tomuli.adapters

import android.content.Context
import android.view.View

import com.bumptech.glide.Glide
import com.tomuli.R
import com.tomuli.databinding.RecyUserPreviewHorizontalBinding
import com.tomuli.models.UserPreviewsBean
import com.tomuli.utils.GlideUtil

class UserHAdapter(targetList: MutableList<UserPreviewsBean>, context: Context) :
    BaseAdapter<UserPreviewsBean, RecyUserPreviewHorizontalBinding>(targetList, context) {

    override fun initLayout() {
        mLayoutID = R.layout.recy_user_preview_horizontal
    }

    override fun bindData(
        target: UserPreviewsBean,
        bindView: ViewHolder<RecyUserPreviewHorizontalBinding>,
        position: Int
    ) {
        bindView.baseBind.userName.text = allItems[position].user.name
        Glide.with(mContext)
            .load(GlideUtil.getUrl(allItems[position].user.profile_image_urls.medium))
            .placeholder(R.color.light_bg)
            .error(R.drawable.no_profile)
            .into(bindView.baseBind.userHead)
        if (mOnItemClickListener != null) {
            bindView.itemView.setOnClickListener { v: View? ->
                mOnItemClickListener.onItemClick(v, position, 0)
            }
        }
    }
}

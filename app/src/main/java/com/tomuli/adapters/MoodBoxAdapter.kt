package com.tomuli.adapters

import android.content.Context
import com.bumptech.glide.Glide
import com.tomuli.R
import com.tomuli.databinding.RecyArticalHorizonBinding
import com.tomuli.models.SpotlightFollowsBean
import com.tomuli.utils.Common
import com.tomuli.utils.GlideUtil
import android.view.View as View1

class MoodBoxAdapter(targetList: MutableList<SpotlightFollowsBean>, context: Context) :
    BaseAdapter<SpotlightFollowsBean, RecyArticalHorizonBinding>(targetList, context) {

    override fun initLayout() {
        mLayoutID = R.layout.recy_artical_horizon
    }

    override fun bindData(
        target: SpotlightFollowsBean,
        bindView: ViewHolder<RecyArticalHorizonBinding>,
        position: Int
    ) {
        Common.showLog("bindDate执行")
        Common.showLog( allItems[position].title)
        bindView.baseBind.title.text = allItems[position].title
        Glide.with(mContext)
            .load(GlideUtil.getUrl(allItems[position].thumbnail))
            .into(bindView.baseBind.letterImage)
        if (mOnItemClickListener != null) {
            bindView.itemView.setOnClickListener { v: View1? ->
                mOnItemClickListener.onItemClick(v, position, 0)
            }
        }
    }
}

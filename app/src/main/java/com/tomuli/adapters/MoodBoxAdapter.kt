package com.tomuli.adapters

import android.content.Context
import com.bumptech.glide.Glide
import com.tomuli.R
import com.tomuli.databinding.RecyArticalHorizonBinding
import com.tomuli.models.SpotlightArticlesBean
import com.tomuli.utils.GlideUtil
import android.view.View as View1

class MoodBoxAdapter(targetList: MutableList<SpotlightArticlesBean>, context: Context) :
    BaseAdapter<SpotlightArticlesBean, RecyArticalHorizonBinding>(targetList, context) {

    override fun initLayout() {
        mLayoutID = R.layout.recy_artical_horizon
    }

    override fun bindData(
        target: SpotlightArticlesBean,
        bindView: ViewHolder<RecyArticalHorizonBinding>,
        position: Int
    ) {
        bindView.baseBind.title.text = allItems[position].title
        Glide.with(mContext)
            .load(GlideUtil.getUrl(allItems[position].thumbnail))
            .into(bindView.baseBind.illustImage)
        if (mOnItemClickListener != null) {
            bindView.itemView.setOnClickListener { v: View1? ->
                mOnItemClickListener.onItemClick(v, position, 0)
            }
        }
    }
}

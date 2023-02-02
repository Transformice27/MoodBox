package com.tomuli.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.tomuli.R;
import com.tomuli.databinding.RecyRecmdHeaderBinding;
import com.tomuli.models.LettersBean;

import java.util.List;

public class IAdapterWithHeadView extends IAdapter {

    private LetterHeader mLetterHeader = null;
    private String type = "";

    public IAdapterWithHeadView(List<LettersBean> targetList, Context context, String type) {
        super(targetList, context);
        this.type = type;
    }

    @Override
    public int headerSize() {
        return 1;
    }

    @Override
    public ViewHolder<RecyRecmdHeaderBinding> getHeader(ViewGroup parent) {
        mLetterHeader = new LetterHeader(
                DataBindingUtil.inflate(
                        LayoutInflater.from(mContext),
                        R.layout.recy_recmd_header,
                        null,
                        false
                ), type
        );
        mLetterHeader.initView(mContext);
        return mLetterHeader;
    }

    public void setHeadData(List<LettersBean> LettersBeans) {
        if (mLetterHeader != null) {
            mLetterHeader.show(mContext, LettersBeans);
        }
    }

    @Override
    public void onViewAttachedToWindow(@NonNull RecyclerView.ViewHolder holder) {
        ViewGroup.LayoutParams lp = holder.itemView.getLayoutParams();
        if (lp instanceof StaggeredGridLayoutManager.LayoutParams
                && holder.getLayoutPosition() == 0) {
            StaggeredGridLayoutManager.LayoutParams p = (StaggeredGridLayoutManager.LayoutParams) lp;
            p.setFullSpan(true);
        }
    }
}

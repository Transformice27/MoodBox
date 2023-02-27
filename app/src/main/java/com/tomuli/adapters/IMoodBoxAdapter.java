package com.tomuli.adapters;

import android.content.Context;

import androidx.annotation.Nullable;

import com.tomuli.R;
import com.tomuli.databinding.RecySingleLineTextNewBinding;
import com.tomuli.models.IMoodBoxBean;

import java.util.List;

public class IMoodBoxAdapter extends BaseAdapter<IMoodBoxBean, RecySingleLineTextNewBinding>{

    public IMoodBoxAdapter(@Nullable List<IMoodBoxBean> targetList, Context context) {
        super(targetList, context);
    }

    @Override
    public void initLayout() {
        mLayoutID = R.layout.recy_single_line_text_new;
    }

    @Override
    public void bindData(IMoodBoxBean target, ViewHolder<RecySingleLineTextNewBinding> bindView, int position) {
        bindView.baseBind.tagTitle.setText(target.getContent());
    }
}

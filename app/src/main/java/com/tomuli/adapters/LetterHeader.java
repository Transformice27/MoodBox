package com.tomuli.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.tomuli.activities.RankActivity;
import com.tomuli.activities.VActivity;
import com.tomuli.core.Container;
import com.tomuli.core.PageData;
import com.tomuli.databinding.RecyRecmdHeaderBinding;
import com.tomuli.models.LettersBean;
import com.tomuli.utils.DensityUtil;
import com.tomuli.utils.Params;
import com.tomuli.view.LinearItemHorizontalDecoration;

import java.util.List;


public class LetterHeader extends ViewHolder<RecyRecmdHeaderBinding> {

    private String type = "";

    public LetterHeader(RecyRecmdHeaderBinding bindView, String type) {
        super(bindView);
        this.type = type;
    }

    public void show(Context context, List<LettersBean> LettersBeans) {
        baseBind.topRela.setVisibility(View.VISIBLE);
        Animation animation = new AlphaAnimation(0.0f, 1.0f);
        animation.setDuration(800L);
        baseBind.topRela.startAnimation(animation);
        RAdapter adapter = new RAdapter(LettersBeans, context);
        adapter.setOnItemClickListener((v, position, viewType) -> {
            final PageData pageData = new PageData(LettersBeans);
            Container.get().addPageToMap(pageData);

            Intent intent = new Intent(context, VActivity.class);
            intent.putExtra(Params.POSITION, position);
            intent.putExtra(Params.PAGE_UUID, pageData.getUUID());
            context.startActivity(intent);
        });
        baseBind.ranking.setAdapter(adapter);
    }

    public void initView(Context context) {
        baseBind.topRela.setVisibility(View.GONE);
        baseBind.seeMore.setOnClickListener(v -> {
            Intent intent = new Intent(context, RankActivity.class);
            intent.putExtra("dataType", type);
            context.startActivity(intent);
        });
        baseBind.ranking.addItemDecoration(new LinearItemHorizontalDecoration(DensityUtil.dp2px(8.0f)));
        LinearLayoutManager manager = new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false);
        baseBind.ranking.setLayoutManager(manager);
        baseBind.ranking.setHasFixedSize(true);
    }
}

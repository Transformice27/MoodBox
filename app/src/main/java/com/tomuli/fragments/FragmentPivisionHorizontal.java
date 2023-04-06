package com.tomuli.fragments;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;

import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.tomuli.R;
import com.tomuli.activities.TemplateActivity;
import com.tomuli.adapters.BaseAdapter;
import com.tomuli.adapters.MoodBoxAdapter;
import com.tomuli.core.BaseRepo;
import com.tomuli.databinding.FragmentPivisionHorizontalBinding;
import com.tomuli.databinding.RecyArticalHorizonBinding;
import com.tomuli.interfaces.OnItemClickListener;
import com.tomuli.model.ListFollows;
import com.tomuli.models.SpotlightFollowsBean;
import com.tomuli.repo.MoodBoxRepo;
import com.tomuli.utils.Common;
import com.tomuli.utils.DensityUtil;
import com.tomuli.utils.Params;
import com.tomuli.view.LinearItemHorizontalDecoration;

import java.util.List;

import jp.wasabeef.recyclerview.animators.BaseItemAnimator;
import jp.wasabeef.recyclerview.animators.FadeInLeftAnimator;

public class FragmentPivisionHorizontal extends NetListFragment<FragmentPivisionHorizontalBinding,
        ListFollows, SpotlightFollowsBean> {

    @Override
    public BaseAdapter<SpotlightFollowsBean, RecyArticalHorizonBinding> adapter() {
        return new MoodBoxAdapter(allItems, mContext).setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(View v, int position, int viewType) {
                Intent intent = new Intent(mContext, TemplateActivity.class);
                intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "网页链接");
//                intent.putExtra(Params.URL, allItems.get(position).getFollow_url());
                intent.putExtra(Params.TITLE, getString(R.string.pixiv_special));
                intent.putExtra(Params.PREFER_PRESERVE, true);
                startActivity(intent);
            }
        });
    }

    @Override
    public void initLayout() {
        mLayoutID = R.layout.fragment_pivision_horizontal;
    }

    @Override
    public BaseRepo repository() {
        return new MoodBoxRepo("all", true);
    }

    @Override
    public void initRecyclerView() {
        baseBind.recyclerView.addItemDecoration(new LinearItemHorizontalDecoration(DensityUtil.dp2px(12.0f)));
        LinearLayoutManager manager = new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false);
        baseBind.recyclerView.setLayoutManager(manager);
        baseBind.recyclerView.setHasFixedSize(true);
        ViewGroup.LayoutParams layoutParams = baseBind.recyclerView.getLayoutParams();
        layoutParams.width = MATCH_PARENT;
        layoutParams.height =
                mContext.getResources().getDimensionPixelSize(R.dimen.article_horizontal_height) +
                mContext.getResources().getDimensionPixelSize(R.dimen.twenty_four_dp);
        baseBind.recyclerView.setLayoutParams(layoutParams);
    }

    @Override
    public void initView() {
        super.initView();
        baseBind.seeMore.setOnClickListener(v -> {
            Intent intent = new Intent(mContext, TemplateActivity.class);
            intent.putExtra("hideStatusBar", false);
            intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "特辑");
            startActivity(intent);
        });
    }

    @Override
    public BaseItemAnimator animation() {
        FadeInLeftAnimator landingAnimator = new FadeInLeftAnimator();
        landingAnimator.setAddDuration(animateDuration);
        landingAnimator.setRemoveDuration(animateDuration);
        landingAnimator.setMoveDuration(animateDuration);
        landingAnimator.setChangeDuration(animateDuration);
        return landingAnimator;
    }

    @Override
    public void onFirstLoaded(List<SpotlightFollowsBean> SpotlightFollowsBeans) {
        mRefreshLayout.setEnableRefresh(true);
        mRefreshLayout.setEnableLoadMore(false);
    }

    @Override
    public void showDataBase() {
        baseBind.refreshLayout.finishRefresh(true);
        emptyRela.setVisibility(View.VISIBLE);
    }
}

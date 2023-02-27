package com.tomuli.activities;

import android.view.View;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.tomuli.R;
import com.tomuli.databinding.ActivityImageDetailBinding;
import com.tomuli.fragments.FragmentImageDetail;
import com.tomuli.fragments.FragmentLocalImageDetail;
import com.tomuli.helper.PageTransformerHelper;
import com.tomuli.models.LettersBean;
import com.tomuli.utils.Common;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


/**
 * 图片二级详情
 */
public class ImageDetailActivity extends BaseActivity<ActivityImageDetailBinding> {

    private LettersBean mLettersBean;
    private List<String> localLetter = new ArrayList<>();
    private TextView currentPage, downloadSingle, currentSize;
    private int index;

    @Override
    protected int initLayout() {
        refreshSystemUiVisibility();
        return R.layout.activity_image_detail;
    }

    @Override
    protected void initView() {
        String dataType = getIntent().getStringExtra("dataType");
        baseBind.viewPager.setPageTransformer(true, (ViewPager.PageTransformer) PageTransformerHelper.getCurrentTransformer());
        if ("二级详情".equals(dataType)) {
            currentSize = findViewById(R.id.current_size);
            currentPage = findViewById(R.id.current_page);
            downloadSingle = findViewById(R.id.download_this_one);
            mLettersBean = (LettersBean) getIntent().getSerializableExtra("illust");
            index = getIntent().getIntExtra("index", 0);
            if (mLettersBean == null) {
                return;
            }
            baseBind.viewPager.setAdapter(new FragmentPagerAdapter(getSupportFragmentManager()) {
                @Override
                public Fragment getItem(int i) {
                    return FragmentImageDetail.newInstance(mLettersBean, i);
                }

                @Override
                public int getCount() {
                    return mLettersBean.getPage_count();
                }
            });
            baseBind.viewPager.setCurrentItem(index);
//            checkDownload(index);
            downloadSingle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    /*IllustDownload.downloadIllustCertainPage(mLettersBean, baseBind.viewPager.getCurrentItem(), (BaseActivity<?>) mContext);
                    if (Shaft.sSettings.isAutoPostLikeWhenDownload() && !mLettersBean.isIs_bookmarked()) {
                        PixivOperate.postLikeDefaultStarType(mLettersBean);
                    }*/
                    Common.showToast(R.string.string_close_1);
                }
            });
            baseBind.viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
                @Override
                public void onPageScrolled(int i, float v, int i1) {

                }

                @Override
                public void onPageSelected(int i) {
//                    checkDownload(i);
                    currentPage.setText(String.format(Locale.getDefault(), "第 %d/%d P", i + 1, mLettersBean.getPage_count()));
                }

                @Override
                public void onPageScrollStateChanged(int i) {

                }
            });
            if(mLettersBean.getPage_count() == 1){
                currentPage.setVisibility(View.INVISIBLE);
            }else{
                currentPage.setText(String.format(Locale.getDefault(), "第 %d/%d P", index + 1, mLettersBean.getPage_count()));
            }

        } else if ("下载详情".equals(dataType)) {
            currentPage = findViewById(R.id.current_page);
            downloadSingle = findViewById(R.id.download_this_one);
            localLetter = (List<String>) getIntent().getSerializableExtra("illust");
            index = getIntent().getIntExtra("index", 0);

            baseBind.viewPager.setAdapter(new FragmentPagerAdapter(getSupportFragmentManager()) {
                @Override
                public Fragment getItem(int i) {
                    return FragmentLocalImageDetail.newInstance(localLetter.get(i));
                }

                @Override
                public int getCount() {
                    return localLetter.size();
                }
            });
            currentPage.setVisibility(View.INVISIBLE);
            baseBind.viewPager.setCurrentItem(index);
            baseBind.viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
                @Override
                public void onPageScrolled(int i, float v, int i1) {

                }

                @Override
                public void onPageSelected(int i) {
                    try {
                        downloadSingle.setText(String.format("%s%s", getString(R.string.file_path),
                                URLDecoder.decode(localLetter.get(i), "utf-8")));
                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }
                }

                @Override
                public void onPageScrollStateChanged(int i) {

                }
            });
            try {
                downloadSingle.setText(String.format("%s%s", getString(R.string.file_path),
                        URLDecoder.decode(localLetter.get(index), "utf-8")));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        }
    }

    /*private void checkDownload(int i) {
        downloadSingle.setVisibility(Common.isIllustDownloaded(mLettersBean, i) ? View.INVISIBLE : View.VISIBLE);
    }*/

    @Override
    protected void initData() {
        postponeEnterTransition();
    }

    @Override
    public void onBackPressed() {
        if (index == baseBind.viewPager.getCurrentItem()) {
            super.onBackPressed();
        } else {
            mActivity.finish();
        }
    }

    @Override
    public boolean hideStatusBar() {
        return true;
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            refreshSystemUiVisibility();
        }
    }

    private void refreshSystemUiVisibility() {
        final int includeFlag = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN;
        int excludeFlag = 0;
        if (Shaft.sSettings.isIllustDetailShowNavbar()) {
            excludeFlag = excludeFlag
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        }
        final int flag = getWindow().getDecorView().getSystemUiVisibility();
        getWindow().getDecorView().setSystemUiVisibility(flag | includeFlag & ~excludeFlag);
    }
}

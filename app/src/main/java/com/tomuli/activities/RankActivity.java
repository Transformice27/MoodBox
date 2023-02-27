package com.tomuli.activities;

import android.content.Intent;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.ToxicBakery.viewpager.transforms.DrawerTransformer;
import com.tomuli.R;
import com.tomuli.databinding.ActivityMultiViewPagerBinding;
import com.tomuli.fragments.FragmentRankLetter;
import com.tomuli.utils.Common;
import com.tomuli.utils.MyOnTabSelectedListener;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;

import java.util.Calendar;

public class RankActivity extends BaseActivity<ActivityMultiViewPagerBinding> implements
        DatePickerDialog.OnDateSetListener {

    private String dataType = "";
    private String queryDate = "";

    @Override
    protected int initLayout() {
        return R.layout.activity_multi_view_pager;
    }

    @Override
    protected void initView() {
        setSupportActionBar(baseBind.toolbar);
        baseBind.toolbar.setNavigationOnClickListener(v -> finish());
        baseBind.toolbarTitle.setText("排行榜");
        dataType = getIntent().getStringExtra("dataType");
        queryDate = getIntent().getStringExtra("date");
        baseBind.viewPager.setPageTransformer(true, (ViewPager.PageTransformer) new DrawerTransformer());

        final String[] CHINESE_TITLES = new String[]{
                mContext.getString(R.string.daily_rank),
                mContext.getString(R.string.weekly_rank),
                mContext.getString(R.string.monthly_rank),
        };

        final String[] CHINESE_TITLES_MANGA = new String[]{
                getString(R.string.string_124),
                getString(R.string.string_125),
                getString(R.string.string_126),
        };
        final String[] CHINESE_TITLES_NOVEL = new String[]{
                getString(R.string.string_129),
                getString(R.string.string_130),
        };

        final String[] titles = getTitles(CHINESE_TITLES, CHINESE_TITLES_MANGA, CHINESE_TITLES_NOVEL);
        final Fragment[] mFragments = getFragments(CHINESE_TITLES, CHINESE_TITLES_MANGA, CHINESE_TITLES_NOVEL);

        baseBind.viewPager.setAdapter(new FragmentPagerAdapter(getSupportFragmentManager()) {
            @Override
            public Fragment getItem(int i) {
                return mFragments[i];
            }

            @Override
            public int getCount() {
                return titles.length;
            }

            @Nullable
            @Override
            public CharSequence getPageTitle(int position) {
                return titles[position];
            }
        });
        baseBind.tabLayout.setupWithViewPager(baseBind.viewPager);
        MyOnTabSelectedListener listener = new MyOnTabSelectedListener(mFragments);
        baseBind.tabLayout.addOnTabSelectedListener(listener);
        //如果指定了跳转到某一个排行，就显示该页排行
        if (getIntent().getIntExtra("index", 0) >= 0) {
            baseBind.viewPager.setCurrentItem(getIntent().getIntExtra("index", 0));
        }
    }

    private String[] getTitles(String[] CHINESE_TITLES, String[] CHINESE_TITLES_MANGA, String[] CHINESE_TITLES_NOVEL) {
        if ("信封".equals(dataType)) {
            return CHINESE_TITLES;
        } else if ("漫画".equals(dataType)) {
            return CHINESE_TITLES_MANGA;
        } else if ("小说".equals(dataType)) {
            return CHINESE_TITLES_NOVEL;
        }
        return new String[0];
    }

    private Fragment[] getFragments(String[] CHINESE_TITLES, String[] CHINESE_TITLES_MANGA, String[] CHINESE_TITLES_NOVEL) {
        final Fragment[] mFragments;
        if("信封".equals(dataType)){
            mFragments = new Fragment[CHINESE_TITLES.length];
            for (int i = 0; i < CHINESE_TITLES.length; i++) {
                mFragments[i] = FragmentRankLetter.newInstance(i, queryDate, false);
            }
        } /*else if ("漫画".equals(dataType)) {
            mFragments = new Fragment[CHINESE_TITLES_MANGA.length];
            for (int i = 0; i < CHINESE_TITLES_MANGA.length; i++) {
                mFragments[i] = CHINESE_TITLES.newInstance(i, queryDate, true);
            }
        } else if ("小说".equals(dataType)) {
            mFragments = new Fragment[CHINESE_TITLES_NOVEL.length];
            for (int i = 0; i < CHINESE_TITLES_NOVEL.length; i++) {
                mFragments[i] = FragmentRankNovel.newInstance(i, queryDate);
            }
        }*/ else {
            mFragments = new Fragment[0];
        }
        return mFragments;
    }

    @Override
    protected void initData() {
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.select_date, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_select_date) {
            DatePickerDialog dpd;
            Calendar now = Calendar.getInstance();
            now.add(Calendar.DAY_OF_MONTH, -1);
            if (!TextUtils.isEmpty(queryDate) && queryDate.contains("-")) {
                String[] t = queryDate.split("-");
                dpd = DatePickerDialog.newInstance(
                        RankActivity.this,
                        Integer.parseInt(t[0]), // Initial year selection
                        Integer.parseInt(t[1]) - 1, // Initial month selection
                        Integer.parseInt(t[2]) // Initial day selection
                );
            } else {
                dpd = DatePickerDialog.newInstance(
                        RankActivity.this,
                        now.get(Calendar.YEAR), // Initial year selection
                        now.get(Calendar.MONTH), // Initial month selection
                        now.get(Calendar.DAY_OF_MONTH) // Initial day selection
                );
            }
            Calendar start = Calendar.getInstance();
            start.set(2008, 0, 1);
            dpd.setMinDate(start);
            dpd.setMaxDate(now);
            dpd.setAccentColor(Common.resolveThemeAttribute(mContext, androidx.appcompat.R.attr.colorPrimary));
//            dpd.setThemeDark(mContext.getResources().getBoolean(R.bool.is_night_mode));
            dpd.show(getSupportFragmentManager(), "DatePickerDialog");
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {
        String date = year + "-" + (monthOfYear + 1) + "-" + dayOfMonth;
        Common.showLog(date);
        Intent intent = new Intent(mContext, RankActivity.class);
        intent.putExtra("date", date);
        intent.putExtra("dataType", dataType);
        intent.putExtra("index", baseBind.viewPager.getCurrentItem());
        startActivity(intent);
        finish();
    }

    @Override
    public boolean hideStatusBar() {
        return false;
    }
}

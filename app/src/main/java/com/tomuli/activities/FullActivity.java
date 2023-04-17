package com.tomuli.activities;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.haibin.calendarview.Calendar;
import com.haibin.calendarview.CalendarView;
import com.tomuli.R;
import com.tomuli.http.NullCtrl;
import com.tomuli.http.Retro;
import com.tomuli.models.TomuliJSONRresponse;
import com.tomuli.utils.Common;

import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.internal.schedulers.SingleScheduler;
import io.reactivex.schedulers.Schedulers;

/**
 * 全屏日历,因为月份大小不同的关系，需要 app:month_view_show_mode="mode_all"，
 * 一般地，既然使用全屏日历，那也不必要
 * Created by huanghaibin on 2019/3/7.
 */

public class FullActivity extends BaseActivity implements
        CalendarView.OnCalendarSelectListener,
        CalendarView.OnYearChangeListener,
        View.OnClickListener {

    TextView mTextMonthDay;

    TextView mTextYear;

    TextView mTextLunar;

    TextView mTextCurrentDay;

    private int mYear;

    CalendarView mCalendarView;

    public static void show(Context context) {
        context.startActivity(new Intent(context, FullActivity.class));
    }

    @Override
    protected int initLayout() {
        return R.layout.activity_full;
    }

    @SuppressLint("SetTextI18n")
    @Override
    protected void initView() {

//        setStatusBarDarkMode();
        mTextMonthDay = findViewById(R.id.tv_month_day);
        mTextYear = findViewById(R.id.tv_year);
        mTextLunar = findViewById(R.id.tv_lunar);
        mTextCurrentDay = findViewById(R.id.tv_current_day);
        mCalendarView = findViewById(R.id.calendarView);
        mTextMonthDay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCalendarView.showYearSelectLayout(mYear);
                mTextLunar.setVisibility(View.GONE);
                mTextYear.setVisibility(View.GONE);
                mTextMonthDay.setText(String.valueOf(mYear));
            }
        });
        findViewById(R.id.fl_current).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCalendarView.scrollToCurrent();
            }
        });

        mCalendarView.setOnCalendarSelectListener(this);
        mCalendarView.setOnYearChangeListener(this);
        mTextYear.setText(String.valueOf(mCalendarView.getCurYear()));
        mYear = mCalendarView.getCurYear();
        mTextMonthDay.setText(mCalendarView.getCurMonth() + "月" + mCalendarView.getCurDay() + "日");
        mTextLunar.setText("今日");
        mTextCurrentDay.setText(String.valueOf(mCalendarView.getCurDay()));
    }

    @Override
    protected void initData() {
        int year = mCalendarView.getCurYear();
        int month = mCalendarView.getCurMonth();

        Retro.getAppApi().getDailySignInfo(Shaft.sUserModel.getAccess_token(), Shaft.sUserModel.getUserId(), year, month)
                .subscribeOn(Schedulers.newThread())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new NullCtrl<TomuliJSONRresponse>() {
                    @Override
                    public void success(TomuliJSONRresponse tomuliJSONRresponse) {
                        Map<String, Calendar> map = new HashMap<>();
                        if (tomuliJSONRresponse.getStatus() == 200) {
                            List<Map<String, String>> infos = (List<Map<String, String>>) tomuliJSONRresponse.getData();
                            for (Map<String, String> dataMap : infos) {
                                Iterator<String> iterator = dataMap.keySet().iterator();
                                while (iterator.hasNext()) {
                                    String sFace = iterator.next();
                                    Common.showLog("SfACCE:"+sFace);
                                    Integer face = Integer.valueOf(sFace);
                                    Integer day = Integer.valueOf(dataMap.get(sFace));
                                    map.put(getSchemeCalendar(year, month, day, caseResource(face), "假").toString(),
                                            getSchemeCalendar(year, month, day, caseResource(face), "假"));
                                }
                            }
                            //此方法在巨大的数据量上不影响遍历性能，推荐使用
                            mCalendarView.setSchemeDate(map);
                        } else {
                            Common.showToast(tomuliJSONRresponse.getMsg());
                        }
                    }
                });
    }

    private int caseResource(int moodCode) {
        switch(moodCode) {
            case 0 :
                return R.mipmap.ic_happy;
            case 1 :
                return R.mipmap.ic_sad;
            case 2 :
                return R.mipmap.ic_noface;
            case 3 :
                return R.mipmap.ic_mengb;
            case 4 :
                return R.mipmap.ic_angry;
            case 5 :
                return R.mipmap.ic_dizziness;
            default: return R.mipmap.ic_happy;
        }
    }

//    private Calendar getSchemeCalendar(int year, int month, int day, int color, String text) {
//        Calendar calendar = new Calendar();
//        calendar.setYear(year);
//        calendar.setMonth(month);
//        calendar.setDay(day);
//        calendar.setSchemeColor(color);//如果单独标记颜色、则会使用这个颜色
//        calendar.setScheme(text);
//        calendar.addScheme(color, "假");
//        calendar.addScheme(day%2 == 0 ? 0xFF00CD00 : 0xFFD15FEE, "节");
//        calendar.addScheme(day%2 == 0 ? 0xFF660000 : 0xFF4169E1, "记");
//        return calendar;
//    }

    private Calendar getSchemeCalendar(int year, int month, int day, int drawble, String text) {
        Calendar calendar = new Calendar();
        calendar.setYear(year);
        calendar.setMonth(month);
        calendar.setDay(day);
        calendar.setSchemeColor(drawble);//如果单独标记颜色、则会使用这个颜色
        calendar.setScheme(text);
        calendar.addScheme(drawble, "假");
//        calendar.addScheme(day%2 == 0 ? 0xFF00CD00 : 0xFFD15FEE, "节");
//        calendar.addScheme(day%2 == 0 ? 0xFF660000 : 0xFF4169E1, "记");
        return calendar;
    }

    @Override
    public void onClick(View v) {
/*        switch (v.getId()) {
            case R.id.ll_flyme:
                CustomActivity.show(this);
                break;
            case R.id.ll_simple:
                SimpleActivity.show(this);
                break;
            case R.id.ll_colorful:
                ColorfulActivity.show(this);
                break;
            case R.id.ll_index:
                IndexActivity.show(this);
                break;
        }*/
    }

    @Override
    public void onCalendarOutOfRange(Calendar calendar) {

    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onCalendarSelect(Calendar calendar, boolean isClick) {
        mTextLunar.setVisibility(View.VISIBLE);
        mTextYear.setVisibility(View.VISIBLE);
        mTextMonthDay.setText(calendar.getMonth() + "月" + calendar.getDay() + "日");
        mTextYear.setText(String.valueOf(calendar.getYear()));
        mTextLunar.setText(calendar.getLunar());
        mYear = calendar.getYear();

        Log.e("onDateSelected", "  -- " + calendar.getYear() +
                "  --  " + calendar.getMonth() +
                "  -- " + calendar.getDay() +
                "  --  " + isClick + "  --   " + calendar.getScheme());
    }

    @Override
    public void onYearChange(int year) {
        mTextMonthDay.setText(String.valueOf(year));
    }
}

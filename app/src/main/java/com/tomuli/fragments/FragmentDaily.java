package com.tomuli.fragments;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.graphics.Typeface;
import android.media.Image;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageButton;
import android.widget.RelativeLayout;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.MultiTransformation;
import com.bumptech.glide.request.RequestOptions;
import com.tomuli.R;
import com.tomuli.activities.Shaft;
import com.tomuli.adapters.ListdDateAdapter;
import com.tomuli.databinding.FragmentDailyBinding;
import com.tomuli.http.NullCtrl;
import com.tomuli.http.Retro;
import com.tomuli.model.UserDailyInfo;
import com.tomuli.models.TomuliJSONRresponse;
import com.tomuli.utils.Common;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;

import cn.hutool.core.date.ChineseDate;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import jp.wasabeef.glide.transformations.BlurTransformation;

public class FragmentDaily extends BaseFragment<FragmentDailyBinding> {
    @Override
    protected void initLayout() {
        mLayoutID = R.layout.fragment_daily;
    }

    @Override
    protected void initView() throws ExecutionException, InterruptedException {

        // 设置横向日期
        LinearLayoutManager layoutManager = new LinearLayoutManager(mContext) {
            @Override
            public boolean canScrollHorizontally() {
                return false;
            }
        };
        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        List<Integer> days = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        Date today = new Date();
        cal.setTime(today);
        String ym = cal.get(Calendar.YEAR) + "年" + cal.get(Calendar.MONTH) + "月";
        Common.showLog(today.toString());
        baseBind.dateNumber.setText(cal.get(Calendar.DATE) + "");
        int w = cal.get(Calendar.DAY_OF_WEEK) - 1;
        cal.add(Calendar.DAY_OF_MONTH,-w);
        for (int i = 0 ; i < 7; i++) {
            days.add(cal.get(Calendar.DATE));
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        // 设置背景毛玻璃效果
        ListdDateAdapter listdDateAdapter = new ListdDateAdapter(days, w);
        baseBind.dateList.setAdapter(listdDateAdapter);
        baseBind.dateList.setLayoutManager(layoutManager);
        MultiTransformation mation4 = new MultiTransformation(new BlurTransformation(90));
        Glide.with(mContext)
                .load(R.drawable.as)
                .apply(RequestOptions.bitmapTransform(mation4))
                .into(baseBind.backgroundImg);
        ChineseDate chineseDate = new ChineseDate(today);

        String ganzhi = chineseDate.getCyclicalYMD();
        String lunarClendar = "农历" + chineseDate.getChineseMonth() + chineseDate.getChineseDay();

        baseBind.lunarText.setText(ym + "\n" + ganzhi + "\n" + lunarClendar);
        baseBind.moodSelect.setOnClickListener(new View.OnClickListener() {

            private boolean activate;
            @Override
            public void onClick(View view) {
                if (activate == true) {
                    return ;
                }
                activate = true;
                ImageButton[] imageButtons = new ImageButton[6];
                String[] moods = {"  难过", "  懵逼", "  大笑", "  冷酷", "  害怕", "  很累"};
                int[] drawables = {R.drawable.ic_crying, R.drawable.ic_mengb, R.drawable.ic_laugh, R.drawable.ic_straight, R.drawable.ic_afraid, R.drawable.ic_tired};
                RelativeLayout.LayoutParams paramsImage = new RelativeLayout.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT);
                paramsImage.setMargins(0,480,0,0);
                baseBind.moodContainer.setVisibility(View.VISIBLE);
                paramsImage.addRule(RelativeLayout.ALIGN_PARENT_LEFT);

                for (int i = 0; i < 6; i++ ) {
                    imageButtons[i] = new ImageButton(mContext);
                    imageButtons[i].setImageResource(drawables[i]);
/*                    Animation translationAnimation=new RotateAnimation(0,x*i,x*i,y*i);
                    translationAnimation.setDuration(1000);//设置持续时间
                    imageViews[i].setLayoutParams(paramsImage);
                    baseBind.frameMoodSelect.addView(imageViews[i]);
                    imageViews[i].startAnimation(translationAnimation);//按钮播放平移动画*/
                    imageButtons[i].setLayoutParams(paramsImage);
                    imageButtons[i].setElevation(10);
                    int s = i;
                    imageButtons[i].setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            baseBind.moodSelect.setText(moods[s]);
                            baseBind.moodSelectIcon.setImageResource(drawables[s]);
//                            baseBind.moodContainer.setVisibility(View.GONE);
                            setBackTranslation(imageButtons);
                            activate = false;
                        }
                    });
                    baseBind.moodContainer.addView(imageButtons[i]);
                    baseBind.moodContainer.bringChildToFront(imageButtons[i]);
                    setTranslation(imageButtons[i], 180 / 6 * (i - 0));
                }
            }
        });
        baseBind.nextStep.setOnClickListener(new View.OnClickListener() {
            private boolean next;
            private String date;
            @Override
            public void onClick(View view) {
                if (next) {
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
                    date = simpleDateFormat.format(today);
                    UserDailyInfo userDailyInfo = new UserDailyInfo(baseBind.dailyTitle.getText().toString(), date, getString(R.string.daily_mood), baseBind.moodSelect.getText().toString());
                    Retro.getAppApi().postDailyInfo(Shaft.sUserModel.getAccess_token(), userDailyInfo)
                            .subscribeOn(Schedulers.newThread())
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribe(new NullCtrl<TomuliJSONRresponse>() {
                                @Override
                                public void success(TomuliJSONRresponse tomuliJSONRresponse) {
                                    if (tomuliJSONRresponse.getStatus() == 200) {
                                        Common.showToast("已经抛出去啦~");
                                        mActivity.finish();
                                    } else {
                                        Common.showToast(tomuliJSONRresponse.getMsg());
                                    }
                                }
                            });
                    next = false;
                }
                Typeface typeface = Typeface.createFromAsset(mContext.getAssets(), "fonts/dragon.ttf");
                baseBind.dateList.setVisibility(View.GONE);
                baseBind.dailyTitle.setTypeface(typeface);
                baseBind.dailyTitle.setText("但凭心意");
                baseBind.dailyTitle.setVisibility(View.VISIBLE);
                baseBind.nextStepText.setText("完成");
                next = true;
            }
        });
    }

    public void setTranslation(View view, int angle) {
//        Common.showLog("angle:" + angle);

        int x = (int) (350 * Math.sin(Math.toRadians(angle)));
        if (angle == 0) {
            x = 50;
        }
        int y = (int) (200 * Math.cos(Math.toRadians(angle)));
//        if (x == 0) {
//            x = -20;
//        }
        Log.d("ICE", "angle" + angle + "y:" + y + "x:" + x);
        ObjectAnimator tX = ObjectAnimator.ofFloat(view, "translationX", x);
        ObjectAnimator tY = ObjectAnimator.ofFloat(view, "translationY", y);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(view, "alpha", 1);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 0.8f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 0.8f);

        AnimatorSet set = new AnimatorSet();
        set.play(tX).with(tY).with(alpha);
        set.play(scaleX).with(scaleY).with(tX);
        set.setDuration(400);
        set.setInterpolator(new AccelerateDecelerateInterpolator());
        set.start();
    }

    public void setBackTranslation(ImageButton[] imageButtons) {
        final int count = imageButtons.length;
        for (int i = 0; i < count; i++) {
            final View view = imageButtons[i];
            ObjectAnimator tX = ObjectAnimator.ofFloat(view, "translationX", 0);
            ObjectAnimator tY = ObjectAnimator.ofFloat(view, "translationY", 0);
            ObjectAnimator alpha = ObjectAnimator.ofFloat(view, "alpha", 0);//透明度 0为完全透明
            AnimatorSet set = new AnimatorSet(); //动画集合
            set.play(tX).with(tY).with(alpha);
            set.setDuration(400); //持续时间
            set.setInterpolator(new AccelerateDecelerateInterpolator());
            set.start();
            //动画完成后 设置为不可见
            final int finalI = i;
            set.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    view.setVisibility(View.INVISIBLE);
                }
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() != null && getActivity().getWindow() != null) {
            getActivity().getWindow().addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        }

        // Trigger the initial hide() shortly after the activity has been
        // created, to briefly hint to the user that UI controls
        // are available.
    }

    @Override
    public void onPause() {
        super.onPause();
        if (getActivity() != null && getActivity().getWindow() != null) {
            getActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);

            // Clear the systemUiVisibility flag
            getActivity().getWindow().getDecorView().setSystemUiVisibility(0);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}

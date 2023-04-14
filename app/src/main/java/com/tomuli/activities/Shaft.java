package com.tomuli.activities;

import static com.tomuli.utils.Local.LOCAL_DATA;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import com.hjq.toast.ToastUtils;
import com.billy.android.swipe.SmartSwipeBack;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.gson.Gson;
import com.netease.nimlib.sdk.SDKOptions;
import com.netease.nimlib.sdk.auth.LoginInfo;
import com.netease.nimlib.sdk.util.NIMUtil;
import com.netease.yunxin.kit.alog.ALog;
import com.netease.yunxin.kit.corekit.im.IMKitClient;
import com.netease.yunxin.kit.corekit.im.repo.SettingRepo;
import com.netease.yunxin.kit.corekit.im.utils.IMKitUtils;
import com.scwang.smart.refresh.layout.SmartRefreshLayout;
import com.scwang.smart.refresh.footer.ClassicsFooter;
import com.scwang.smart.refresh.header.ClassicsHeader;
import com.tencent.mmkv.MMKV;
import com.tomuli.R;
import com.tomuli.core.NimSDKOptionConfig;
import com.tomuli.feature.ToastStyle;
import com.tomuli.helper.ShortcutHelper;
import com.tomuli.helper.ThemeHelper;
import com.tomuli.models.UserModel;
import com.tomuli.notification.NetWorkStateReceiver;
import com.tomuli.push.PushMessageHandler;
import com.tomuli.utils.Common;
import com.tomuli.utils.Constant;
import com.tomuli.utils.DataUtils;
import com.tomuli.utils.DensityUtil;
import com.tomuli.utils.Local;
import com.tomuli.utils.Preferences;
import com.tomuli.utils.Settings;
import com.tomuli.viewmodel.AppLevelViewModel;

import java.util.ArrayList;
import java.util.List;

import me.jessyan.progressmanager.ProgressManager;
import okhttp3.OkHttpClient;

public class Shaft extends Application {

    public static UserModel sUserModel;
    public static Settings sSettings;
    public static Gson sGson;
    public static SharedPreferences sPreferences;
    protected NetWorkStateReceiver netWorkStateReceiver;
    private OkHttpClient mOkHttpClient;
    private static MMKV mmkv;
    public static AppLevelViewModel appViewModel;
    private static boolean coldStart = false;
    private static int foregroundActCount = 0;
    private static final String TAG = "IMApplication";

    /**
     * 状态栏高度，初始化
     */
    public static int statusHeight = 0, toolbarHeight = 0;
    /**
     * 全局context
     */
    @SuppressLint("StaticFieldLeak")
    private static Context sContext = null;

    static {
        SmartRefreshLayout.setDefaultRefreshHeaderCreator((context, layout) -> {
            return new ClassicsHeader(context);//.setTimeFormat(new DynamicTimeFormat("更新于 %s"));//指定为经典Header，默认是 贝塞尔雷达Header
        });

        SmartRefreshLayout.setDefaultRefreshFooterCreator((context, layout) ->
                new ClassicsFooter(context).setDrawableSize(20));
    }

    public static Context getContext() {
        return sContext;
    }

    @Override
    public void onCreate() {
        Common.showLog("Shaft初始化");
        super.onCreate();

        //初始化context
        sContext = this;
        sGson = new Gson();
        //0.0127254

        sPreferences = getSharedPreferences(LOCAL_DATA, Context.MODE_PRIVATE);
        MMKV.initialize(this);
        sUserModel = Local.getUser();
        sSettings = Local.getSettings();
        updateTheme();
        ThemeHelper.applyTheme(null, sSettings.getThemeType());
        this.mOkHttpClient = ProgressManager.getInstance().with(new OkHttpClient.Builder()).build();

        //计算状态栏高度并赋值
        statusHeight = 0;
        int resourceId = sContext.getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            statusHeight = sContext.getResources().getDimensionPixelSize(resourceId);
        }
        toolbarHeight = DensityUtil.dp2px(56.0f);

        if (netWorkStateReceiver == null) {
            netWorkStateReceiver = new NetWorkStateReceiver();
        }

//        HostManager.get().init();

        ToastUtils.init(this);
        ToastUtils.setGravity(Gravity.BOTTOM, 0, 0);
        ToastUtils.initStyle(new ToastStyle(this));

        FirebaseAnalytics.getInstance(this).setAnalyticsCollectionEnabled(
                sSettings.isFirebaseEnable()
        );

/*        IntentFilter filter = new IntentFilter();
        filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(netWorkStateReceiver, filter);*/

        if (sSettings.isGlobalSwipeBack()) {
            SmartSwipeBack.activitySlidingBack(this, new SmartSwipeBack.ActivitySwipeBackFilter() {
                @Override
                public boolean onFilter(Activity activity) {
                    return !(activity instanceof MainActivity);
                }
            });
        }

        ShortcutHelper.addAppShortcuts();

        appViewModel = new AppLevelViewModel(this);

        // IMKit初始化
//        registerActivityLifeCycle();
//        AppCrashHandler.getInstance().initCrashHandler(this);
//        Thread.setDefaultUncaughtExceptionHandler(AppCrashHandler.getInstance());

        // temp register for mine
//        XKitRouter.registerRouter(RouterConstant.PATH_MINE_INFO_PAGE, MineInfoActivity.class);
        Preferences.setContext(this);
        LoginInfo loginInfo = null;
        String account = Preferences.getUserAccount();
        String token = Preferences.getUserToken();
        if (!TextUtils.isEmpty(account)&&!TextUtils.isEmpty(token)){
            //之前已经登录过，可以走自动登录。
            sUserModel.getUser().setIs_login(true);
            loginInfo = new LoginInfo(account,token);
        }
//        NIMClient.init(this,loginInfo,sdkOptions);
        // 以下逻辑只在主进程初始化时执行
        if (IMKitUtils.isMainProcess(this)) {
            initUIKit(loginInfo);
        }
    }

    private void initUIKit(LoginInfo loginInfo) {
        SDKOptions options = NimSDKOptionConfig.getSDKOptions(this, DataUtils.readAppKey(this));
        IMKitClient.init(this, loginInfo, options);
        ALog.d(Constant.PROJECT_TAG, TAG, "initUIKit");

        if (IMKitUtils.isMainProcess(this)) {
            ALog.d(Constant.PROJECT_TAG, TAG, "initUIKit:isMainProcess");
//            //huawei push
//            ActivityMgr.INST.init(this);
//            //oppo push
//            HeytapPushManager.init(this, true);
//            try {
//                //vivo push
//                PushClient.getInstance(this).initialize();
//            } catch (VivoPushException e) {
//                e.printStackTrace();
//            }
            IMKitClient.toggleNotification(SettingRepo.isPushNotify());
            IMKitClient.registerMixPushMessageHandler(new PushMessageHandler());
        }
    }

    public static int getForegroundActCount() {
        return foregroundActCount;
    }

    public void clearActivity(Activity exclude) {
        for (int i = 0; i < activities.size(); i++) {
            if (activities.get(i) != null && activities.get(i) != exclude) {
                activities.get(i).finish();
            }
        }
    }

    public static void setColdStart(boolean value) {
        coldStart = value;
    }

    private final List<Activity> activities = new ArrayList<>();

    private void registerActivityLifeCycle() {
        registerActivityLifecycleCallbacks(
                new ActivityLifecycleCallbacks() {
                    @Override
                    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                        if (TextUtils.isEmpty(IMKitClient.account())
                                && !(activity instanceof MainActivity)
                                && !coldStart) {
                            activity.finish();
                        } else {
                            activities.add(activity);
                        }
                    }

                    @Override
                    public void onActivityStarted(Activity activity) {
                        foregroundActCount++;
                    }

                    @Override
                    public void onActivityResumed(Activity activity) {}

                    @Override
                    public void onActivityPaused(Activity activity) {}

                    @Override
                    public void onActivityStopped(Activity activity) {
                        foregroundActCount--;
                    }

                    @Override
                    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

                    @Override
                    public void onActivityDestroyed(Activity activity) {
                        if (activities.isEmpty()) {
                            return;
                        }
                        activities.remove(activity);
                    }
                });
    }

    public OkHttpClient getOkHttpClient() {
        return mOkHttpClient;
    }

    private void updateTheme() {
        int current = Shaft.sSettings.getThemeIndex();
        switch (current) {
            case 0:
                setTheme(R.style.AppTheme_Index0);
                break;
            case 1:
                setTheme(R.style.AppTheme_Index1);
                break;
            case 2:
                setTheme(R.style.AppTheme_Index2);
                break;
            case 3:
                setTheme(R.style.AppTheme_Index3);
                break;
            case 4:
                setTheme(R.style.AppTheme_Index4);
                break;
            case 5:
                setTheme(R.style.AppTheme_Index5);
                break;
            case 6:
                setTheme(R.style.AppTheme_Index6);
                break;
            case 7:
                setTheme(R.style.AppTheme_Index7);
                break;
            case 8:
                setTheme(R.style.AppTheme_Index8);
                break;
            case 9:
                setTheme(R.style.AppTheme_Index9);
                break;
            default:
                setTheme(R.style.AppTheme_Default);
                break;
        }
    }

    @Override
    public void unbindService(ServiceConnection conn) {
        try {
            super.unbindService(conn);
        } catch (Exception e) { 
            e.printStackTrace();
        }
    }

    public static MMKV getMMKV() {
        if (mmkv == null) {
            mmkv = MMKV.defaultMMKV();
        }
        return mmkv;
    }

/*    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        int currentNightMode = newConfig.uiMode & Configuration.UI_MODE_NIGHT_MASK;
        switch (currentNightMode) {
            case Configuration.UI_MODE_NIGHT_NO:
            case Configuration.UI_MODE_NIGHT_YES:
                MyDeliveryHeader.changeCloudColor(getContext());
                break;
        }
    }*/

}

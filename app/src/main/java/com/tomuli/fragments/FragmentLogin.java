package com.tomuli.fragments;

import android.content.DialogInterface;
import android.content.Intent;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import com.facebook.rebound.SimpleSpringListener;
import com.facebook.rebound.Spring;
import com.facebook.rebound.SpringConfig;
import com.facebook.rebound.SpringSystem;
import com.netease.nimlib.sdk.StatusCode;
import com.netease.nimlib.sdk.auth.LoginInfo;
import com.netease.yunxin.kit.corekit.im.IMKitClient;
import com.netease.yunxin.kit.corekit.im.extend.IUserInfoDelegate;
import com.netease.yunxin.kit.corekit.im.login.LoginCallback;
import com.netease.yunxin.kit.corekit.im.model.UserField;
import com.netease.yunxin.kit.corekit.im.model.UserInfo;
import com.netease.yunxin.kit.corekit.im.provider.FetchCallback;
import com.qmuiteam.qmui.skin.QMUISkinManager;
import com.qmuiteam.qmui.widget.dialog.QMUIDialog;
import com.qmuiteam.qmui.widget.dialog.QMUIDialogAction;
import com.tomuli.R;
import com.tomuli.activities.Shaft;
import com.tomuli.activities.TemplateActivity;
import com.tomuli.database.AppDatabase;
import com.tomuli.database.UserEntity;
import com.tomuli.databinding.ActivityLoginBinding;
import com.tomuli.http.NullCtrl;
import com.tomuli.http.Retro;
import com.tomuli.interfaces.FeedBack;
import com.tomuli.models.TomuliJSONRresponse;
import com.tomuli.models.UserBean;
import com.tomuli.models.UserModel;
import com.tomuli.utils.Common;
import com.tomuli.utils.Local;
import com.tomuli.utils.Params;
import com.tomuli.utils.Preferences;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import okhttp3.MultipartBody;

public class FragmentLogin extends BaseFragment<ActivityLoginBinding> {

    private static final String LOGIN_HEAD = "http://192.168.2.78:8080/auth/login";

    private static final String SIGN_HEAD = "http://192.168.2.78:8080/auth/registry";
    private static final int TAPS_TO_BE_A_DEVELOPER = 7;
    private final SpringSystem springSystem = SpringSystem.create();
    private Spring rotate;
    private int mHitCountDown;//
    private Toast mHitToast;
    private static Boolean hasStart = false;

    @Override
    public void onResume() {
        super.onResume();
        mHitCountDown = TAPS_TO_BE_A_DEVELOPER;
    }

    @Override
    public void initLayout() {
        Common.showLog("初始化容器");
        mLayoutID = R.layout.activity_login;
    }

    @Override
    public void initView() {
        Common.showLog("初始化登陆注册页面");
        baseBind.toolbar.setPadding(0, Shaft.statusHeight, 0, 0);
        baseBind.toolbar.inflateMenu(R.menu.login_menu);
        baseBind.toolbar.setOnMenuItemClickListener(new Toolbar.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                Common.showLog("shezhi");
                if (item.getItemId() == R.id.action_settings) {
                    Intent intent = new Intent(mContext, TemplateActivity.class);
                    intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "设置");
                    startActivity(intent);
                    return true;
                }
                return false;
            }
        });
        Shaft.setColdStart(true);
        setTitle();
        baseBind.title.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mHitCountDown > 0) {
                    mHitCountDown--;
                    if (mHitCountDown == 0) {
                        showDialog();
                    } else if (mHitCountDown > 0 && mHitCountDown < TAPS_TO_BE_A_DEVELOPER - 2) {
                        if (mHitToast != null) {
                            mHitToast.cancel();
                        }
                        mHitToast = Toast.makeText(mActivity, String.format(Locale.getDefault(),
                                "点击%d次切换版本", mHitCountDown), Toast.LENGTH_SHORT);
                        mHitToast.show();
                    }
                } else {
                    showDialog();
                }
            }
        });
        baseBind.userLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                baseBind.progress.setVisibility(View.VISIBLE);

                List<MultipartBody.Part> parts = new ArrayList<>();
                String username = baseBind.etCodeUserLoginUsername.getText().toString();
                String password = baseBind.etCodeUserLoginPassword.getText().toString();
                MultipartBody.Part usernamePart = MultipartBody.Part.createFormData("username", username);
                MultipartBody.Part passwordPart = MultipartBody.Part.createFormData("password", password);
                parts.add(usernamePart);
                parts.add(passwordPart);

                /*Retro.getAppApi().accountLogin(parts)
                                .subscribeOn(Schedulers.newThread())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe(new NullCtrl<UserModel>() {
                                    @Override
                                    public void success(UserModel userModel) {
                                        LoginInfo loginInfo = LoginInfo.LoginInfoBuilder.loginInfoDefault("admin","123123").build();
                                        Common.showToast(getString(R.string.string_new_1));
                                        Common.showLog(userModel.toString());
                                        IMKitClient.loginIM(loginInfo,new LoginCallback<LoginInfo>() {
                                            @Override
                                            public void onError(int errorCode, @NonNull String errorMsg) {
                                                //登录失败
                                                Common.showToast("登陆失败");
                                            }

                                            @Override
                                            public void onSuccess(@Nullable LoginInfo data) {
                                                String n = IMKitClient.getStatus() == StatusCode.LOGINED ? "成功":"失败";
                                                Common.showLog("登录结果：" + n);
                                                //登录成功
                                                userModel.getUser().setIs_login(true);
                                                Local.saveUser(userModel);
                                                UserEntity userEntity = new UserEntity();
                                                userEntity.setLoginTime(System.currentTimeMillis());
                                                userEntity.setUserID(userModel.getUser().getId());
                                                userEntity.setUserGson(Shaft.sGson.toJson(Local.getUser()));

                                                AppDatabase.getAppDatabase(mContext).historyDao().insertUser(userEntity);

                                                IMKitClient.setUserInfoDelegate(new IUserInfoDelegate() {
                                                    @Override
                                                    public void updateUserInfo(@NonNull Map<UserField, ?> map, @NonNull FetchCallback<Void> fetchCallback) {

                                                    }

                                                    @Override
                                                    public boolean fetchUserInfo(@NonNull List<String> list, @NonNull FetchCallback<List<UserInfo>> fetchCallback) {
                                                        return false;
                                                    }

                                                    @Override
                                                    public UserInfo getUserInfo(@NonNull String account) {
                                                        UserBean userBean = userModel.getUser(); //这里改成动态 待更新1s
                                                        String name = userBean.getName();
                                                        String avatar = userBean.getProfile_image_urls().getPx_16x16();
                                                        UserInfo userInfo = new UserInfo(account,name,avatar);
                                                        return userInfo;
                                                    }
                                                },false);

                                                mActivity.finish();
                                                Common.restart();
                                            }
                                        });
                                    }
                                });*/

                Retro.getAppApi().accountLogin(parts)
                        .subscribeOn(Schedulers.newThread())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(new NullCtrl<UserModel>() {
                            @Override
                            public void success(UserModel userModel) {
                                LoginInfo loginInfo = LoginInfo.LoginInfoBuilder.loginInfoDefault(username,password).build();
                                Common.showToast(getString(R.string.string_new_1));
                                Common.showLog(userModel.toString());
                                IMKitClient.loginIM(loginInfo,new LoginCallback<LoginInfo>() {

                                    @Override
                                    public void onError(int i, @NonNull String s) {
                                        //清理登录账号、token缓存，调用login失败后，不允许走自动登录。
                                        Preferences.saveUserAccount("");
                                        Preferences.saveUserToken("");
                                        userModel.getUser().setIs_login(false);
                                        // TODO: 2022/11/15 登录出错，
                                        switch (s) {
                                            case "302":
                                                //返回302表示账号密码错误，即登录时传入的AppKey、accid、token三者不匹配
                                                Common.showToast(R.string.tip_login_fail_token_error);
                                                break;
                                            case "408":
                                                Common.showToast(R.string.tip_time_out);
                                                break;
                                            case "415":
                                                Common.showToast(R.string.tip_net_error);
                                                break;
                                            default:
                                                Common.showToast(R.string.tip_login_fail);
                                        }
                                    }

                                    @Override
                                    public void onSuccess(LoginInfo result) {

                                        //保存accid、token，用于下次自动登录。
                                        Preferences.saveUserAccount(result.getAccount());
                                        Preferences.saveUserToken(result.getToken());
//                                        SDKOptions options = NimSDKOptionConfig.getSDKOptions(mContext, DataUtils.readAppKey(mContext));
//                                        IMKitClient.init(mContext, loginInfo, options);
//                                        MyApplication.hasLogined = true; 替换 ----》 userModel.getUser().setIs_login(true);
                                        userModel.getUser().setIs_login(true);
                                        Local.saveUser(userModel);
                                        UserEntity userEntity = new UserEntity();
                                        userEntity.setLoginTime(System.currentTimeMillis());
                                        userEntity.setUserID(userModel.getUser().getId());
                                        userEntity.setUserGson(Shaft.sGson.toJson(Local.getUser()));

                                        IMKitClient.setUserInfoDelegate(new IUserInfoDelegate() {
                                            @Override
                                            public void updateUserInfo(@NonNull Map<UserField, ?> map, @NonNull FetchCallback<Void> fetchCallback) {

                                            }

                                            @Override
                                            public boolean fetchUserInfo(@NonNull List<String> list, @NonNull FetchCallback<List<UserInfo>> fetchCallback) {
                                                return false;
                                            }

                                            @Override
                                            public UserInfo getUserInfo(@NonNull String account) {
                                                UserBean userBean = userModel.getUser(); //这里改成动态 待更新1s
                                                String name = userBean.getName();
                                                String avatar = userBean.getProfile_image_urls().getPx_16x16();
                                                UserInfo userInfo = new UserInfo(account,name,avatar);
                                                return userInfo;
                                            }
                                        },false);

                                        AppDatabase.getAppDatabase(mContext).historyDao().insertUser(userEntity);
                                        mActivity.finish();
                                        Common.restart();
                                    }
                                });
                            }
                        });
/*                openProxyHint(() -> {
                    String url = LOGIN_HEAD;
                    Intent intent = new Intent(mContext, TemplateActivity.class);
                    intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "账号密码登录");
                    intent.putExtra(Params.URL, url);
                    intent.putExtra(Params.TITLE, getString(R.string.now_login));
                    intent.putExtra(Params.PREFER_PRESERVE, true);
                    startActivity(intent);
                });*/
            }
        });
        baseBind.nextStep.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showUserLoginCard();
            }
        });

        baseBind.sign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                baseBind.progress.setVisibility(View.VISIBLE);

                List<MultipartBody.Part> parts = new ArrayList<>();
                String username = baseBind.etCodeSignUsername.getText().toString();
                String password = baseBind.etCodeSignPassword.getText().toString();
                MultipartBody.Part usernamePart = MultipartBody.Part.createFormData("username", username);
                MultipartBody.Part passwordPart = MultipartBody.Part.createFormData("password", password);
                parts.add(usernamePart);
                parts.add(passwordPart);

                /*Retro.getAppApi().accountLogin(parts)
                                .subscribeOn(Schedulers.newThread())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe(new NullCtrl<UserModel>() {
                                    @Override
                                    public void success(UserModel userModel) {
                                        LoginInfo loginInfo = LoginInfo.LoginInfoBuilder.loginInfoDefault("admin","123123").build();
                                        Common.showToast(getString(R.string.string_new_1));
                                        Common.showLog(userModel.toString());
                                        IMKitClient.loginIM(loginInfo,new LoginCallback<LoginInfo>() {
                                            @Override
                                            public void onError(int errorCode, @NonNull String errorMsg) {
                                                //登录失败
                                                Common.showToast("登陆失败");
                                            }

                                            @Override
                                            public void onSuccess(@Nullable LoginInfo data) {
                                                String n = IMKitClient.getStatus() == StatusCode.LOGINED ? "成功":"失败";
                                                Common.showLog("登录结果：" + n);
                                                //登录成功
                                                userModel.getUser().setIs_login(true);
                                                Local.saveUser(userModel);
                                                UserEntity userEntity = new UserEntity();
                                                userEntity.setLoginTime(System.currentTimeMillis());
                                                userEntity.setUserID(userModel.getUser().getId());
                                                userEntity.setUserGson(Shaft.sGson.toJson(Local.getUser()));

                                                AppDatabase.getAppDatabase(mContext).historyDao().insertUser(userEntity);

                                                IMKitClient.setUserInfoDelegate(new IUserInfoDelegate() {
                                                    @Override
                                                    public void updateUserInfo(@NonNull Map<UserField, ?> map, @NonNull FetchCallback<Void> fetchCallback) {

                                                    }

                                                    @Override
                                                    public boolean fetchUserInfo(@NonNull List<String> list, @NonNull FetchCallback<List<UserInfo>> fetchCallback) {
                                                        return false;
                                                    }

                                                    @Override
                                                    public UserInfo getUserInfo(@NonNull String account) {
                                                        UserBean userBean = userModel.getUser(); //这里改成动态 待更新1s
                                                        String name = userBean.getName();
                                                        String avatar = userBean.getProfile_image_urls().getPx_16x16();
                                                        UserInfo userInfo = new UserInfo(account,name,avatar);
                                                        return userInfo;
                                                    }
                                                },false);

                                                mActivity.finish();
                                                Common.restart();
                                            }
                                        });
                                    }
                                });*/

                Retro.getAppApi().accountSign(parts)
                        .subscribeOn(Schedulers.newThread())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(new NullCtrl<TomuliJSONRresponse>() {
                            @Override
                            public void success(TomuliJSONRresponse tomuliJSONRresponse) {
                                LoginInfo loginInfo = LoginInfo.LoginInfoBuilder.loginInfoDefault(username,password).build();
                                IMKitClient.loginIM(loginInfo,new LoginCallback<LoginInfo>() {

                                    @Override
                                    public void onError(int i, @NonNull String s) {
                                        //清理登录账号、token缓存，调用login失败后，不允许走自动登录。
                                        // TODO: 2022/11/15 登录出错，
                                        switch (s) {
                                            case "302":
                                                //返回302表示账号密码错误，即登录时传入的AppKey、accid、token三者不匹配
                                                Common.showToast(R.string.tip_login_fail_token_error);
                                                break;
                                            case "408":
                                                Common.showToast(R.string.tip_time_out);
                                                break;
                                            case "415":
                                                Common.showToast(R.string.tip_net_error);
                                                break;
                                            default:
                                                Common.showToast(R.string.tip_login_fail);
                                        }
                                    }

                                    @Override
                                    public void onSuccess(LoginInfo result) {
                                        showLoginCard();
                                        baseBind.progress.setVisibility(View.INVISIBLE);
//                                        Common.restart();
                                    }
                                });
                            }
                        });
            }
        });

        baseBind.hasNoAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSignCard();
            }
        });
        baseBind.goToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLoginCard();
            }
        });
    }

    private void openProxyHint(FeedBack feedBack) {
        Common.showLog("openProxyHint");

        QMUIDialog qmuiDialog = new QMUIDialog.MessageDialogBuilder(mContext)
                .setTitle(mContext.getString(R.string.string_143))
                .setMessage(mContext.getString(R.string.string_360))
                .setSkinManager(QMUISkinManager.defaultInstance(mContext))
                .addAction(mContext.getString(R.string.cancel), new QMUIDialogAction.ActionListener() {
                    @Override
                    public void onClick(QMUIDialog dialog, int index) {
                        dialog.dismiss();
                    }
                })
                .addAction(mContext.getString(R.string.string_361), new QMUIDialogAction.ActionListener() {
                    @Override
                    public void onClick(QMUIDialog dialog, int index) {
                        feedBack.doSomething();
                        dialog.dismiss();
                    }
                })
                .create();
        Window window = qmuiDialog.getWindow();
        if (window != null) {
            window.setWindowAnimations(R.style.dialog_animation_scale);
        }
        qmuiDialog.show();
    }

    private void setTitle() {
        Common.showLog("setTitle");

        if (Shaft.getMMKV().decodeBool(Params.USE_DEBUG, false)) {
            baseBind.title.setText("Shaft(测试版)");
        } else {
            baseBind.title.setText("Shaft");
        }
    }

    private void showDialog() {
        Common.showLog("showDialog");
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        String[] titles = new String[]{"使用正式版", "使用测试版"};
        builder.setItems(titles, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
/*                if (which == 0) {
                    Shaft.getMMKV().encode(Params.USE_DEBUG, false);
                    Dev.isDev = false;
                } else if (which == 1) {
                    Shaft.getMMKV().encode(Params.USE_DEBUG, true);
                    Dev.isDev = true;
                }*/
                /*mHitCountDown = TAPS_TO_BE_A_DEVELOPER;
                setTitle();*/
            }
        });
        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    @Override
    protected void initData() {

        if (Shaft.getMMKV().decodeBool(Params.SHOW_DIALOG, true)) {
            Common.createDialog(mContext);
        }
        rotate = springSystem.createSpring();
        rotate.setSpringConfig(SpringConfig.fromOrigamiTensionAndFriction(15, 8));
    }

    public void showSignCard() {
        baseBind.fragmentLogin.setVisibility(View.INVISIBLE);
        baseBind.fragmentSign.setVisibility(View.VISIBLE);
        rotate.setCurrentValue(0);
        baseBind.fragmentSign.setCameraDistance(80000.0f);
        rotate.addListener(new SimpleSpringListener() {
            @Override
            public void onSpringUpdate(Spring spring) {
                baseBind.fragmentSign.setRotationY((float) spring.getCurrentValue());
            }

            @Override
            public void onSpringAtRest(Spring spring) {

            }
        });
        rotate.setEndValue(360.0f);
    }

    public void showUserLoginCard() {
        Common.showLog("5");
        baseBind.fragmentLogin.setVisibility(View.INVISIBLE);
        baseBind.fragmentUserLogin.setVisibility(View.VISIBLE);
        baseBind.etCodeUserLoginUsername.setText(baseBind.etCode.getText());
        rotate.setCurrentValue(0);
        baseBind.fragmentSign.setCameraDistance(80000.0f);
        rotate.addListener(new SimpleSpringListener() {
            @Override
            public void onSpringUpdate(Spring spring) {
                baseBind.fragmentSign.setRotationY((float) spring.getCurrentValue());
            }

            @Override
            public void onSpringAtRest(Spring spring) {

            }
        });
        rotate.setEndValue(360.0f);
    }

    public void showLoginCard() {
        Common.showLog("6");
        baseBind.fragmentSign.setVisibility(View.INVISIBLE);
        baseBind.fragmentLogin.setVisibility(View.VISIBLE);
        rotate.setCurrentValue(0);
        baseBind.fragmentLogin.setCameraDistance(80000.0f);
        rotate.addListener(new SimpleSpringListener() {
            @Override
            public void onSpringUpdate(Spring spring) {
                baseBind.fragmentLogin.setRotationY((float) spring.getCurrentValue());
            }

            @Override
            public void onSpringAtRest(Spring spring) {

            }
        });
        rotate.setEndValue(360.0f);
    }

    public static boolean shouldJumpToLoginActivity(){
        if (hasStart){
            //登录页面已经存在，不需要重复进入登录页面。
            return false;
        }
        if (!((Shaft.sUserModel != null) && Shaft.sUserModel.getUser().isIs_login())){
            //如果尚未登录过，需要进入登录页面，可以根据业务需要选择返回值。
            return true;
        }
        //已经登录过的情况下，当前状态不会走自动登录，需要重新登陆。
//        StatusCode statusCode = NIMClient.getStatus();
        StatusCode statusCode = IMKitClient.getStatus();
        return statusCode.wontAutoLogin()||statusCode == StatusCode.LOGOUT; // 不自动登录或者主动登出则跳转回登陆界面
    }
}

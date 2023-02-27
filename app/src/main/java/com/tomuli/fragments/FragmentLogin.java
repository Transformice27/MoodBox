package com.tomuli.fragments;

import android.content.DialogInterface;
import android.content.Intent;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import com.facebook.rebound.SimpleSpringListener;
import com.facebook.rebound.Spring;
import com.facebook.rebound.SpringConfig;
import com.facebook.rebound.SpringSystem;
import com.netease.nimlib.sdk.SDKOptions;
import com.netease.nimlib.sdk.auth.LoginInfo;
import com.netease.yunxin.kit.corekit.im.IMKitClient;
import com.netease.yunxin.kit.corekit.im.login.LoginCallback;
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
import com.tomuli.model.LoginResponse;
import com.tomuli.models.NullResponse;
import com.tomuli.models.UserModel;
import com.tomuli.utils.Common;
import com.tomuli.utils.Local;
import com.tomuli.utils.Params;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import okhttp3.MultipartBody;

public class FragmentLogin extends BaseFragment<ActivityLoginBinding> {

/*    public static final String IOS_CLIENT_ID = "KzEZED7aC0vird8jWyHM38mXjNTY";
    public static final String IOS_CLIENT_SECRET = "W9JZoJe00qPvJsiyCGT3CCtC6ZUtdpKpzMbNlUGP";

    public static final String CLIENT_ID = "MOBrBDS8blbauoSck0ZfDbtuzpyT";
    public static final String CLIENT_SECRET = "lsACyCD94FhDUtGTXi3QzcFE2uU1hqtDaKeqrdwj";
    public static final String DEVICE_TOKEN = "pixiv";
    public static final String TYPE_PASSWORD = "password";
    public static final String REFRESH_TOKEN = "refresh_token";
    public static final String AUTH_CODE = "authorization_code";
    public static final String CALL_BACK = "https://app-api.pixiv.net/web/v1/users/auth/pixiv/callback";
    private static final String SIGN_TOKEN = "Bearer l-f9qZ0ZyqSwRyZs8-MymbtWBbSxmCu1pmbOlyisou8";
    private static final String SIGN_REF = "pixiv_android_app_provisional_account";*/

    private static final String LOGIN_HEAD = "http://192.168.2.78:8080/auth/login";

    private static final String SIGN_HEAD = "http://192.168.2.78:8080/auth/registry";
    private static final int TAPS_TO_BE_A_DEVELOPER = 7;
    private final SpringSystem springSystem = SpringSystem.create();
    private Spring rotate;
    private int mHitCountDown;//
    private Toast mHitToast;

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
        Common.showLog("padding");
        baseBind.toolbar.inflateMenu(R.menu.login_menu);
        Common.showLog("menu");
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
        setTitle();
        Common.showLog("1");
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
        Common.showLog("2");
        SDKOptions options = new SDKOptions();
        options.appKey = "5b4b1e39c030e99ec60c9ea7d4a15f7f";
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

                Retro.getAppApi().accountLogin(parts)
                                .subscribeOn(Schedulers.newThread())
                                .observeOn(AndroidSchedulers.mainThread())
                                .subscribe(new NullCtrl<UserModel>() {
                                    @Override
                                    public void success(UserModel userModel) {
                                        LoginInfo loginInfo = LoginInfo.LoginInfoBuilder.loginInfoDefault("admin","123123").build();
                                        IMKitClient.loginIM(loginInfo,new LoginCallback<LoginInfo>() {
                                            @Override
                                            public void onError(int errorCode, @NonNull String errorMsg) {
                                                //登录失败
                                            }

                                            @Override
                                            public void onSuccess(@Nullable LoginInfo data) {
                                                //登录成功
                                            }
                                        });
                                        Common.showToast(getString(R.string.string_new_1));
                                        Common.showLog(userModel.toString());
                                        userModel.getUser().setIs_login(true);
                                        Local.saveUser(userModel);
                                        UserEntity userEntity = new UserEntity();
                                        userEntity.setLoginTime(System.currentTimeMillis());
                                        userEntity.setUserID(userModel.getUser().getId());
                                        userEntity.setUserGson(Shaft.sGson.toJson(Local.getUser()));

                                        AppDatabase.getAppDatabase(mContext).historyDao().insertUser(userEntity);

                                        mActivity.finish();
                                        Common.restart();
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
        Common.showLog("3");
        baseBind.nextStep.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showUserLoginCard();
            }
        });

        baseBind.sign.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openProxyHint(() -> {
                    String url = SIGN_HEAD;
                    Intent intent = new Intent(mContext, TemplateActivity.class);
                    intent.putExtra(TemplateActivity.EXTRA_FRAGMENT, "网页链接");
                    intent.putExtra(Params.URL, url);
                    intent.putExtra(Params.TITLE, getString(R.string.now_sign));
                    intent.putExtra(Params.PREFER_PRESERVE, true);
                    startActivity(intent);
                });
            }
        });

        Common.showLog("4");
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
}

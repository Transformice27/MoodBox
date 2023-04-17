package com.tomuli.utils;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;

import com.blankj.utilcode.util.Utils;
import com.hjq.toast.ToastUtils;
import com.netease.nimlib.sdk.SDKOptions;
import com.qmuiteam.qmui.skin.QMUISkinManager;
import com.qmuiteam.qmui.widget.dialog.QMUIDialog;
import com.qmuiteam.qmui.widget.dialog.QMUIDialogAction;
import com.tomuli.R;
import com.tomuli.activities.MainActivity;
import com.tomuli.activities.Shaft;
import com.tomuli.activities.UActivity;
import com.tomuli.models.UserContainer;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.Buffer;
import okio.BufferedSource;

public class Common {

    private static final String[][] safeReplacer = new String[][]{{"|", "%7c"}, {"\\", "%5c"}, {"?", "%3f"},
            {"*", "\u22c6"}, {"<", "%3c"}, {"\"", "%22"}, {":", "%3a"}, {">", "%3e"}, {"/", "%2f"}};

    public static boolean isNumeric(String str) {
        for (int i = str.length(); --i >= 0; ) {
            if (!Character.isDigit(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isEmpty(List<?> list) {
        return list == null || list.size() == 0;
    }

    public static void hideKeyboard(Activity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        assert imm != null;
        if (imm.isActive() && activity.getCurrentFocus() != null) {
            if (activity.getCurrentFocus().getWindowToken() != null) {
                imm.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
            }
        }
    }

    public static void copy(Context context, String s) {
        ClipBoardUtils.putTextIntoClipboard(context, s, true);
    }

    public static void copy(Context context, String s, boolean hasHint) {
        ClipBoardUtils.putTextIntoClipboard(context, s, hasHint);
    }

    public static boolean isAndroidQ() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q;
    }

    public static void showUser(Context context, UserContainer userContainer) {
        Intent intent = new Intent(context, UActivity.class);
        Common.showToast("userId:" + userContainer.getUserId() );
        intent.putExtra(Params.USER_ID, userContainer.getUserId());
        context.startActivity(intent);
    }



    /**
     * 解析主题相关的 attribute 的当前值
     */
    public static int resolveThemeAttribute(Context context, int resId){
        TypedValue typedValue = new TypedValue();
        context.getTheme().resolveAttribute(resId, typedValue, true);
        return typedValue.data;
    }

    /**
     * 根据ISO8601格式的时间字符串获取年月日时分格式的字符串
     * 2023-01-11 15:15:27
     */
    public static String getLocalYYYYMMDDHHMMString(String source) {
        /*try {
            return ZonedDateTime.parse(source).withZoneSameInstant(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } catch (Exception e) {
            e.printStackTrace();
            return source.substring(0, 16);
        }*/
        // 加工String日期
/*        SimpleDateFormat sourceFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat dateFormat = new SimpleDateFormat( "yyyy-MM-dd HH:mm");
        try {
            Date sourceDate = sourceFormat.parse(source);
            return dateFormat.format(sourceDate);
        } catch (ParseException e) {
            e.printStackTrace();
            return source.substring(0, 18);
        }*/
        // 直接操作时间戳
        SimpleDateFormat dateFormat = new SimpleDateFormat( "yyyy-MM-dd HH:mm");
        Date sourceDate = new Date(Long.valueOf(source));
        return dateFormat.format(sourceDate);
    }

    /**
     * 根据ISO8601格式的时间字符串获取年月日时分秒格式的字符串
     */
    public static String getLocalYYYYMMDDHHMMSSString(String source) {
        try {
            return ZonedDateTime.parse(source).withZoneSameInstant(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            e.printStackTrace();
            return source;
        }
    }

    /*public static void createDialog(Context context){
        QMUIDialog qmuiDialog = new QMUIDialog.MessageDialogBuilder(context)
                .setTitle(context.getString(R.string.string_188))
                .setMessage(context.getString(R.string.dont_catch_me))
                .setSkinManager(QMUISkinManager.defaultInstance(context))
                .addAction(context.getString(R.string.string_189), new QMUIDialogAction.ActionListener() {
                    @Override
                    public void onClick(QMUIDialog dialog, int index) {
                        //保存SHOW_DIALOG 为false，不再提示
                        Shaft.getMMKV().encode(Params.SHOW_DIALOG, false);
                        dialog.dismiss();
                    }
                })
                .addAction(context.getString(R.string.string_190), new QMUIDialogAction.ActionListener() {
                    @Override
                    public void onClick(QMUIDialog dialog, int index) {
                        //保存SHOW_DIALOG 为true，需要继续提示
                        Shaft.getMMKV().encode(Params.SHOW_DIALOG, true);
                        dialog.dismiss();
                    }
                })
                .create();
        Window window = qmuiDialog.getWindow();
        if (window != null) {
            window.setWindowAnimations(R.style.dialog_animation_scale);
        }
        qmuiDialog.show();
    }*/
    public static void createDialog(Context context){
        QMUIDialog qmuiDialog = new QMUIDialog.MessageDialogBuilder(context)
                .setTitle(context.getString(R.string.string_188))
                .setMessage(context.getString(R.string.dont_catch_me))
                .setSkinManager(QMUISkinManager.defaultInstance(context))
                .addAction(context.getString(R.string.string_189), new QMUIDialogAction.ActionListener() {
                    @Override
                    public void onClick(QMUIDialog dialog, int index) {
                        //保存SHOW_DIALOG 为false，不再提示
                        Shaft.getMMKV().encode(Params.SHOW_DIALOG, false);
                        dialog.dismiss();
                    }
                })
                .addAction(context.getString(R.string.string_190), new QMUIDialogAction.ActionListener() {
                    @Override
                    public void onClick(QMUIDialog dialog, int index) {
                        //保存SHOW_DIALOG 为true，需要继续提示
                        Shaft.getMMKV().encode(Params.SHOW_DIALOG, true);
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

    public static String getResponseBody(Response response) {

        Charset UTF8 = StandardCharsets.UTF_8;
        ResponseBody responseBody = response.body();
        BufferedSource source = responseBody.source();
        try {
            source.request(Long.MAX_VALUE); // Buffer the entire body.
        } catch (IOException e) {
            e.printStackTrace();
        }
        Buffer buffer = source.getBuffer();

        Charset charset = UTF8;
        MediaType contentType = responseBody.contentType();
        if (contentType != null) {
            try {
                charset = contentType.charset(UTF8);
            } catch (UnsupportedCharsetException e) {
                e.printStackTrace();
            }
        }
        return buffer.clone().readString(charset);
    }

    public static <T> String cutToJson(List<T> from) {
        if (isEmpty(from)) {
            return "";
        }

        if (from.size() > 5) {
            List<T> temp = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                temp.add(from.get(i));
            }
            return Shaft.sGson.toJson(temp);
        } else {
            return Shaft.sGson.toJson(from);
        }
    }

    public static <T> void showToast(T t) {
        ToastUtils.show(t);
    }

    public static <T> void showToast(T t, boolean isLong) {
        ToastUtils.show(t);
    }

    public static void showToast(int id) {
        ToastUtils.show(id);
    }

    //2成功， 3失败， 4info
    public static <T> void showToast(T t, int type) {
        ToastUtils.show(t);
    }

    public static <T> void showLog(T t) {
        Log.d("==SHAFT== log ==> ", String.valueOf(t));
    }

    public static void restart() {
        Intent intent = new Intent();
        String realActivityClassName = MainActivity.class.getName();
        intent.setComponent(new ComponentName(Utils.getApp(), realActivityClassName));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        Utils.getApp().startActivity(intent);
    }

}

package com.tomuli.utils;


import static com.blankj.utilcode.util.CacheDoubleStaticUtils.getString;
import static com.blankj.utilcode.util.ColorUtils.getColor;
import static com.tomuli.activities.Shaft.sUserModel;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.blankj.utilcode.util.FileUtils;
import com.blankj.utilcode.util.StringUtils;
import com.blankj.utilcode.util.ZipUtils;
import com.qmuiteam.qmui.widget.dialog.QMUITipDialog;
import com.tomuli.R;
import com.tomuli.activities.Shaft;
import com.tomuli.database.AppDatabase;
import com.tomuli.database.LetterHistoryEntity;
import com.tomuli.database.MuteEntity;
import com.tomuli.database.SearchEntity;
import com.tomuli.fragments.FragmentLogin;
import com.tomuli.http.ErrorCtrl;
import com.tomuli.http.NullCtrl;
import com.tomuli.http.Retro;
import com.tomuli.interfaces.Back;
import com.tomuli.models.LettersBean;
import com.tomuli.models.NullResponse;
import com.tomuli.models.TagsBean;
import com.tomuli.models.TomuliJSONRresponse;
import com.tomuli.models.UserModel;
import com.tomuli.viewmodel.AppLevelViewModel;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import retrofit2.Call;
import retrofit2.Callback;


public class MoodBoxOperate {

    private static final Map<Integer, Back> sBack = new HashMap<>();
    private static final Map<Integer, Long> gifEncodingWorkSet = new HashMap<>();
    private static final long reEncodeTimeThresholdMillis = 60 * 1000;

    public static void muteTag(TagsBean tagsBean) {
        MuteEntity muteEntity = new MuteEntity();
        String tagName = tagsBean.getName();
        muteEntity.setType(Params.MUTE_TAG);
        muteEntity.setId(tagName.hashCode());
        muteEntity.setTagJson(Shaft.sGson.toJson(tagsBean));
        muteEntity.setSearchTime(System.currentTimeMillis());
        AppDatabase.getAppDatabase(Shaft.getContext()).searchDao().insertMuteTag(muteEntity);
    }

    public static void muteTags(List<TagsBean> tagsBeans) {
        if (tagsBeans == null || tagsBeans.size() == 0) {
            return;
        }

        for (TagsBean tagsBean : tagsBeans) {
            muteTag(tagsBean);
        }
    }

    public static void muteLetter(LettersBean letter) {
        MuteEntity muteEntity = new MuteEntity();
        muteEntity.setType(Params.MUTE_ILLUST);
        muteEntity.setId(letter.getId());
        muteEntity.setTagJson(Shaft.sGson.toJson(letter));
        muteEntity.setSearchTime(System.currentTimeMillis());
        AppDatabase.getAppDatabase(Shaft.getContext()).searchDao().insertMuteTag(muteEntity);
        Common.showToast(Shaft.getContext().getString(R.string.string_384));
    }

    public static void postLikeDefaultStarType(LettersBean lettersBean) {
/*        if(Shaft.sSettings.isPrivateStar()){
            postLike(lettersBean, Params.TYPE_PRIVATE, false, 0);
        }else{
            postLike(lettersBean, Params.TYPE_PUBLIC, false, 0);
        }*/
        postLike(lettersBean, false, 0);

    }

    public static void postLike(LettersBean lettersBean) {
        postLike(lettersBean, false, 0);
    }

    public static void postLike(LettersBean lettersBean, boolean showRelated, int index) {
        if (lettersBean == null) {
            return;
        }

        if (lettersBean.isIs_liked()) { //已点赞
            lettersBean.setIs_liked(false);
            Retro.getAppApi().postDislikeLetter(sUserModel.getAccess_token(), lettersBean.getId())
                    .subscribeOn(Schedulers.newThread())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(new NullCtrl<TomuliJSONRresponse>() {
                        @Override
                        public void success(TomuliJSONRresponse tomuliJSONRresponse) {
                            if (tomuliJSONRresponse.getStatus() == 200) {
                                Intent intent = new Intent(Params.LIKED_LETTER);
                                intent.putExtra(Params.ID, lettersBean.getId());
                                intent.putExtra(Params.IS_LIKED, false);
                                LocalBroadcastManager.getInstance(Shaft.getContext()).sendBroadcast(intent);

                                Common.showToast(StringUtils.getString(R.string.cancel_like_letter));
                            } else {
                                Common.showToast(tomuliJSONRresponse.getMsg());
                            }

                        }
                    });
        } else { //点赞收藏
            lettersBean.setIs_liked(true);
            Retro.getAppApi().postLikeLetter(sUserModel.getAccess_token(), lettersBean.getId())
                    .subscribeOn(Schedulers.newThread())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(new NullCtrl<TomuliJSONRresponse>() {
                        @Override
                        public void success(TomuliJSONRresponse tomuliJSONRresponse) {
                            if (tomuliJSONRresponse.getStatus() == 200) {
                                Intent intent = new Intent(Params.LIKED_LETTER);
                                intent.putExtra(Params.ID, lettersBean.getId());
                                intent.putExtra(Params.IS_LIKED, true);
                                LocalBroadcastManager.getInstance(Shaft.getContext()).sendBroadcast(intent);
                                Common.showToast(StringUtils.getString(R.string.like_letter_success));

                            } else {
                                Common.showToast(tomuliJSONRresponse.getMsg());
                            }

/*                            if (Params.TYPE_PUBLIC.equals(starType)) {
                                Common.showToast(StringUtils.getString(R.string.like_novel_success_public));
                            } else {
                                Common.showToast(StringUtils.getString(R.string.like_novel_success_private));
                            }*/
                        }
                    });

            //收藏的时候，顺便请求这个作品的相关作品
/*            if (showRelated) {
                Retro.getAppApi().relatedIllust(sUserModel.getAccess_token(), illustsBean.getId())
                        .subscribeOn(Schedulers.newThread())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(new NullCtrl<ListIllust>() {
                            @Override
                            public void success(ListIllust listIllust) {
                                Intent intent = new Intent(Params.FRAGMENT_ADD_RELATED_DATA);
                                intent.putExtra(Params.CONTENT, listIllust);
                                intent.putExtra(Params.INDEX, index);
                                LocalBroadcastManager.getInstance(Shaft.getContext()).sendBroadcast(intent);
                            }
                        });
            }*/
        }
        MoodBoxOperate.insertIllustViewHistory(lettersBean);
    }

    public static void postFollowUser(int userID) {
        Common.showLog("进入方法1");
        Retro.getAppApi().postFollow(
                sUserModel.getAccess_token(), userID)
                .subscribeOn(Schedulers.newThread())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new NullCtrl<TomuliJSONRresponse>() {
                    @Override
                    public void success(TomuliJSONRresponse tomuliJSONRresponse) {
                        if (tomuliJSONRresponse.getStatus() == 200) {
                            Common.showToast("进入方法2");
                            Intent intent = new Intent(Params.LIKED_USER);
                            intent.putExtra(Params.ID, userID);
                            intent.putExtra(Params.IS_LIKED, true);
                            LocalBroadcastManager.getInstance(Shaft.getContext()).sendBroadcast(intent);
                            Shaft.appViewModel.updateFollowUserStatus(userID, AppLevelViewModel.FollowUserStatus.FOLLOWED);
                            Common.showToast(StringUtils.getString(R.string.like_success));
                        } else {
                            Common.showToast(tomuliJSONRresponse.getMsg());
                        }

                    }
                });
    }

    public static void postUnFollowUser(int userID) {
        Retro.getAppApi().postUnFollow(
                        sUserModel.getAccess_token(), userID)
                .subscribeOn(Schedulers.newThread())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new NullCtrl<TomuliJSONRresponse>() {
                    @Override
                    public void success(TomuliJSONRresponse tomuliJSONRresponse) {
                        if (tomuliJSONRresponse.getStatus() == 200) {
                            Intent intent = new Intent(Params.LIKED_USER);
                            intent.putExtra(Params.ID, userID);
                            intent.putExtra(Params.IS_LIKED, false);
                            LocalBroadcastManager.getInstance(Shaft.getContext()).sendBroadcast(intent);
                            Shaft.appViewModel.updateFollowUserStatus(userID, AppLevelViewModel.FollowUserStatus.NOT_FOLLOW);

                            Common.showToast(StringUtils.getString(R.string.cancel_like));
                        } else {
                            Common.showToast(tomuliJSONRresponse.getMsg());
                        }

                    }
                });
    }

    public static SearchEntity getSearchHistory(String key, int searchType){
        int id = key.hashCode() + searchType;
        return AppDatabase.getAppDatabase(Shaft.getContext()).searchDao().getSearchEntity(id);
    }

    public static void insertIllustViewHistory(LettersBean lettersBean) {
        if (lettersBean == null) {
            return;
        }

        if (lettersBean.getId() > 0) {
            LetterHistoryEntity letterHistoryEntity = new LetterHistoryEntity();
            letterHistoryEntity.setType(0);
            letterHistoryEntity.setLetterID(lettersBean.getId());
            letterHistoryEntity.setLetterJson(Shaft.sGson.toJson(lettersBean));
            letterHistoryEntity.setTime(System.currentTimeMillis());
            Common.showLog("插入了 " + letterHistoryEntity.getLetterID() + " time " + letterHistoryEntity.getTime());
            AppDatabase.getAppDatabase(Shaft.getContext()).historyDao().insert(letterHistoryEntity);
        }
    }

    public static void setBack(int illustId, Back back) {
        sBack.put(illustId, back);
    }

    public static void clearBack(){
        sBack.clear();
    }

}

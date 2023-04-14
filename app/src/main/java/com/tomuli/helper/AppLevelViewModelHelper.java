package com.tomuli.helper;

import com.tomuli.activities.Shaft;
import com.tomuli.models.LettersBean;
import com.tomuli.models.UserBean;
import com.tomuli.models.UserPreviewsBean;
import com.tomuli.utils.Common;
import com.tomuli.viewmodel.AppLevelViewModel;

import java.util.List;

public class AppLevelViewModelHelper {
    /**
     * 使用给定列表数据填充应用级ViewModel
     *
     * @param list 数据源
     * @param <T>  类型
     */
    public static <T> void fill(List<T> list) {
        if (list.size() > 0) {
            if (list.get(0).getClass().equals(LettersBean.class)) {
                for (LettersBean LettersBean : (List<LettersBean>) list) {
                    int userId = LettersBean.getUser().getId();
                    int followUserStatus = getFollowUserStatus(LettersBean.getUser());
                    Shaft.appViewModel.updateFollowUserStatus(userId, followUserStatus);

                }
            }
        }
    }

    private static int getFollowUserStatus(UserBean user) {
        return user.isIs_followed() ? AppLevelViewModel.FollowUserStatus.FOLLOWED : AppLevelViewModel.FollowUserStatus.NOT_FOLLOW;
    }

    public static void updateFollowUserStatus(UserBean user, int method) {
        Shaft.appViewModel.updateFollowUserStatus(user.getId(), getFollowUserStatus(user), method);
        Common.showLog("ceshidian4" + getFollowUserStatus(user));
    }
}

package com.tomuli.helper;


import android.text.TextUtils;

import com.tomuli.activities.Shaft;
import com.tomuli.database.AppDatabase;
import com.tomuli.database.MuteEntity;
import com.tomuli.models.LettersBean;
import com.tomuli.models.TagsBean;
import com.tomuli.utils.Common;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class LetterFilter {

    public static boolean judge(LettersBean letter) {
        return judgeID(letter) || judgeTag(letter) || judgeUserID(letter) ;
    }

    public static boolean judgeID(LettersBean letter) {
        List<MuteEntity> temp = AppDatabase.getAppDatabase(Shaft.getContext()).searchDao().getMutedIllusts();
        boolean isBanned = false;
        if (!Common.isEmpty(temp)) {
            for (MuteEntity muteEntity : temp) {
                if (muteEntity.getId() == letter.getId()) {
                    isBanned = true;
                    break;
                }
            }
        }
        return isBanned;
    }

    public static boolean judgeUserID(LettersBean letter) {
        MuteEntity temp = AppDatabase.getAppDatabase(Shaft.getContext())
                .searchDao()
                .getMuteEntityByID(letter.getUser().getUserId());
        return temp != null;
    }

    public static boolean judgeTag(LettersBean LettersBean) {
        String tagString = LettersBean.getTagString();
        if (TextUtils.isEmpty(tagString)) {
            return false;
        }

        List<TagsBean> temp = getMutedTags();
        for (TagsBean bean : temp) {
            if (bean.isEffective()) {
                String name = "*#" + bean.getName() + ",";
                if (bean.getFilter_mode() == 0 && tagString.contains(name)) {
                    LettersBean.setShield(true);
                    return true;
                } else if (bean.getFilter_mode() == 1 && Pattern.compile(bean.getName()).matcher(tagString).find()) {
                    LettersBean.setShield(true);
                    return true;
                }
            }
        }
        return false;
    }

    public static List<TagsBean> getMutedTags() {
        List<TagsBean> result = new ArrayList<>();
        List<MuteEntity> muteEntities = AppDatabase.getAppDatabase(Shaft.getContext()).searchDao().getAllMutedTags();
        if (muteEntities == null || muteEntities.size() == 0) {
            return result;
        }
        for (MuteEntity muteEntity : muteEntities) {
            TagsBean bean = Shaft.sGson.fromJson(muteEntity.getTagJson(), TagsBean.class);
            result.add(bean);
        }
        return result;
    }

    public static List<MuteEntity> getMutedWorks() {
        return AppDatabase.getAppDatabase(Shaft.getContext()).searchDao().getMutedWorks();
    }
}

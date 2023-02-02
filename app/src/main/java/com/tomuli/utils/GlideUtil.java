package com.tomuli.utils;

import android.text.TextUtils;

import com.bumptech.glide.load.model.GlideUrl;
import com.tomuli.models.LettersBean;
import com.tomuli.models.UserBean;


public class GlideUtil {

    /**
     * 缩略图
     * @param LettersBean
     * @return
     */
    public static GlideUrl getMediumImg(LettersBean LettersBean) {
        return new GlideUrl(LettersBean.getImage_urls().getMedium());
    }

    public static GlideUrl getUrl(String url) {
        return new GlideUrl(url);
    }

    public static GlideUrl getLargeImage(LettersBean LettersBean) {
        return new GlideUrl(LettersBean.getImage_urls().getLarge());
    }

    public static final String DEFAULT_HEAD_IMAGE = "https://com-tomuli-image-servie.oss-cn-chengdu.aliyuncs.com/no_profile.png";

    public static GlideUrl getHead(UserBean userBean) {
        if (userBean == null) {
            return null;
        }

        if (userBean.getProfile_image_urls() == null) {
            return null;
        }

        String image = userBean.getProfile_image_urls().getMaxImage();

        if (TextUtils.equals(image, DEFAULT_HEAD_IMAGE)) {
            return new GlideUrl(image);
        } else {
            return new GlideUrl(userBean.getProfile_image_urls().getMaxImage());
        }
    }


    public static GlideUrl getSquare(LettersBean LettersBean) {
        return new GlideUrl(LettersBean.getImage_urls().getSquare_medium());
    }

    public static GlideUrl getLargeImage(LettersBean LettersBean, int i) {
        Common.showLog("getLargeImage 11 ");
        if (LettersBean.getPage_count() == 1) {
            return getLargeImage(LettersBean);
        } /*else {
            return new GlideUrlChild(LettersBean.getMeta_pages().get(i).getImage_urls().getLarge());
        }*/
        return getLargeImage(LettersBean);
    }

    public static GlideUrl getOriginalImage(LettersBean LettersBean, int i) {
        if (LettersBean.getPage_count() == 1) {
            return new GlideUrl(LettersBean.getMeta_single_page().getOriginal_image_url());
        } else {
            return new GlideUrl(LettersBean.getMeta_pages().get(i).getImage_urls().getOriginal());
        }
    }
}

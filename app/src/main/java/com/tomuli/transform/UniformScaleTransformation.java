package com.tomuli.transform;

import android.graphics.Bitmap;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.request.target.ImageViewTarget;
import com.bumptech.glide.request.transition.Transition;
import com.tomuli.utils.Common;


public class UniformScaleTransformation extends ImageViewTarget<Bitmap> {

    private final ImageView target;
    private final boolean changeSize;

    public UniformScaleTransformation(ImageView target, boolean c) {
        super(target);
        Common.showLog("初始化UniformScaleTransformation");
        this.target = target;
        this.changeSize = c;
    }

    @Override
    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
        Common.showLog("资源加载 ");
        super.onResourceReady(resource, transition);
        if (changeSize) {
            Common.showLog("changeSize:" + changeSize);
            //获取原图的宽高
            int width = resource.getWidth();
            int height = resource.getHeight();

            //获取imageView的宽
            int imageViewWidth = target.getWidth();


            //计算图片等比例放大后的高
            int imageViewHeight = (height * imageViewWidth) / width;
            ViewGroup.LayoutParams params = target.getLayoutParams();
            params.height = imageViewHeight;
            target.setLayoutParams(params);
        }
    }

    @Override
    protected void setResource(@Nullable Bitmap resource) {
        Common.showLog("setResource");
        view.setImageBitmap(resource);
    }
}

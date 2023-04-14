package com.tomuli.adapters;

import android.graphics.Bitmap;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestManager;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.resource.bitmap.BitmapTransitionOptions;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;

import com.tomuli.R;
import com.tomuli.activities.BaseActivity;
import com.tomuli.activities.Shaft;
import com.tomuli.databinding.RecyLetterDetailBinding;
import com.tomuli.download.LetterDownload;
import com.tomuli.models.LettersBean;
import com.tomuli.transform.LargeBitmapScaleTransformer;
import com.tomuli.transform.UniformScaleTransformation;
import com.tomuli.utils.Common;
import com.tomuli.utils.DipPx;
import com.tomuli.utils.GlideUtil;
import com.tomuli.utils.MoodBoxOperate;
import com.tomuli.utils.Params;

import me.jessyan.progressmanager.ProgressListener;
import me.jessyan.progressmanager.ProgressManager;
import me.jessyan.progressmanager.body.ProgressInfo;

public class LetterAdapter extends AbstractLetterAdapter<ViewHolder<RecyLetterDetailBinding>> {

    private final int maxHeight;
    private final FragmentActivity mActivity;
    private final Fragment mFragment;
    private static final boolean longPressDownload = Shaft.sSettings.isIllustLongPressDownload();

    public LetterAdapter(FragmentActivity activity, Fragment fragment, LettersBean lettersBean, int maxHeight, boolean isForceOriginal) {
        Common.showLog("IllustAdapter maxHeight " + maxHeight);
        mActivity = activity;
        mContext = fragment.requireContext();
        allLetter = lettersBean;
        this.maxHeight = maxHeight;
        imageSize = mContext.getResources().getDisplayMetrics().widthPixels;
        this.isForceOriginal = isForceOriginal;
        this.mFragment = fragment;
    }

    @NonNull
    @Override
    public ViewHolder<RecyLetterDetailBinding> onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder<>(DataBindingUtil.inflate(
                LayoutInflater.from(mContext), R.layout.recy_letter_detail, parent, false
        ));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder<RecyLetterDetailBinding> holder, int position) {
        super.onBindViewHolder(holder, position);
        if(longPressDownload && mActivity instanceof BaseActivity<?>){
            holder.itemView.setOnLongClickListener(v -> {
//                IllustDownload.downloadIllustCertainPage(allLetter, position, (BaseActivity<?>) mActivity);
                Common.showToast(R.string.string_close_2);
                if(Shaft.sSettings.isAutoPostLikeWhenDownload() && !allLetter.isIs_liked()){
                    MoodBoxOperate.postLikeDefaultStarType(allLetter);
                }
                return true;
            });
        }

        if (position == 0) {
            if (allLetter.getPage_count() == 1) {
                //获取屏幕imageview的宽高比率
                float screenRatio = (float) imageSize / maxHeight;
                //获取作品的宽高比率
                float illustRatio = (float) allLetter.getWidth() / allLetter.getHeight();
                Log.e("mytest", String.valueOf(illustRatio));

                if (Math.abs(illustRatio - screenRatio) < 0.1f) {//如果宽高相近，直接CENTER_CROP 填充
                    Log.e("mytest", "fenzhi1");
                    holder.baseBind.illust.setScaleType(ImageView.ScaleType.CENTER_CROP);

                    ViewGroup.LayoutParams params = holder.baseBind.illust.getLayoutParams();
                    params.width = imageSize;
                    params.height = maxHeight;
                    holder.baseBind.illust.setLayoutParams(params);
                    loadLetter(holder, position, false);
                } else {
                    Log.e("mytest", "fenzhi2");
                    //如果宽高差的比较大，FIT_CENTER 填充
                    if (illustRatio < screenRatio) {
                        Log.e("mytest", "fenzhi3");
                        holder.baseBind.illust.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        loadLetter(holder, position, true);
                    } else {
                        Log.e("mytest", "fenzhi4");

                        holder.baseBind.illust.setScaleType(ImageView.ScaleType.FIT_CENTER);

                        ViewGroup.LayoutParams params = holder.baseBind.illust.getLayoutParams();

                        params.width = imageSize;
                        params.height = maxHeight;
                        holder.baseBind.illust.setLayoutParams(params);
                        loadLetter(holder, position, false);
                    }
                }
            } else {
                Log.e("mytest", "fenzhi5");

                holder.baseBind.illust.setScaleType(ImageView.ScaleType.CENTER_CROP);
                loadLetter(holder, position, true);
            }
        } else {
            Log.e("mytest", "fenzhi6");

            holder.baseBind.illust.setScaleType(ImageView.ScaleType.CENTER_CROP);
            loadLetter(holder, position, true);
        }
//        Log.e("mytest", "changesize1 false");
//        loadLetter(holder, position, false);
    }

    /**
     * @param holder
     * @param position
     * @param changeSize 是否自动计算宽高
     */
    private void loadLetter(ViewHolder<RecyLetterDetailBinding> holder, int position, boolean changeSize) {
        holder.baseBind.reload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                holder.baseBind.reload.setVisibility(View.GONE);
                holder.baseBind.progressLayout.donutProgress.setVisibility(View.VISIBLE);
                loadLetter(holder, position, changeSize);
            }
        });
        final String imageUrl;
        boolean isLoadOriginalImage = Shaft.sSettings.isShowOriginalPreviewImage() || isForceOriginal;
        if (isLoadOriginalImage) {
            imageUrl = LetterDownload.getUrl(allLetter, position, Params.IMAGE_RESOLUTION_ORIGINAL);
        } else {
            imageUrl = LetterDownload.getUrl(allLetter, position, Params.IMAGE_RESOLUTION_LARGE);
        }
        Log.e("mytest", imageUrl);
        ProgressManager.getInstance().addResponseListener(imageUrl, new ProgressListener() {
            @Override
            public void onProgress(ProgressInfo progressInfo) {
                holder.baseBind.progressLayout.donutProgress.setProgress(progressInfo.getPercent());
                if(progressInfo.isFinish()){
                    ProgressManager.getInstance().removeResponseListener(imageUrl,this);
                }
            }

            @Override
            public void onError(long id, Exception e) {
                Log.e("mytest","ProgressManager失败");
            }
        });
        RequestManager requestManager = this.mFragment != null ? Glide.with(this.mFragment) : Glide.with(mContext);
        requestManager
                .asBitmap()
                .load(imageUrl)
                .transform(new LargeBitmapScaleTransformer())
                .transition(BitmapTransitionOptions.withCrossFade())
                .listener(new RequestListener<Bitmap>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Bitmap> target, boolean isFirstResource) {
                        holder.baseBind.reload.setVisibility(View.VISIBLE);
                        holder.baseBind.progressLayout.donutProgress.setVisibility(View.INVISIBLE);
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Bitmap resource, Object model, Target<Bitmap> target, DataSource dataSource, boolean isFirstResource) {
                        holder.baseBind.reload.setVisibility(View.GONE);
                        holder.baseBind.progressLayout.donutProgress.setVisibility(View.INVISIBLE);
                        if (isLoadOriginalImage) {
                            Shaft.getMMKV().encode(imageUrl, true);
                        }
                        return false;
                    }
                })
                .into(new UniformScaleTransformation(holder.baseBind.illust, changeSize));
    }
}

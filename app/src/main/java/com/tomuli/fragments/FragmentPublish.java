package com.tomuli.fragments;

import android.util.Log;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.tomuli.R;
import com.tomuli.activities.Shaft;
import com.tomuli.adapters.RedBookPresenter;
import com.tomuli.databinding.FragmentPublishBinding;
import com.tomuli.http.NullCtrl;
import com.tomuli.http.Retro;
import com.tomuli.models.NullResponse;
import com.tomuli.models.TomuliJSONRresponse;
import com.tomuli.models.UserModel;
import com.tomuli.utils.Common;
import com.tomuli.view.RoundImageView;
import com.ypx.imagepicker.ImagePicker;
import com.ypx.imagepicker.bean.ImageItem;
import com.ypx.imagepicker.bean.MimeType;
import com.ypx.imagepicker.data.OnImagePickCompleteListener;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class FragmentPublish extends BaseFragment<FragmentPublishBinding> {

    private ArrayList<ImageItem> pictures;

    @Override
    public void initLayout() {
        mLayoutID = R.layout.fragment_publish;
    }

    @Override
    protected void initView() {
        pictures = new ArrayList<>();
        baseBind.toolbar.setNavigationOnClickListener(v -> mActivity.finish());

        ImagePicker.withCrop(new RedBookPresenter())//设置presenter
                .setMaxCount(9)//设置选择数量
                .showCamera(true)//设置显示拍照
                .setColumnCount(4)//设置列数
                .mimeTypes(MimeType.ofImage())//设置需要加载的文件类型
                .filterMimeTypes(MimeType.GIF)//设置需要过滤掉的文件类型
                .assignGapState(false)//强制留白模式
                .setFirstImageItem(null)//设置上一次选中的图片
                .setFirstImageItemSize(1,1)//设置上一次选中的图片地址
                .setVideoSinglePick(true)//设置视频单选
                .setMaxVideoDuration(2000L)//设置可选区的最大视频时长
                .setMinVideoDuration(60000L)//设置视频可选取的最小时长
                .pick(mActivity, new OnImagePickCompleteListener() {
                    @Override
                    public void onImagePickComplete(ArrayList<ImageItem> items) {
                        //图片剪裁回调，主线程
                        //注意：剪裁回调里的ImageItem中getCropUrl()才是剪裁过后的图片地址
                        Log.e("leo","图片路径"+items.get(0).getPath());
                        pictures = items;
                        RoundImageView imageView = clickMethod();

                        ImageView paddingView = new ImageView(mContext);
                        paddingView.setMaxWidth(20);
                        paddingView.setMaxHeight(LinearLayout.LayoutParams.MATCH_PARENT);

                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(20,
                                10);//两个400分别为添加图片的大小
                        paddingView.setLayoutParams(params);
                        baseBind.horizontalLinearLayout.addView(paddingView);

                        baseBind.horizontalLinearLayout.addView(imageView);
//                        TextView t = new TextView(mContext);
//                        t.setText("asd");
//                        baseBind.horizontalLinearLayout.addView(t);
                        Glide.with(mContext).load(items.get(0).getPath()).into((baseBind.uploadImage));
                    }
                });
        
        baseBind.publishButton.setOnClickListener(v -> {
            List<MultipartBody.Part> parts = new ArrayList<>();
            MediaType MEDIA_TYPE_PNG = MediaType.parse("image/png");

            String title = baseBind.letterTitle.getText().toString();
            String content = baseBind.letterContent.getText().toString();
            MultipartBody.Part titlePart = MultipartBody.Part.createFormData("letter_title", title);
            MultipartBody.Part contentPart = MultipartBody.Part.createFormData("letter_content", content);
            File file = new File(pictures.get(0).getPath());
            RequestBody fileRQ = RequestBody.create(MEDIA_TYPE_PNG, file);
            MultipartBody.Part filePart = MultipartBody.Part.createFormData("picture", file.getName(), fileRQ);

            parts.add(titlePart);
            parts.add(contentPart);
            parts.add(filePart);

            Retro.getAppApi().publishLetter(Shaft.sUserModel.getAccess_token(), parts)
                        .subscribeOn(Schedulers.newThread())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(new NullCtrl<TomuliJSONRresponse>() {
                            @Override
                            public void success(TomuliJSONRresponse tomuliJSONRresponse) {
                                if (tomuliJSONRresponse.getStatus() == 200) {
                                    Common.showToast("已经抛出去啦~");
                                } else {
                                    Common.showToast(tomuliJSONRresponse.getMsg());
                                }
                            }
                        });
        });

    }

    public RoundImageView clickMethod() {
        RoundImageView imageView = new RoundImageView(mContext);
        imageView.setImageResource(R.drawable.ic_add_black_new_128dp);
        imageView.setMaxWidth(LinearLayout.LayoutParams.WRAP_CONTENT);
        imageView.setMaxHeight(LinearLayout.LayoutParams.WRAP_CONTENT);
        imageView.setBackgroundColor(getResources().getColor(R.color.img_backgroud_gray));
        imageView.setmBorderRadius(20);

        imageView.setPadding(2,2,2,2);

        if (baseBind.horizontalLinearLayout.getChildCount() < 7) {
            imageView.setOnClickListener(v -> {
            ImagePicker.withCrop(new RedBookPresenter())//设置presenter
                    .setMaxCount(9)//设置选择数量
                    .showCamera(true)//设置显示拍照
                    .setColumnCount(4)//设置列数
                    .mimeTypes(MimeType.ofImage())//设置需要加载的文件类型
                    .filterMimeTypes(MimeType.GIF)//设置需要过滤掉的文件类型
                    .assignGapState(false)//强制留白模式
                    .setFirstImageItem(null)//设置上一次选中的图片
                    .setFirstImageItemSize(1,1)//设置上一次选中的图片地址
                    .setVideoSinglePick(true)//设置视频单选
                    .setMaxVideoDuration(2000L)//设置可选区的最大视频时长
                    .setMinVideoDuration(60000L)//设置视频可选取的最小时长
                    .pick(mActivity, new OnImagePickCompleteListener() {
                        @Override
                        public void onImagePickComplete(ArrayList<ImageItem> items) {
                            //图片剪裁回调，主线程
                            //注意：剪裁回调里的ImageItem中getCropUrl()才是剪裁过后的图片地址
                            Log.e("leo","图片路径"+items.get(0).getPath());
                            pictures = items;
                                RoundImageView imageView = clickMethod();
                                ImageView paddingView = new ImageView(mContext);
                                paddingView.setMaxWidth(20);
                                paddingView.setMaxHeight(LinearLayout.LayoutParams.MATCH_PARENT);

                                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(20,
                                        10);//两个400分别为添加图片的大小

                                paddingView.setLayoutParams(params);
                                baseBind.horizontalLinearLayout.addView(paddingView);
                                baseBind.horizontalLinearLayout.addView(imageView);
                                Glide.with(mContext).load(items.get(0).getPath()).into((ImageView) v);
                        }
                    });
        });} else {
            imageView.setOnClickListener(v -> {
                Common.showToast(R.string.string_upload_image_full);
            });
        }
        return imageView;
    }

    @Override
    public void onResume() {
        super.onResume();
//        checkDownload();
    }


}

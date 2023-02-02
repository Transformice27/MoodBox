package com.tomuli.http;

import com.tomuli.model.ListArticle;
import com.tomuli.model.ListLetter;
import com.tomuli.model.ListTrendingtag;
import com.tomuli.model.LoginResponse;
import com.tomuli.model.RecmdLetter;
import com.tomuli.models.NullResponse;
import com.tomuli.models.UserModel;

import java.util.List;

import io.reactivex.Observable;
import okhttp3.MultipartBody;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.Url;

public interface AppApi {
    //用作各个页面请求数据
    String API_BASE_URL = "http://192.168.2.33:8080/";

    @Multipart
    @POST("auth/login")
    Observable<UserModel> accountLogin(@Part List<MultipartBody.Part> parts);

    @GET("/letter/recommended")
    Observable<RecmdLetter> getRecmdLetter(@Header("Authorization") String token);

    @GET("/")
    Observable<RecmdLetter> getRecmdManga();

    @GET("/letter/ranking")
    Observable<ListLetter> getRank(@Query("mode") String mode,
                                   @Query("date") String date);

    @GET
    Observable<ListLetter> getNextLetter(@Header("Authorization") String token,
                                         @Url String next_url);

    @GET("/spotlight/articles")
    Observable<ListArticle> getArticles(@Query("category") String category);

    @GET
    Observable<ListArticle> getNextArticles(@Url String next_url);

    @FormUrlEncoded
    @POST("v1/user/follow/add")
    Observable<NullResponse> postFollow(@Header("Authorization") String token,
                                        @Field("user_id") int user_id,
                                        @Field("restrict") String followType);

    @FormUrlEncoded
    @POST("v1/user/follow/delete")
    Observable<NullResponse> postUnFollow(@Header("Authorization") String token,
                                          @Field("user_id") int user_id);

    @FormUrlEncoded
    @POST("v2/illust/bookmark/add")
    Observable<NullResponse> postLikeIllust(@Header("Authorization") String token,
                                            @Field("illust_id") int illust_id,
                                            @Field("restrict") String restrict);

    @FormUrlEncoded
    @POST("v1/illust/bookmark/delete")
    Observable<NullResponse> postDislikeIllust(@Header("Authorization") String token,
                                               @Field("illust_id") int illust_id);

    /*@GET("v1/trending-tags/{type}?filter=for_android&include_translated_tag_results=true")
    Observable<ListTrendingtag> getHotTags(@Header("Authorization") String token,
                                           @Path("type") String type);
    */

    @GET("v1/trending-tags/hot")
    Observable<ListTrendingtag> getHotTags(@Header("Authorization") String token);

}

package com.tomuli.http;

import com.tomuli.model.ListComment;
import com.tomuli.model.ListFollows;
import com.tomuli.model.ListLetter;
import com.tomuli.model.ListIMoodBox;
import com.tomuli.model.ListTrendingtag;
import com.tomuli.model.ListUser;
import com.tomuli.model.RecmdLetter;
import com.tomuli.model.UserDailyInfo;
import com.tomuli.models.CommentHolder;
import com.tomuli.models.NullResponse;
import com.tomuli.models.TomuliJSONRresponse;
import com.tomuli.models.UserDetailResponse;
import com.tomuli.models.UserFollowDetail;
import com.tomuli.models.UserModel;

import java.util.List;

import io.reactivex.Observable;
import okhttp3.MultipartBody;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;
import retrofit2.http.Url;

public interface AppApi {
    //用作各个页面请求数据
//    String API_BASE_URL = "http://192.168.1.4:8080/";
//    String API_BASE_URL = "http://192.168.2.33:8080/";
    String API_BASE_URL = "http://192.168.2.78:8080/";
//    String API_BASE_URL = "http://192.168.1.4:8080/";

    @Multipart
    @POST("auth/login")
    Observable<UserModel> accountLogin(@Part List<MultipartBody.Part> parts);

    @Multipart
    @POST("auth/sign")
    Observable<TomuliJSONRresponse> accountSign(@Part List<MultipartBody.Part> parts);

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

    @GET
    Observable<ListIMoodBox> getNextMoodBox(@Header("Authorization") String token,
                                            @Url String next_url);

    @GET("/spotlight/follows")
    Observable<ListFollows> getFollows(@Header("Authorization") String token);

    @GET
    Observable<ListFollows> getNextArticles(@Url String next_url);

    @FormUrlEncoded
    @POST("/user/follow/add")
    Observable<TomuliJSONRresponse> postFollow(@Header("Authorization") String token,
                                        @Field("user_id") int user_id);

    @FormUrlEncoded
    @POST("/user/follow/delete")
    Observable<TomuliJSONRresponse> postUnFollow(@Header("Authorization") String token,
                                          @Field("user_id") int user_id);

    /**
     * 推荐用户
     *
     * @param token
     * @return
     */
    @GET("/user/recommended")
    Observable<ListUser> getRecmdUser(@Header("Authorization") String token);

    @FormUrlEncoded
    @POST("/letter/like")
    Observable<TomuliJSONRresponse> postLikeLetter(@Header("Authorization") String token,
                                            @Field("letter_id") int letter_id);

    @FormUrlEncoded
    @POST("letter/dislike")
    Observable<TomuliJSONRresponse> postDislikeLetter(@Header("Authorization") String token,
                                               @Field("letter_id") int letter_id);

    /*@GET("v1/trending-tags/{type}?filter=for_android&include_translated_tag_results=true")
    Observable<ListTrendingtag> getHotTags(@Header("Authorization") String token,
                                           @Path("type") String type);
    */

    @GET("v1/trending-tags/hot")
    Observable<ListTrendingtag> getHotTags(@Header("Authorization") String token);

    @GET("user/letters")
    Observable<ListLetter> getUserSubmitLetter(@Header("Authorization") String token,
                                               @Query("user_id") int user_id);

    @GET("user/detail")
    Observable<UserDetailResponse> getUserDetail(@Header("Authorization") String token,
                                                 @Query("user_id") int user_id);

    @GET("user/follow/detail")
    Observable<UserFollowDetail> getFollowDetail(@Header("Authorization") String token,
                                                 @Query("user_id") int user_id);

    @Multipart
    @POST("publish/letter")
    Observable<TomuliJSONRresponse> publishLetter(@Header("Authorization") String token,
                                                  @Part List<MultipartBody.Part> parts);

    @GET("user/moodbox")
    Observable<ListIMoodBox> getUserMoodBox(@Header("Authorization") String token,
                                            @Query("user_id") int user_id);

    @POST("user/daily_sign")
    Observable<TomuliJSONRresponse> postDailyInfo(@Header("Authorization") String token,
                                                  @Body UserDailyInfo userDailyInfo);

    @GET("user/daily_sign_info")
    Observable<TomuliJSONRresponse> getDailySignInfo(@Header("Authorization") String token,
                                                     @Query("user_id") int user_id,
                                                     @Query("year") int year,
                                                     @Query("month") int month);

    @GET("user/following")
    Observable<ListUser> getFollowUser(@Header("Authorization") String token,
                                       @Query("user_id") int user_id);

    @GET
    Observable<ListUser> getNextUser(@Header("Authorization") String token,
                                     @Url String next_url);

    @GET("/letter/comments")
    Observable<ListComment> getLetterComment(@Header("Authorization") String token,
                                             @Query("letter_id") int letter_id);

    @GET
    Observable<ListComment> getNextComment(@Header("Authorization") String token,
                                           @Url String nextUrl);

    @FormUrlEncoded
    @POST("/letter/comments/add")
    Observable<CommentHolder> postLetterComment(@Header("Authorization") String token,
                                                @Field("letter_id") int letter_id,
                                                @Field("comment") String comment);

    @FormUrlEncoded
    @POST("/letter/comments/reply")
    Observable<CommentHolder> postLetterComment(@Header("Authorization") String token,
                                                @Field("letter_id") int letter_id,
                                                @Field("comment") String comment,
                                                @Field("parent_comment_id") int parent_comment_id);
}

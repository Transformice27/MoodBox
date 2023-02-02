package com.tomuli.http;

import com.tomuli.models.NullResponse;
import com.tomuli.models.UserModel;

import io.reactivex.Observable;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface AccountTokenApi {

    //用作登录，刷新token
    String ACCOUNT_BASE_URL = "http://192.168.2.78:8080/";

    @GET("/auth/token")
    Observable<NullResponse> newToken();
}

package com.example.localisationsmartphone;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.FieldMap;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

/**
 * Retrofit interface — sends GPS data to the PHP back-end.
 */
public interface GpsRepository {

    @FormUrlEncoded
    @POST("createPosition.php")
    Call<String> postPosition(@FieldMap Map<String, String> fields);
}

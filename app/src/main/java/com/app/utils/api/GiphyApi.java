package com.app.utils.api;

import com.app.model.GiphyResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface GiphyApi {

    @GET("v1/gifs/trending")
    Call<GiphyResponse> trendingGifs(
            @Query("api_key") String apiKey,
            @Query("limit") int limit,
            @Query("offset") int offset,
            @Query("rating") String rating,
            @Query("bundle") String bundle);

    @GET("v1/stickers/trending")
    Call<GiphyResponse> trendingStickers(
            @Query("api_key") String apiKey,
            @Query("limit") int limit,
            @Query("offset") int offset,
            @Query("rating") String rating,
            @Query("bundle") String bundle);

    @GET("v1/gifs/search")
    Call<GiphyResponse> searchGifs(
            @Query("api_key") String apiKey,
            @Query("q") String query,
            @Query("limit") int limit,
            @Query("offset") int offset,
            @Query("rating") String rating,
            @Query("bundle") String bundle);

    @GET("v1/stickers/search")
    Call<GiphyResponse> searchStickers(
            @Query("api_key") String apiKey,
            @Query("q") String query,
            @Query("limit") int limit,
            @Query("offset") int offset,
            @Query("rating") String rating,
            @Query("bundle") String bundle);
}

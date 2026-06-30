package com.example.habit_tacker.api;

import retrofit2.Call;
import retrofit2.http.GET;

public interface QuoteApi {
    @GET("random")
    Call<QuoteResponse> getRandomQuote();
}
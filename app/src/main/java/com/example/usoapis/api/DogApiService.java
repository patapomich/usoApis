package com.example.usoapis.api;

import com.example.usoapis.model.ApiResponse;
import retrofit2.Call;
import retrofit2.http.GET;

public interface DogApiService {
    @GET("breeds/list/all")
    Call<ApiResponse> getDogBreeds();
}
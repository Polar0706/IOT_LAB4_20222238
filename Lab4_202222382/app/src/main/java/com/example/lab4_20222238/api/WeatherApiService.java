package com.example.lab4_20222238.api;

import com.example.lab4_20222238.models.ForecastResponse;
import com.example.lab4_20222238.models.HistoryResponse;
import com.example.lab4_20222238.models.Location;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface WeatherApiService {
    
    @GET("search.json")
    Call<List<Location>> searchLocations(
            @Query("key") String apiKey,
            @Query("q") String query
    );
    
    @GET("forecast.json")
    Call<ForecastResponse> getForecast(
            @Query("key") String apiKey,
            @Query("q") String query,
            @Query("days") int days
    );
    
    @GET("future.json")
    Call<HistoryResponse> getFutureWeather(
            @Query("key") String apiKey,
            @Query("q") String query,
            @Query("dt") String date
    );
    
    @GET("history.json")
    Call<HistoryResponse> getHistoryWeather(
            @Query("key") String apiKey,
            @Query("q") String query,
            @Query("dt") String date
    );
}
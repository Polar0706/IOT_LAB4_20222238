package com.example.lab4_20222238.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lab4_20222238.adapters.HourAdapter;
import com.example.lab4_20222238.api.WeatherApiService;
import com.example.lab4_20222238.databinding.FragmentDateBinding;
import com.example.lab4_20222238.models.HistoryResponse;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class DateFragment extends Fragment {

    private FragmentDateBinding binding;
    private HourAdapter adapter;
    private List<HistoryResponse.Hour> hourList;
    private WeatherApiService apiService;
    private ExecutorService executorService;
    private static final String API_KEY = "5586a0acd5a345e0b4361158250210";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDateBinding.inflate(inflater, container, false);
        
        setupRecyclerView();
        setupApi();
        setupClickListeners();
        
        return binding.getRoot();
    }

    private void setupRecyclerView() {
        hourList = new ArrayList<>();
        adapter = new HourAdapter(hourList, getContext());
        
        binding.recyclerViewHours.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewHours.setAdapter(adapter);
    }

    private void setupApi() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.weatherapi.com/v1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        
        apiService = retrofit.create(WeatherApiService.class);
        executorService = Executors.newFixedThreadPool(4);
    }

    private void setupClickListeners() {
        binding.btnSearch.setOnClickListener(v -> {
            String locationId = binding.etLocationId.getText().toString().trim();
            String date = binding.etDate.getText().toString().trim();
            
            if (!locationId.isEmpty() && !date.isEmpty()) {
                searchByDate("id:" + locationId, date);
            }
        });
    }

    private void searchByDate(String query, String date) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date searchDate = sdf.parse(date);
            Date today = new Date();
            
            Call<HistoryResponse> call;
            if (searchDate.after(today)) {
                call = apiService.getFutureWeather(API_KEY, query, date);
            } else {
                call = apiService.getHistoryWeather(API_KEY, query, date);
            }
            
            call.enqueue(new Callback<HistoryResponse>() {
                @Override
                public void onResponse(Call<HistoryResponse> call, Response<HistoryResponse> response) {
                    if (response.isSuccessful() && response.body() != null 
                        && !response.body().getForecast().getForecastday().isEmpty()) {
                        hourList.clear();
                        hourList.addAll(response.body().getForecast().getForecastday().get(0).getHour());
                        adapter.notifyDataSetChanged();
                    }
                }

                @Override
                public void onFailure(Call<HistoryResponse> call, Throwable t) {
                }
            });
        } catch (Exception e) {
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
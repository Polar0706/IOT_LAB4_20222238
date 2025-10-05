package com.example.lab4_20222238.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lab4_20222238.AppActivity;
import com.example.lab4_20222238.R;
import com.example.lab4_20222238.adapters.LocationAdapter;
import com.example.lab4_20222238.api.WeatherApiService;
import com.example.lab4_20222238.databinding.FragmentLocationBinding;
import com.example.lab4_20222238.models.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class LocationFragment extends Fragment {

    private FragmentLocationBinding binding;
    private LocationAdapter adapter;
    private List<Location> locationList;
    private WeatherApiService apiService;
    private ExecutorService executorService;
    private static final String API_KEY = "5586a0acd5a345e0b4361158250210";
    private static final String TAG = "LocationFragment";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentLocationBinding.inflate(inflater, container, false);
        
        Log.d(TAG, "LocationFragment onCreateView");
        
        setupRecyclerView();
        setupApi();
        setupClickListeners();
        
        return binding.getRoot();
    }

    private void setupRecyclerView() {
        Log.d(TAG, "Setting up RecyclerView");
        locationList = new ArrayList<>();
        adapter = new LocationAdapter(locationList, getContext(), location -> {
            Log.d(TAG, "Location clicked: " + location.getName());
            // Navegar al fragment de pronóstico
            if (getActivity() instanceof AppActivity) {
                AppActivity appActivity = (AppActivity) getActivity();
                Bundle bundle = new Bundle();
                bundle.putString("locationName", location.getName());
                bundle.putString("locationRegion", location.getRegion());
                bundle.putString("locationCountry", location.getCountry());
                appActivity.navigateToForecast(bundle);
            }
        });
        
        binding.recyclerViewLocations.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewLocations.setAdapter(adapter);
    }

    private void setupApi() {
        // IA utilizada: claude sonnet 4
        // Prompt: Necesito configurar Retrofit para consumir la API de Weather y manejar las respuestas JSON con Gson
        // Comentario: La IA me ayudó a configurar correctamente Retrofit con la URL base y el convertidor Gson.
        // Yo tuve que cambiar de HTTP a HTTPS para solucionar problemas de seguridad de Android y ajustar la clave API.
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.weatherapi.com/v1/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        
        apiService = retrofit.create(WeatherApiService.class);
        executorService = Executors.newFixedThreadPool(4);
    }

    private void setupClickListeners() {
        binding.btnSearch.setOnClickListener(v -> {
            String query = binding.etLocationSearch.getText().toString().trim();
            Log.d(TAG, "Search button clicked, query: " + query);
            if (!query.isEmpty()) {
                searchLocations(query);
            } else {
                Toast.makeText(getContext(), "Ingresa una ubicación", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void searchLocations(String query) {
        Log.d(TAG, "Searching locations for: " + query);
        Toast.makeText(getContext(), "Buscando...", Toast.LENGTH_SHORT).show();
        
        Call<List<Location>> call = apiService.searchLocations(API_KEY, query);
        
        call.enqueue(new Callback<List<Location>>() {
            @Override
            public void onResponse(Call<List<Location>> call, Response<List<Location>> response) {
                Log.d(TAG, "API Response received. Code: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    List<Location> locations = response.body();
                    Log.d(TAG, "Found " + locations.size() + " locations");
                    
                    locationList.clear();
                    locationList.addAll(locations);
                    adapter.notifyDataSetChanged();
                    
                    if (locations.isEmpty()) {
                        Toast.makeText(getContext(), "No se encontraron ubicaciones", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), "Encontradas " + locations.size() + " ubicaciones", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.e(TAG, "API Error: " + response.code() + " - " + response.message());
                    Toast.makeText(getContext(), "Error en la búsqueda: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Location>> call, Throwable t) {
                Log.e(TAG, "API Failure: " + t.getMessage(), t);
                Toast.makeText(getContext(), "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
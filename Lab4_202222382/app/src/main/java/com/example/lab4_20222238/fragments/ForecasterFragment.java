package com.example.lab4_20222238.fragments;

import android.app.AlertDialog;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lab4_20222238.adapters.ForecastAdapter;
import com.example.lab4_20222238.api.WeatherApiService;
import com.example.lab4_20222238.databinding.FragmentForecasterBinding;
import com.example.lab4_20222238.models.ForecastResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ForecasterFragment extends Fragment implements SensorEventListener {

    private FragmentForecasterBinding binding;
    private ForecastAdapter adapter;
    private List<ForecastResponse.ForecastDay> forecastList;
    private WeatherApiService apiService;
    private ExecutorService executorService;
    private static final String API_KEY = "5586a0acd5a345e0b4361158250210";
    
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private long lastUpdate = 0;
    private float last_x, last_y, last_z;
    private static final int SHAKE_THRESHOLD = 800;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentForecasterBinding.inflate(inflater, container, false);
        
        setupRecyclerView();
        setupApi();
        setupClickListeners();
        setupSensor();
        loadArgumentsIfPresent();
        
        return binding.getRoot();
    }

    private void setupRecyclerView() {
        forecastList = new ArrayList<>();
        adapter = new ForecastAdapter(forecastList, getContext());
        
        binding.recyclerViewForecasts.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewForecasts.setAdapter(adapter);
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
            String daysStr = binding.etDays.getText().toString().trim();
            
            if (!locationId.isEmpty() && !daysStr.isEmpty()) {
                int days = Integer.parseInt(daysStr);
                searchForecast("id:" + locationId, days);
            }
        });
    }

    private void setupSensor() {
        sensorManager = (SensorManager) getActivity().getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }

    private void loadArgumentsIfPresent() {
        Bundle arguments = getArguments();
        if (arguments != null) {
            int locationId = arguments.getInt("locationId", -1);
            if (locationId != -1) {
                binding.etLocationId.setText(String.valueOf(locationId));
                binding.etDays.setText("7");
                searchForecast("id:" + locationId, 7);
            }
        }
    }

    private void searchForecast(String query, int days) {
        Call<ForecastResponse> call = apiService.getForecast(API_KEY, query, days);
        
        call.enqueue(new Callback<ForecastResponse>() {
            @Override
            public void onResponse(Call<ForecastResponse> call, Response<ForecastResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    forecastList.clear();
                    forecastList.addAll(response.body().getForecast().getForecastday());
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<ForecastResponse> call, Throwable t) {
            }
        });
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        // IA utilizada: claude sonnet 4
        // Prompt: Implementa un sensor de acelerómetro que detecte cuando agito el teléfono para eliminar elementos de una lista
        // Comentario: La IA me dio la lógica completa del sensor con los cálculos matemáticos para detectar el movimiento.
        // Yo ajusté el umbral de sensibilidad y agregué el Toast para que el usuario sepa que la acción funcionó.
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            long curTime = System.currentTimeMillis();
            
            if ((curTime - lastUpdate) > 100) {
                long diffTime = (curTime - lastUpdate);
                lastUpdate = curTime;

                float x = event.values[0];
                float y = event.values[1];
                float z = event.values[2];

                float speed = Math.abs(x + y + z - last_x - last_y - last_z) / diffTime * 10000;

                if (speed > SHAKE_THRESHOLD) {
                    showShakeDialog();
                }
                last_x = x;
                last_y = y;
                last_z = z;
            }
        }
    }

    private void showShakeDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("Confirmación")
                .setMessage("¿Desea eliminar los últimos pronósticos de la lista?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    if (!forecastList.isEmpty()) {
                        forecastList.remove(forecastList.size() - 1);
                        adapter.notifyDataSetChanged();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    public void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
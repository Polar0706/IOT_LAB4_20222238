package com.example.lab4_20222238.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab4_20222238.databinding.ItemForecastBinding;
import com.example.lab4_20222238.models.ForecastResponse;

import java.util.List;

public class ForecastAdapter extends RecyclerView.Adapter<ForecastAdapter.ForecastViewHolder> {

    private List<ForecastResponse.ForecastDay> forecastList;
    private Context context;

    public ForecastAdapter(List<ForecastResponse.ForecastDay> forecastList, Context context) {
        this.forecastList = forecastList;
        this.context = context;
    }

    @NonNull
    @Override
    public ForecastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemForecastBinding binding = ItemForecastBinding.inflate(LayoutInflater.from(context), parent, false);
        return new ForecastViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ForecastViewHolder holder, int position) {
        ForecastResponse.ForecastDay forecast = forecastList.get(position);
        holder.bind(forecast);
    }

    @Override
    public int getItemCount() {
        return forecastList.size();
    }

    class ForecastViewHolder extends RecyclerView.ViewHolder {
        private ItemForecastBinding binding;

        public ForecastViewHolder(ItemForecastBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ForecastResponse.ForecastDay forecast) {
            binding.tvDate.setText("Fecha: " + forecast.getDate());
            binding.tvMaxTemp.setText("Máx: " + forecast.getDay().getMaxtemp_c() + "°C");
            binding.tvMinTemp.setText("Mín: " + forecast.getDay().getMintemp_c() + "°C");
            binding.tvCondition.setText("Condición: " + forecast.getDay().getCondition().getText());
        }
    }
}
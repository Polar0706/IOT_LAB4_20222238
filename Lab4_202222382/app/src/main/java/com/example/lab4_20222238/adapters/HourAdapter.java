package com.example.lab4_20222238.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab4_20222238.databinding.ItemHourBinding;
import com.example.lab4_20222238.models.HistoryResponse;

import java.util.List;

public class HourAdapter extends RecyclerView.Adapter<HourAdapter.HourViewHolder> {

    private List<HistoryResponse.Hour> hourList;
    private Context context;

    public HourAdapter(List<HistoryResponse.Hour> hourList, Context context) {
        this.hourList = hourList;
        this.context = context;
    }

    @NonNull
    @Override
    public HourViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHourBinding binding = ItemHourBinding.inflate(LayoutInflater.from(context), parent, false);
        return new HourViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HourViewHolder holder, int position) {
        HistoryResponse.Hour hour = hourList.get(position);
        holder.bind(hour);
    }

    @Override
    public int getItemCount() {
        return hourList.size();
    }

    class HourViewHolder extends RecyclerView.ViewHolder {
        private ItemHourBinding binding;

        public HourViewHolder(ItemHourBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(HistoryResponse.Hour hour) {
            binding.tvTime.setText("Hora: " + hour.getTime());
            binding.tvTemperature.setText("Temperatura: " + hour.getTemp_c() + "°C");
            binding.tvCondition.setText("Condición: " + hour.getCondition().getText());
            binding.tvHumidity.setText("Humedad: " + hour.getHumidity() + "%");
        }
    }
}
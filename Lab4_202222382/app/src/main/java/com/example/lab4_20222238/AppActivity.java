package com.example.lab4_20222238;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.lab4_20222238.databinding.ActivityAppBinding;
import com.example.lab4_20222238.fragments.DateFragment;
import com.example.lab4_20222238.fragments.ForecasterFragment;
import com.example.lab4_20222238.fragments.LocationFragment;

public class AppActivity extends AppCompatActivity {

    private ActivityAppBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            binding = ActivityAppBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            if (savedInstanceState == null) {
                loadFragment(new LocationFragment());
            }
            
            binding.btnLocations.setOnClickListener(v -> {
                loadFragment(new LocationFragment());
            });
            
            binding.btnPronostico.setOnClickListener(v -> {
                loadFragment(new ForecasterFragment());
            });
            
            binding.btnFuturo.setOnClickListener(v -> {
                loadFragment(new DateFragment());
            });
        } catch (Exception e) {
            Log.e("AppActivity", "Error en onCreate", e);
            finish();
        }
    }

    public void navigateToForecast(Bundle bundle) {
        // IA utilizada: claude sonnet 4
        // Prompt: La app se crashea con Navigation Component, necesito una forma alternativa de navegar entre fragments pasando datos
        // Comentario: La IA me mostró cómo usar FragmentManager en lugar de Navigation Component para evitar crashes.
        // Yo agregué el manejo de errores con try-catch y los logs para debugging cuando tuve problemas.
        ForecasterFragment forecasterFragment = new ForecasterFragment();
        forecasterFragment.setArguments(bundle);
        loadFragment(forecasterFragment);
    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.nav_host_fragment, fragment);
        fragmentTransaction.commit();
    }
}
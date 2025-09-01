package com.galaxy.candy.saga;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private Switch soundSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        soundSwitch = findViewById(R.id.switch_sound);
        Button backButton = findViewById(R.id.btn_back);
        
        // Load saved settings
        // For now, we'll just set a default value
        soundSwitch.setChecked(true);
        
        // Set listener for sound switch
        soundSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Save the setting
            // In a real app, you would save this to SharedPreferences
        });
        
        // Set listener for back button
        backButton.setOnClickListener(v -> finish());
    }
}
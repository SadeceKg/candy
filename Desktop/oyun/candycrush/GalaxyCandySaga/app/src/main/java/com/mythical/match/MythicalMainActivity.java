package com.mythical.match;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MythicalMainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mythical_main);

        Button playButton = findViewById(R.id.btn_play);
        Button storyButton = findViewById(R.id.btn_story);
        Button helpButton = findViewById(R.id.btn_help);

        playButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the game activity
                Intent intent = new Intent(MythicalMainActivity.this, MythicalGameActivity.class);
                startActivity(intent);
            }
        });

        storyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show story dialog or activity
                showStoryDialog();
            }
        });

        helpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Show help dialog or activity
                showHelpDialog();
            }
        });
    }

    private void showStoryDialog() {
        // In a full implementation, this would show a dialog with the game story
        // For now, we'll just show a toast or simple dialog
    }

    private void showHelpDialog() {
        // In a full implementation, this would show a dialog with game instructions
        // For now, we'll just show a toast or simple dialog
    }
}
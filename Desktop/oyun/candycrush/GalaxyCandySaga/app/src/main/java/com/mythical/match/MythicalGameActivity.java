package com.mythical.match;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MythicalGameActivity extends AppCompatActivity {

    private MythicalGameView gameView;
    private TextView scoreTextView;
    private Button pauseButton;
    private boolean isPaused = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mythical_game);

        gameView = findViewById(R.id.mythical_game_view);
        scoreTextView = findViewById(R.id.score_text_view);
        pauseButton = findViewById(R.id.pause_button);

        // Load sounds for the game
        gameView.loadSounds();

        // Set a listener to update the score
        gameView.setScoreUpdateListener(new MythicalGameView.OnScoreUpdateListener() {
            @Override
            public void onScoreUpdate(int score) {
                scoreTextView.setText("Kristal Enerjisi: " + score);
            }
        });

        // Set up pause button
        pauseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                togglePause();
            }
        });
    }

    private void togglePause() {
        isPaused = !isPaused;
        if (isPaused) {
            pauseButton.setText("Devam");
            // Pause the game loop
            gameView.pauseGame();
        } else {
            pauseButton.setText("Duraklat");
            // Resume the game loop
            gameView.resumeGame();
        }
    }
}
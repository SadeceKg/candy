package com.galaxy.candy.saga;

import android.media.SoundPool;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity {

    private GameView gameView;
    private TextView scoreTextView;
    private Button pauseButton;
    private boolean isPaused = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        gameView = findViewById(R.id.game_view);
        scoreTextView = findViewById(R.id.score_text_view);
        pauseButton = findViewById(R.id.pause_button);

        // Load sounds for the game
        gameView.loadSounds();

        // Set a listener to update the score
        gameView.setScoreUpdateListener(new GameView.OnScoreUpdateListener() {
            @Override
            public void onScoreUpdate(int score) {
                scoreTextView.setText("Score: " + score);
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
            pauseButton.setText("Resume");
            // Pause the game loop
            gameView.pauseGame();
        } else {
            pauseButton.setText("Pause");
            // Resume the game loop
            gameView.resumeGame();
        }
    }
}
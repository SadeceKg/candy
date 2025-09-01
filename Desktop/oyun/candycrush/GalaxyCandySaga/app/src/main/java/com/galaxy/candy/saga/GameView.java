package com.galaxy.candy.saga;

import android.animation.AnimatorInflater;
import android.animation.AnimatorSet;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.media.SoundPool;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameView extends View {

    // Game board dimensions
    private static final int GRID_SIZE = 8;
    private int cellSize;
    private int[][] candyGrid = new int[GRID_SIZE][GRID_SIZE];
    private int[][] specialCandyGrid = new int[GRID_SIZE][GRID_SIZE]; // 0 = normal, 1 = striped, 2 = wrapped
    private List<Drawable> candyDrawables = new ArrayList<>();
    private Paint specialCandyPaint;
    private Random random = new Random();

    // Constants for candy types
    private static final int CANDY_RED = 0;
    private static final int CANDY_BLUE = 1;
    private static final int CANDY_GREEN = 2;
    private static final int CANDY_YELLOW = 3;
    private static final int CANDY_PURPLE = 4;
    
    // Constants for special candies
    private static final int NORMAL_CANDY = 0;
    private static final int STRIPED_CANDY = 1;
    private static final int WRAPPED_CANDY = 2;

    // Sound effects
    private SoundPool soundPool;
    private int swapSound;
    private int matchSound;
    private int clearSound;

    // Game state
    private int score = 0;
    private OnScoreUpdateListener scoreUpdateListener;
    private boolean isPaused = false;

    // Candy selection and swapping
    private int selectedRow = -1;
    private int selectedCol = -1;
    private float startX, startY;

    // Handler for game loop
    private Handler handler = new Handler();
    private Runnable gameLoop = new Runnable() {
        @Override
        public void run() {
            if (!isPaused) {
                // Game logic executed periodically
                findAndClearMatches();
                applyGravity();
                fillEmptyCells();
                invalidate(); // Redraw the view
            }
            handler.postDelayed(this, 100); // Loop every 100ms
        }
    };

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // Initialize sound pool
        soundPool = new SoundPool.Builder().setMaxStreams(5).build();
        
        // Initialize special candy paint
        specialCandyPaint = new Paint();
        specialCandyPaint.setColor(Color.WHITE);
        specialCandyPaint.setStyle(Paint.Style.STROKE);
        specialCandyPaint.setStrokeWidth(5);

        // Load candy drawables
        candyDrawables.add(ContextCompat.getDrawable(getContext(), R.drawable.candy_red));
        candyDrawables.add(ContextCompat.getDrawable(getContext(), R.drawable.candy_blue));
        candyDrawables.add(ContextCompat.getDrawable(getContext(), R.drawable.candy_green));
        candyDrawables.add(ContextCompat.getDrawable(getContext(), R.drawable.candy_yellow));
        candyDrawables.add(ContextCompat.getDrawable(getContext(), R.drawable.candy_purple));

        // Initialize the game board
        initializeGrid();
        handler.post(gameLoop);
    }

    private void initializeGrid() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                candyGrid[i][j] = random.nextInt(candyDrawables.size());
                specialCandyGrid[i][j] = NORMAL_CANDY;
            }
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        // Calculate cell size based on view dimensions
        cellSize = Math.min(w, h) / GRID_SIZE;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        // Draw the candies on the grid
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                int candyType = candyGrid[i][j];
                if (candyType != -1) {
                    Drawable candy = candyDrawables.get(candyType);
                    candy.setBounds(j * cellSize, i * cellSize, (j + 1) * cellSize, (i + 1) * cellSize);
                    candy.draw(canvas);
                    
                    // Draw special candy indicators
                    int specialType = specialCandyGrid[i][j];
                    if (specialType == STRIPED_CANDY) {
                        // Draw stripes
                        canvas.drawLine(j * cellSize, i * cellSize + cellSize/2, 
                                       (j + 1) * cellSize, i * cellSize + cellSize/2, 
                                       specialCandyPaint);
                    } else if (specialType == WRAPPED_CANDY) {
                        // Draw wrapped indicator
                        canvas.drawRect(j * cellSize + 5, i * cellSize + 5, 
                                       (j + 1) * cellSize - 5, (i + 1) * cellSize - 5, 
                                       specialCandyPaint);
                    }
                }
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        int col = (int) (x / cellSize);
        int row = (int) (y / cellSize);

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                // Select a candy
                selectedRow = row;
                selectedCol = col;
                startX = x;
                startY = y;
                break;
            case MotionEvent.ACTION_UP:
                // Handle swipe for swapping
                float endX = event.getX();
                float endY = event.getY();
                handleSwipe(startX, startY, endX, endY);
                break;
        }
        return true;
    }

    private void handleSwipe(float startX, float startY, float endX, float endY) {
        float dx = endX - startX;
        float dy = endY - startY;

        if (Math.abs(dx) > Math.abs(dy)) { // Horizontal swipe
            if (dx > cellSize / 2 && selectedCol < GRID_SIZE - 1) {
                swapCandies(selectedRow, selectedCol, selectedRow, selectedCol + 1);
            } else if (dx < -cellSize / 2 && selectedCol > 0) {
                swapCandies(selectedRow, selectedCol, selectedRow, selectedCol - 1);
            }
        } else { // Vertical swipe
            if (dy > cellSize / 2 && selectedRow < GRID_SIZE - 1) {
                swapCandies(selectedRow, selectedCol, selectedRow + 1, selectedCol);
            } else if (dy < -cellSize / 2 && selectedRow > 0) {
                swapCandies(selectedRow, selectedCol, selectedRow - 1, selectedCol);
            }
        }
    }

    private void swapCandies(int row1, int col1, int row2, int col2) {
        // Swap candy types
        int temp = candyGrid[row1][col1];
        candyGrid[row1][col1] = candyGrid[row2][col2];
        candyGrid[row2][col2] = temp;
        
        // Swap special candy types
        int tempSpecial = specialCandyGrid[row1][col1];
        specialCandyGrid[row1][col1] = specialCandyGrid[row2][col2];
        specialCandyGrid[row2][col2] = tempSpecial;
        
        invalidate();
        
        // Play swap sound
        playSwapSound();
        
        // Add animation
        animateSwap(row1, col1, row2, col2);
    }
    
    private void animateSwap(int row1, int col1, int row2, int col2) {
        // In a more complex implementation, we would animate the actual candy movement
        // For now, we'll just show a simple animation on the view
        try {
            AnimatorSet animatorSet = (AnimatorSet) AnimatorInflater.loadAnimator(
                getContext(), R.animator.swap_animation);
            animatorSet.setTarget(this);
            animatorSet.start();
        } catch (Exception e) {
            // Handle exception if animation fails
        }
    }

    private void findAndClearMatches() {
        boolean[][] toClear = new boolean[GRID_SIZE][GRID_SIZE];
        int clearedCount = 0;

        // Check for horizontal matches
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE - 2; j++) {
                int matchLength = 1;
                int candyType = candyGrid[i][j];
                
                // Count consecutive candies of the same type
                while (j + matchLength < GRID_SIZE && 
                       candyGrid[i][j + matchLength] == candyType && 
                       candyType != -1) {
                    matchLength++;
                }
                
                // If we have 3 or more in a row
                if (matchLength >= 3) {
                    // Mark candies for clearing
                    for (int k = 0; k < matchLength; k++) {
                        toClear[i][j + k] = true;
                    }
                    
                    // Create special candy if match is 4 or more
                    if (matchLength >= 4) {
                        // Create striped candy at the middle position
                        int middleCol = j + matchLength / 2;
                        specialCandyGrid[i][middleCol] = STRIPED_CANDY;
                    }
                    
                    // Skip the matched candies
                    j += matchLength - 1;
                }
            }
        }

        // Check for vertical matches
        for (int j = 0; j < GRID_SIZE; j++) {
            for (int i = 0; i < GRID_SIZE - 2; i++) {
                int matchLength = 1;
                int candyType = candyGrid[i][j];
                
                // Count consecutive candies of the same type
                while (i + matchLength < GRID_SIZE && 
                       candyGrid[i + matchLength][j] == candyType && 
                       candyType != -1) {
                    matchLength++;
                }
                
                // If we have 3 or more in a column
                if (matchLength >= 3) {
                    // Mark candies for clearing
                    for (int k = 0; k < matchLength; k++) {
                        toClear[i + k][j] = true;
                    }
                    
                    // Create special candy if match is 4 or more
                    if (matchLength >= 4) {
                        // Create striped candy at the middle position
                        int middleRow = i + matchLength / 2;
                        specialCandyGrid[middleRow][j] = STRIPED_CANDY;
                    }
                    
                    // Skip the matched candies
                    i += matchLength - 1;
                }
            }
        }

        // Clear matched candies
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (toClear[i][j]) {
                    candyGrid[i][j] = -1; // Mark as empty
                    specialCandyGrid[i][j] = NORMAL_CANDY; // Reset special candy status
                    clearedCount++;
                }
            }
        }

        if (clearedCount > 0) {
            updateScore(clearedCount * 10);
            // Play match sound when candies are cleared
            playClearSound();
        }
    }

    private void applyGravity() {
        for (int j = 0; j < GRID_SIZE; j++) {
            int emptyRow = -1;
            for (int i = GRID_SIZE - 1; i >= 0; i--) {
                if (candyGrid[i][j] == -1 && emptyRow == -1) {
                    emptyRow = i;
                } else if (candyGrid[i][j] != -1 && emptyRow != -1) {
                    candyGrid[emptyRow][j] = candyGrid[i][j];
                    specialCandyGrid[emptyRow][j] = specialCandyGrid[i][j];
                    candyGrid[i][j] = -1;
                    specialCandyGrid[i][j] = NORMAL_CANDY;
                    emptyRow--;
                }
            }
        }
    }

    private void fillEmptyCells() {
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (candyGrid[i][j] == -1) {
                    candyGrid[i][j] = random.nextInt(candyDrawables.size());
                    specialCandyGrid[i][j] = NORMAL_CANDY;
                }
            }
        }
    }

    private void updateScore(int points) {
        score += points;
        if (scoreUpdateListener != null) {
            scoreUpdateListener.onScoreUpdate(score);
        }
    }

    public void setScoreUpdateListener(OnScoreUpdateListener listener) {
        this.scoreUpdateListener = listener;
    }

    // Pause and resume methods
    public void pauseGame() {
        isPaused = true;
    }

    public void resumeGame() {
        isPaused = false;
    }

    // Methods to play sound effects
    public void playSwapSound() {
        if (swapSound != 0) {
            soundPool.play(swapSound, 1, 1, 0, 0, 1);
        }
    }

    public void playMatchSound() {
        if (matchSound != 0) {
            soundPool.play(matchSound, 1, 1, 0, 0, 1);
        }
    }

    public void playClearSound() {
        if (clearSound != 0) {
            soundPool.play(clearSound, 1, 1, 0, 0, 1);
        }
    }

    // Method to load sounds (to be called from Activity)
    public void loadSounds() {
        // Note: We need actual sound files in res/raw for this to work
        // swapSound = soundPool.load(getContext(), R.raw.swap_sound, 1);
        // matchSound = soundPool.load(getContext(), R.raw.match_sound, 1);
        // clearSound = soundPool.load(getContext(), R.raw.clear_sound, 1);
    }

    public interface OnScoreUpdateListener {
        void onScoreUpdate(int score);
    }
}
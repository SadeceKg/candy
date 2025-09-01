package com.mythical.match;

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

public class MythicalGameView extends View {

    // Game board dimensions
    private static final int GRID_SIZE = 8;
    private int cellSize;
    private char[][] elementGrid = new char[GRID_SIZE][GRID_SIZE];
    private int[][] specialElementGrid = new int[GRID_SIZE][GRID_SIZE]; // 0 = normal, 1 = Titan Fist, 2 = Dragon Breath
    private Paint elementPaint;
    private Paint specialElementPaint;
    private Random random = new Random();

    // Element types
    private static final char ELEMENT_FIRE = 'F';
    private static final char ELEMENT_WATER = 'W';
    private static final char ELEMENT_EARTH = 'E';
    private static final char ELEMENT_AIR = 'A';
    private static final char ELEMENT_LIGHT = 'L';
    private static final char ELEMENT_DARK = 'D';
    private static final char ELEMENT_DRAGON = 'G'; // Dragon Eye

    // Special elements
    private static final int NORMAL_ELEMENT = 0;
    private static final int TITAN_FIST = 1; // Created by 5 in a line
    private static final int DRAGON_BREATH = 2; // Created by L-shape or T-shape

    // Sound effects
    private SoundPool soundPool;
    private int swapSound;
    private int matchSound;
    private int clearSound;

    // Game state
    private int score = 0;
    private OnScoreUpdateListener scoreUpdateListener;
    private boolean isPaused = false;

    // Element selection and swapping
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

    public MythicalGameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // Initialize sound pool
        soundPool = new SoundPool.Builder().setMaxStreams(5).build();

        // Initialize paints
        elementPaint = new Paint();
        elementPaint.setAntiAlias(true);
        elementPaint.setStyle(Paint.Style.FILL);

        specialElementPaint = new Paint();
        specialElementPaint.setColor(Color.WHITE);
        specialElementPaint.setStyle(Paint.Style.STROKE);
        specialElementPaint.setStrokeWidth(5);

        // Initialize the game board
        initializeGrid();
        handler.post(gameLoop);
    }

    private void initializeGrid() {
        char[] elements = {ELEMENT_FIRE, ELEMENT_WATER, ELEMENT_EARTH, ELEMENT_AIR, ELEMENT_LIGHT, ELEMENT_DARK};
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                elementGrid[i][j] = elements[random.nextInt(elements.length)];
                specialElementGrid[i][j] = NORMAL_ELEMENT;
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
        // Draw the elements on the grid
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                char elementType = elementGrid[i][j];
                if (elementType != 0) {
                    // Set color based on element type
                    switch (elementType) {
                        case ELEMENT_FIRE:
                            elementPaint.setColor(Color.RED);
                            break;
                        case ELEMENT_WATER:
                            elementPaint.setColor(Color.BLUE);
                            break;
                        case ELEMENT_EARTH:
                            elementPaint.setColor(Color.GREEN);
                            break;
                        case ELEMENT_AIR:
                            elementPaint.setColor(Color.CYAN);
                            break;
                        case ELEMENT_LIGHT:
                            elementPaint.setColor(Color.YELLOW);
                            break;
                        case ELEMENT_DARK:
                            elementPaint.setColor(Color.MAGENTA);
                            break;
                        case ELEMENT_DRAGON:
                            elementPaint.setColor(Color.rgb(255, 165, 0)); // Orange
                            break;
                        default:
                            elementPaint.setColor(Color.GRAY);
                    }

                    // Draw element
                    float centerX = j * cellSize + cellSize / 2f;
                    float centerY = i * cellSize + cellSize / 2f;
                    float radius = cellSize / 2f - 5;
                    canvas.drawCircle(centerX, centerY, radius, elementPaint);

                    // Draw special element indicators
                    int specialType = specialElementGrid[i][j];
                    if (specialType == TITAN_FIST) {
                        // Draw cross for Titan Fist
                        canvas.drawLine(j * cellSize + 10, i * cellSize + cellSize/2, 
                                       (j + 1) * cellSize - 10, i * cellSize + cellSize/2, 
                                       specialElementPaint);
                        canvas.drawLine(j * cellSize + cellSize/2, i * cellSize + 10, 
                                       j * cellSize + cellSize/2, (i + 1) * cellSize - 10, 
                                       specialElementPaint);
                    } else if (specialType == DRAGON_BREATH) {
                        // Draw dragon breath indicator
                        canvas.drawRect(j * cellSize + 5, i * cellSize + 5, 
                                       (j + 1) * cellSize - 5, (i + 1) * cellSize - 5, 
                                       specialElementPaint);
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

        // Check bounds
        if (row < 0 || row >= GRID_SIZE || col < 0 || col >= GRID_SIZE) {
            return true;
        }

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                // Select an element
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
                swapElements(selectedRow, selectedCol, selectedRow, selectedCol + 1);
            } else if (dx < -cellSize / 2 && selectedCol > 0) {
                swapElements(selectedRow, selectedCol, selectedRow, selectedCol - 1);
            }
        } else { // Vertical swipe
            if (dy > cellSize / 2 && selectedRow < GRID_SIZE - 1) {
                swapElements(selectedRow, selectedCol, selectedRow + 1, selectedCol);
            } else if (dy < -cellSize / 2 && selectedRow > 0) {
                swapElements(selectedRow, selectedCol, selectedRow - 1, selectedCol);
            }
        }
    }

    private void swapElements(int row1, int col1, int row2, int col2) {
        // Swap element types
        char temp = elementGrid[row1][col1];
        elementGrid[row1][col1] = elementGrid[row2][col2];
        elementGrid[row2][col2] = temp;

        // Swap special element types
        int tempSpecial = specialElementGrid[row1][col1];
        specialElementGrid[row1][col1] = specialElementGrid[row2][col2];
        specialElementGrid[row2][col2] = tempSpecial;

        invalidate();
    }

    private void findAndClearMatches() {
        boolean[][] toClear = new boolean[GRID_SIZE][GRID_SIZE];
        int clearedCount = 0;

        // Check for horizontal matches
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE - 2; j++) {
                int matchLength = 1;
                char elementType = elementGrid[i][j];

                // Count consecutive elements of the same type
                while (j + matchLength < GRID_SIZE && 
                       elementGrid[i][j + matchLength] == elementType && 
                       elementType != 0) {
                    matchLength++;
                }

                // If we have 3 or more in a row
                if (matchLength >= 3) {
                    // Mark elements for clearing
                    for (int k = 0; k < matchLength; k++) {
                        toClear[i][j + k] = true;
                    }

                    // Create special elements
                    if (matchLength == 4) {
                        // Create special element at the middle position
                        int middleCol = j + matchLength / 2;
                        specialElementGrid[i][middleCol] = TITAN_FIST;
                    } else if (matchLength >= 5) {
                        // Create dragon element at the middle position
                        int middleCol = j + matchLength / 2;
                        elementGrid[i][middleCol] = ELEMENT_DRAGON;
                        specialElementGrid[i][middleCol] = DRAGON_BREATH;
                    }

                    // Skip the matched elements
                    j += matchLength - 1;
                }
            }
        }

        // Check for vertical matches
        for (int j = 0; j < GRID_SIZE; j++) {
            for (int i = 0; i < GRID_SIZE - 2; i++) {
                int matchLength = 1;
                char elementType = elementGrid[i][j];

                // Count consecutive elements of the same type
                while (i + matchLength < GRID_SIZE && 
                       elementGrid[i + matchLength][j] == elementType && 
                       elementType != 0) {
                    matchLength++;
                }

                // If we have 3 or more in a column
                if (matchLength >= 3) {
                    // Mark elements for clearing
                    for (int k = 0; k < matchLength; k++) {
                        toClear[i + k][j] = true;
                    }

                    // Create special elements
                    if (matchLength == 4) {
                        // Create special element at the middle position
                        int middleRow = i + matchLength / 2;
                        specialElementGrid[middleRow][j] = TITAN_FIST;
                    } else if (matchLength >= 5) {
                        // Create dragon element at the middle position
                        int middleRow = i + matchLength / 2;
                        elementGrid[middleRow][j] = ELEMENT_DRAGON;
                        specialElementGrid[middleRow][j] = DRAGON_BREATH;
                    }

                    // Skip the matched elements
                    i += matchLength - 1;
                }
            }
        }

        // Clear matched elements
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (toClear[i][j]) {
                    elementGrid[i][j] = 0; // Mark as empty
                    specialElementGrid[i][j] = NORMAL_ELEMENT; // Reset special element status
                    clearedCount++;
                }
            }
        }

        if (clearedCount > 0) {
            updateScore(clearedCount * 10);
        }
    }

    private void applyGravity() {
        for (int j = 0; j < GRID_SIZE; j++) {
            int emptyRow = -1;
            for (int i = GRID_SIZE - 1; i >= 0; i--) {
                if (elementGrid[i][j] == 0 && emptyRow == -1) {
                    emptyRow = i;
                } else if (elementGrid[i][j] != 0 && emptyRow != -1) {
                    elementGrid[emptyRow][j] = elementGrid[i][j];
                    specialElementGrid[emptyRow][j] = specialElementGrid[i][j];
                    elementGrid[i][j] = 0;
                    specialElementGrid[i][j] = NORMAL_ELEMENT;
                    emptyRow--;
                }
            }
        }
    }

    private void fillEmptyCells() {
        char[] elements = {ELEMENT_FIRE, ELEMENT_WATER, ELEMENT_EARTH, ELEMENT_AIR, ELEMENT_LIGHT, ELEMENT_DARK};
        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                if (elementGrid[i][j] == 0) {
                    elementGrid[i][j] = elements[random.nextInt(elements.length)];
                    specialElementGrid[i][j] = NORMAL_ELEMENT;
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
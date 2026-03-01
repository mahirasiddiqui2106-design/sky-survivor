package com.example.memorymatchfresh;

import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    FrameLayout gameArea;
    TextView player, startText, scoreText;

    Handler handler = new Handler();
    Random random = new Random();

    ArrayList<TextView> meteors = new ArrayList<>();

    boolean gameStarted = false;
    boolean gameOver = false;

    int score = 0;
    int meteorSpeed = 30;   // slightly slower for stability

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        gameArea = findViewById(R.id.gameArea);
        player = findViewById(R.id.player);
        startText = findViewById(R.id.startText);
        scoreText = findViewById(R.id.scoreText);

        gameArea.setOnTouchListener((v, event) -> {

            if (!gameStarted) {
                gameStarted = true;
                startText.setVisibility(View.GONE);
                startGameLoop();
                return true;
            }

            if (gameOver) return false;

            float newX = event.getX() - player.getWidth() / 2f;

            if (newX < 0) newX = 0;
            if (newX > gameArea.getWidth() - player.getWidth())
                newX = gameArea.getWidth() - player.getWidth();

            player.setX(newX);
            return true;
        });
    }

    private void startGameLoop() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {

                if (gameOver) return;

                updateGame();
                handler.postDelayed(this, 16);
            }
        }, 16);
    }

    private void updateGame() {

        // 🔥 Dynamic spawn rate (gets harder as score increases)
        int spawnRate = Math.max(20, 80 - score);
        // At start ~80
        // As score increases, spawnRate decreases
        // Minimum 20 (very hard)

        if (random.nextInt(spawnRate) == 0) {
            spawnMeteor();
        }

        for (int i = 0; i < meteors.size(); i++) {

            TextView meteor = meteors.get(i);

            int speed = (int) meteor.getTag();
            meteor.setY(meteor.getY() + speed);

            if (checkCollision(player, meteor)) {
                showGameOver();
                return;
            }

            if (meteor.getY() > gameArea.getHeight()) {
                gameArea.removeView(meteor);
                meteors.remove(i);
                i--;
                score++;
                scoreText.setText("Score: " + score);
            }
        }

        // 🔥 Increase falling speed gradually
        if (score % 10 == 0 && score > 0) {
            meteorSpeed = 10 + score / 5;
        }
    }

    private void spawnMeteor() {

        int width = gameArea.getWidth();
        if (width <= 200) return;

        // 🔥 Spawn 2–4 meteors at once
        int numberOfMeteors = 2 + random.nextInt(3);

        for (int i = 0; i < numberOfMeteors; i++) {

            TextView meteor = new TextView(this);
            meteor.setText("☄️");
            meteor.setTextSize(35 + random.nextInt(10)); // random size

            float randomX = random.nextInt(width - 150);
            meteor.setX(randomX);
            meteor.setY(-150);

            // 🔥 Tag each meteor with its own falling speed
            int individualSpeed = 15 + random.nextInt(10);
            meteor.setTag(individualSpeed);

            gameArea.addView(meteor);
            meteors.add(meteor);
        }
    }

    // PURE CENTER-BASED COLLISION
    private boolean checkCollision(View rocket, View meteor) {

        float rocketX = rocket.getX();
        float rocketY = rocket.getY();

        float meteorX = meteor.getX();
        float meteorY = meteor.getY();

        float rocketSize = 80f;   // matches your XML
        float meteorSize = 80f;   // safe square hitbox

        return rocketX < meteorX + meteorSize &&
                rocketX + rocketSize > meteorX &&
                rocketY < meteorY + meteorSize &&
                rocketY + rocketSize > meteorY;
    }

    private void showGameOver() {

        gameOver = true;

        TextView overlay = new TextView(this);
        overlay.setText("GAME OVER\nScore: " + score + "\nTap to Restart");
        overlay.setTextSize(26);
        overlay.setGravity(android.view.Gravity.CENTER);
        overlay.setBackgroundColor(0xAA000000);

        overlay.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));

        gameArea.addView(overlay);
        gameArea.setOnClickListener(v -> recreate());
    }
}
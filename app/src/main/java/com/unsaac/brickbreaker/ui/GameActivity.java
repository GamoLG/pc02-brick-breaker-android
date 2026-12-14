package com.unsaac.brickbreaker.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.unsaac.brickbreaker.core.GameGLSurfaceView;
import com.unsaac.brickbreaker.engine.GameEngine;
import com.unsaac.brickbreaker.engine.LevelGenerator;
import com.unsaac.brickbreaker.managers.ScoreManager;
import com.unsaac.brickbreaker.managers.SoundManager;

public class GameActivity extends AppCompatActivity implements GameEngine.GameListener {
    private GameGLSurfaceView glView;
    private SoundManager soundManager;
    private TextView hudText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String diffName = getIntent().getStringExtra("DIFFICULTY");
        LevelGenerator.Difficulty difficulty = LevelGenerator.Difficulty.MEDIO;
        if (diffName != null) {
            try {
                difficulty = LevelGenerator.Difficulty.valueOf(diffName);
            } catch (IllegalArgumentException ignored) {
            }
        }

        // 1. Inicializar primero la vista y el HUD para evitar NullPointerException
        FrameLayout container = new FrameLayout(this);

        hudText = new TextView(this);
        hudText.setTextColor(Color.WHITE);
        hudText.setTextSize(14f);
        hudText.setPadding(32, 48, 32, 16);
        hudText.setBackgroundColor(Color.parseColor("#66000000"));
        hudText.setText("Puntos: 0  |  Vidas: 3  |  Nivel: 1\nPower-Up: Ninguno");

        // 2. Inicializar motores después de que hudText ya existe
        soundManager = new SoundManager();
        ScoreManager scoreManager = new ScoreManager(this);
        GameEngine engine = new GameEngine(difficulty, scoreManager, soundManager, this);

        glView = new GameGLSurfaceView(this, engine);
        container.addView(glView);
        container.addView(hudText);

        setContentView(container);
    }

    @Override
    public void onHudUpdated(int score, int lives, int level, String activePowerUp) {
        if (hudText == null) return;
        runOnUiThread(() -> {
            if (hudText != null) {
                hudText.setText(
                        "Puntos: " + score + "  |  Vidas: " + lives + "  |  Nivel: " + level + "\nPower-Up: " + activePowerUp
                );
            }
        });
    }

    @Override
    public void onGameOver(int finalScore, boolean isNewRecord) {
        runOnUiThread(() -> {
            if (!isFinishing()) {
                new AlertDialog.Builder(this)
                        .setCancelable(false)
                        .setTitle(isNewRecord ? "¡NUEVO RÉCORD!" : "FIN DE LA PARTIDA")
                        .setMessage("Puntuación final: " + finalScore + " pts")
                        .setPositiveButton("Volver al Menú", (d, w) -> finish())
                        .show();
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (glView != null) glView.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (glView != null) glView.onResume();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (soundManager != null) soundManager.release();
    }
}
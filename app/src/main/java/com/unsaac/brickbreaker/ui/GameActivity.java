package com.unsaac.brickbreaker.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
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
    private GameEngine engine;
    private ScoreManager scoreManager;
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

        FrameLayout container = new FrameLayout(this);

        // Barra superior HUD (Texto + Botón Audio + Botón Pausa/Salir)
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(Color.parseColor("#88000000"));
        topBar.setPadding(24, 36, 16, 16);

        hudText = new TextView(this);
        hudText.setTextColor(Color.WHITE);
        hudText.setTextSize(13f);
        hudText.setText("Puntos: 0  |  Vidas: 3  |  Nivel: 1\nPower-Up: Ninguno");
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        );
        topBar.addView(hudText, textParams);

        soundManager = new SoundManager();
        scoreManager = new ScoreManager(this);
        engine = new GameEngine(difficulty, scoreManager, soundManager, this);

        Button btnMute = new Button(this);
        btnMute.setText("🔊");
        btnMute.setTextSize(14f);
        btnMute.setBackgroundColor(Color.TRANSPARENT);
        btnMute.setTextColor(Color.WHITE);
        btnMute.setOnClickListener(v -> {
            boolean muted = soundManager.toggleMute();
            btnMute.setText(muted ? "🔇" : "🔊");
        });
        topBar.addView(btnMute, new LinearLayout.LayoutParams(120, 110));

        Button btnPause = new Button(this);
        btnPause.setText("⏸");
        btnPause.setTextSize(15f);
        btnPause.setBackgroundColor(Color.parseColor("#33FFFFFF"));
        btnPause.setTextColor(Color.WHITE);
        btnPause.setOnClickListener(v -> showPauseMenu());
        topBar.addView(btnPause, new LinearLayout.LayoutParams(120, 110));

        glView = new GameGLSurfaceView(this, engine);
        container.addView(glView);
        container.addView(topBar, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        ));

        setContentView(container);

        // Capturar gesto/botón atrás de Android para pausar en vez de cerrar de golpe
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showPauseMenu();
            }
        });
    }

    private void showPauseMenu() {
        if (engine == null || engine.gameOver || isFinishing()) return;
        engine.setPaused(true);

        StyledDialog.create(
                this,
                "JUEGO EN PAUSA",
                "Puntuación actual: " + engine.score + " pts\nNivel: " + engine.level + "  |  Vidas: " + engine.lives,
                Color.parseColor("#29B6F6"),
                false,
                new StyledDialog.ActionItem(
                        "Continuar partida",
                        Color.parseColor("#0288D1"),
                        () -> engine.setPaused(false)
                ),
                new StyledDialog.ActionItem(
                        "Guardar récord y salir",
                        Color.parseColor("#2E7D32"),
                        () -> {
                            scoreManager.saveIfHighScore(engine.score);
                            finish();
                        }
                ),
                new StyledDialog.ActionItem(
                        "Salir sin guardar",
                        Color.parseColor("#C62828"),
                        this::finish
                )
        ).show();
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
                int accent = isNewRecord ? Color.parseColor("#FFD54F") : Color.parseColor("#EF5350");
                String title = isNewRecord ? "¡NUEVO RÉCORD!" : "FIN DE LA PARTIDA";
                String msg = "Puntuación final: " + finalScore + " pts" +
                        (isNewRecord ? "\n¡Has superado la puntuación máxima!" : "");

                StyledDialog.create(
                        this,
                        title,
                        msg,
                        accent,
                        false,
                        new StyledDialog.ActionItem(
                                "Volver al menú",
                                Color.parseColor("#D32F2F"),
                                this::finish
                        )
                ).show();
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (engine != null && !engine.gameOver) engine.setPaused(true);
        if (soundManager != null) soundManager.stopMusic();
        if (glView != null) glView.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (glView != null) glView.onResume();
        if (soundManager != null) soundManager.startMusic();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (soundManager != null) soundManager.release();
    }
}
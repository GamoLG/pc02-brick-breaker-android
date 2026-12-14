package com.unsaac.brickbreaker.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.unsaac.brickbreaker.engine.LevelGenerator;
import com.unsaac.brickbreaker.managers.ScoreManager;

public class MainActivity extends AppCompatActivity {
    private TextView tvHighScore;
    private ScoreManager scoreManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        scoreManager = new ScoreManager(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.parseColor("#111726"));
        root.setPadding(64, 64, 64, 64);

        TextView title = new TextView(this);
        title.setText("BRICK BREAKER\nOPENGL ES 2.0");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28f);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        tvHighScore = new TextView(this);
        tvHighScore.setTextColor(Color.parseColor("#FFD54F"));
        tvHighScore.setTextSize(18f);
        tvHighScore.setGravity(Gravity.CENTER);
        tvHighScore.setPadding(0, 32, 0, 48);
        root.addView(tvHighScore);

        TextView diffLabel = new TextView(this);
        diffLabel.setText("Dificultad del Generador Aleatorio:");
        diffLabel.setTextColor(Color.LTGRAY);
        diffLabel.setTextSize(15f);
        root.addView(diffLabel);

        int idFacil = View.generateViewId();
        int idMedio = View.generateViewId();
        int idDificil = View.generateViewId();

        RadioGroup rg = new RadioGroup(this);
        RadioButton rbFacil = new RadioButton(this);
        rbFacil.setText("Fácil");
        rbFacil.setTextColor(Color.WHITE);
        rbFacil.setId(idFacil);

        RadioButton rbMedio = new RadioButton(this);
        rbMedio.setText("Medio");
        rbMedio.setTextColor(Color.WHITE);
        rbMedio.setId(idMedio);

        RadioButton rbDificil = new RadioButton(this);
        rbDificil.setText("Difícil");
        rbDificil.setTextColor(Color.WHITE);
        rbDificil.setId(idDificil);

        rg.addView(rbFacil);
        rg.addView(rbMedio);
        rg.addView(rbDificil);
        rg.check(idMedio);
        rg.setPadding(0, 12, 0, 40);
        root.addView(rg);

        Button btnPlay = new Button(this);
        btnPlay.setText("JUGAR PARTIDA");
        btnPlay.setBackgroundColor(Color.parseColor("#E53935"));
        btnPlay.setTextColor(Color.WHITE);
        btnPlay.setOnClickListener(v -> {
            LevelGenerator.Difficulty diff = LevelGenerator.Difficulty.MEDIO;
            int id = rg.getCheckedRadioButtonId();
            if (id == idFacil) diff = LevelGenerator.Difficulty.FACIL;
            else if (id == idDificil) diff = LevelGenerator.Difficulty.DIFICIL;

            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("DIFFICULTY", diff.name());
            startActivity(intent);
        });
        root.addView(btnPlay);

        Button btnTutorial = new Button(this);
        btnTutorial.setText("TUTORIAL Y CONTROLES");
        btnTutorial.setOnClickListener(v -> showTutorialDialog());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.topMargin = 24;
        root.addView(btnTutorial, lp);

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvHighScore.setText("Puntuación Máxima: " + scoreManager.getHighScore() + " pts");
    }

    private void showTutorialDialog() {
        String tutorialText =
                "• Lanzar y mover: Toca para lanzar la pelota y desliza el dedo para mover la paleta.\n\n" +
                        "• Tipos de ladrillos:\n" +
                        "  - Celeste/Azul: 1 golpe (100 pts).\n" +
                        "  - Gris (Granito): 2 golpes (200 pts).\n" +
                        "  - Rojo (Explosivo): Detona bloques cercanos.\n\n" +
                        "• Cápsulas Power-Up / Down:\n" +
                        "  - Verde: Multiball (3 pelotas).\n" +
                        "  - Azul: Paleta expandida.\n" +
                        "  - Morado: Power-Down (Paleta corta).\n" +
                        "  - Naranja: Bola de fuego penetrante.\n\n" +
                        "• Bumpers Pinball (Modo Difícil): Discos centrales que impulsan la pelota y suman +50 pts.";

        StyledDialog.create(
                this,
                "TUTORIAL Y CONTROLES",
                tutorialText,
                Color.parseColor("#FFB300"),
                true,
                new StyledDialog.ActionItem(
                        "ENTENDIDO",
                        Color.parseColor("#D97706"),
                        null
                )
        ).show();
    }
}
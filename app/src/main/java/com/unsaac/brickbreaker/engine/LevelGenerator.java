package com.unsaac.brickbreaker.engine;

import com.unsaac.brickbreaker.model.Brick;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LevelGenerator {
    public enum Difficulty {
        FACIL,
        MEDIO,
        DIFICIL
    }

    public static List<Brick> generateRandomLevel(int levelNumber, Difficulty difficulty, float worldWidth, float worldHeight) {
        List<Brick> bricks = new ArrayList<>();
        Random rng = new Random();

        int rows;
        int cols = 8;
        float graniteProb;
        float explosiveProb;
        float emptyProb;

        switch (difficulty) {
            case FACIL:
                rows = Math.min(4 + levelNumber / 2, 6);
                graniteProb = 0.12f;
                explosiveProb = 0.12f;
                emptyProb = 0.22f;
                break;
            case MEDIO:
                rows = Math.min(5 + levelNumber / 2, 8);
                graniteProb = 0.25f;
                explosiveProb = 0.15f;
                emptyProb = 0.15f;
                break;
            default: // DIFICIL
                rows = Math.min(7 + levelNumber / 2, 10);
                graniteProb = 0.40f;
                explosiveProb = 0.18f;
                emptyProb = 0.08f;
                break;
        }

        float marginX = 3f;
        float spacing = 1.2f;
        float totalSpacing = spacing * (cols - 1);
        float brickWidth = (worldWidth - 2 * marginX - totalSpacing) / cols;
        float brickHeight = 4.2f;
        float startY = worldHeight - 20f;

        // Generación simétrica horizontal para estética arcade
        int halfCols = (cols + 1) / 2;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < halfCols; c++) {
                float roll = rng.nextFloat();
                if (roll < emptyProb) continue;

                Brick.Type type = Brick.Type.NORMAL;
                float typeRoll = rng.nextFloat();
                if (typeRoll < explosiveProb) {
                    type = Brick.Type.EXPLOSIVE;
                } else if (typeRoll < explosiveProb + graniteProb) {
                    type = Brick.Type.GRANITE;
                }

                int mirrorCol = cols - 1 - c;
                float leftX = marginX + c * (brickWidth + spacing);
                float topY = startY - r * (brickHeight + spacing);
                bricks.add(new Brick(leftX, topY, brickWidth, brickHeight, r, c, type));

                if (mirrorCol != c) {
                    float rightX = marginX + mirrorCol * (brickWidth + spacing);
                    bricks.add(new Brick(rightX, topY, brickWidth, brickHeight, r, mirrorCol, type));
                }
            }
        }
        return bricks;
    }
}
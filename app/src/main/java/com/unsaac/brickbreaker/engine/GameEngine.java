package com.unsaac.brickbreaker.engine;

import com.unsaac.brickbreaker.managers.ScoreManager;
import com.unsaac.brickbreaker.managers.SoundManager;
import com.unsaac.brickbreaker.model.Ball;
import com.unsaac.brickbreaker.model.Brick;
import com.unsaac.brickbreaker.model.Paddle;
import com.unsaac.brickbreaker.model.Particle;
import com.unsaac.brickbreaker.model.PowerUp;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GameEngine {
    public interface GameListener {
        void onHudUpdated(int score, int lives, int level, String activePowerUp);
        void onGameOver(int finalScore, boolean isNewRecord);
    }

    public static class Bumper {
        public float x, y, radius;
        public Bumper(float x, float y, float radius) {
            this.x = x;
            this.y = y;
            this.radius = radius;
        }
    }

    public static final float WORLD_WIDTH = 100f;
    public static final float WORLD_HEIGHT = 160f;

    public final Paddle paddle;
    public final List<Ball> balls = new ArrayList<>();
    public final List<Brick> bricks = new ArrayList<>();
    public final List<PowerUp> powerUps = new ArrayList<>();
    public final List<Particle> particles = new ArrayList<>();
    public final List<Bumper> bumpers = new ArrayList<>();

    private final LevelGenerator.Difficulty difficulty;
    private final ScoreManager scoreManager;
    private final SoundManager soundManager;
    private final GameListener listener;
    private final Random rng = new Random();

    public int score = 0;
    public int lives = 3;
    public int level = 1;
    public boolean gameOver = false;
    public boolean paused = false;

    private float powerUpTimer = 0f;
    private String activePowerLabel = "Ninguno";
    private float movingRowDir = 1f;

    public GameEngine(LevelGenerator.Difficulty difficulty, ScoreManager scoreManager, SoundManager soundManager, GameListener listener) {
        this.difficulty = difficulty;
        this.scoreManager = scoreManager;
        this.soundManager = soundManager;
        this.listener = listener;
        this.paddle = new Paddle(WORLD_WIDTH);
        loadLevel();
        resetBallOnPaddle();
        notifyHud();
    }

    public synchronized void setPaused(boolean paused) {
        this.paused = paused;
    }

    private float getBaseBallSpeed() {
        switch (difficulty) {
            case FACIL: return 72f + (level - 1) * 4f;
            case MEDIO: return 88f + (level - 1) * 5f;
            default: return 105f + (level - 1) * 6f;
        }
    }

    private void loadLevel() {
        bricks.clear();
        powerUps.clear();
        bumpers.clear();
        bricks.addAll(LevelGenerator.generateRandomLevel(level, difficulty, WORLD_WIDTH, WORLD_HEIGHT));

        // Bumpers tipo Pinball: exclusivos del modo Difícil
        if (difficulty == LevelGenerator.Difficulty.DIFICIL) {
            bumpers.add(new Bumper(28f, 68f, 3.6f));
            bumpers.add(new Bumper(72f, 68f, 3.6f));
        }
    }

    private void resetBallOnPaddle() {
        balls.clear();
        paddle.setExpanded(false, WORLD_WIDTH);
        powerUpTimer = 0f;
        activePowerLabel = "Ninguno";
        balls.add(new Ball(paddle.x + paddle.width / 2f, paddle.y + 2.2f));
    }

    public synchronized void onTouchMove(float normalizedX) {
        if (gameOver || paused) return;
        float worldX = normalizedX * WORLD_WIDTH;
        paddle.moveToCenterX(worldX, WORLD_WIDTH);
        for (Ball b : balls) {
            if (!b.launched) {
                b.x = paddle.x + paddle.width / 2f;
            }
        }
    }

    public synchronized void onTouchTap() {
        if (gameOver || paused) return;
        float speed = getBaseBallSpeed();
        for (Ball b : balls) {
            if (!b.launched) {
                b.launch(speed);
                soundManager.playBounce();
            }
        }
    }

    public synchronized void update(float dt) {
        if (gameOver || paused) return;
        if (dt > 0.05f) dt = 0.05f;

        // Temporizador de Power-Ups / Power-Downs activos
        if (powerUpTimer > 0f) {
            powerUpTimer -= dt;
            if (powerUpTimer <= 0f) {
                paddle.setExpanded(false, WORLD_WIDTH);
                for (Ball b : balls) b.fireMode = false;
                activePowerLabel = "Ninguno";
                notifyHud();
            }
        }

        // Bloques móviles (la última fila oscila horizontalmente)
        int maxRow = 0;
        for (Brick br : bricks) {
            if (!br.destroyed && br.row > maxRow) maxRow = br.row;
        }
        if (maxRow > 0) {
            float moveSpeed = 14f * dt * movingRowDir;
            boolean hitEdge = false;
            for (Brick br : bricks) {
                if (!br.destroyed && br.row == maxRow) {
                    if (br.x + moveSpeed < 2f || br.x + br.width + moveSpeed > WORLD_WIDTH - 2f) {
                        hitEdge = true;
                        break;
                    }
                }
            }
            if (hitEdge) {
                movingRowDir = -movingRowDir;
            } else {
                for (Brick br : bricks) {
                    if (!br.destroyed && br.row == maxRow) {
                        br.x += moveSpeed;
                    }
                }
            }
        }

        // Actualizar partículas
        Iterator<Particle> pIt = particles.iterator();
        while (pIt.hasNext()) {
            Particle p = pIt.next();
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.life -= dt;
            if (p.life <= 0f) pIt.remove();
        }

        // Actualizar Power-Ups / Power-Downs que caen
        Iterator<PowerUp> puIt = powerUps.iterator();
        while (puIt.hasNext()) {
            PowerUp pu = puIt.next();
            pu.y += pu.vy * dt;
            if (pu.y - pu.height <= paddle.y && pu.y >= paddle.y - paddle.height &&
                    pu.x + pu.width >= paddle.x && pu.x <= paddle.x + paddle.width) {
                applyPowerUp(pu.kind);
                puIt.remove();
            } else if (pu.y < 0f) {
                puIt.remove();
            }
        }

        // Actualizar pelotas
        Iterator<Ball> bIt = balls.iterator();
        while (bIt.hasNext()) {
            Ball b = bIt.next();
            if (!b.launched) continue;

            b.x += b.vx * dt;
            b.y += b.vy * dt;

            // Rebote paredes izquierda/derecha
            if (b.x - b.radius <= 0f) {
                b.x = b.radius;
                b.vx = Math.abs(b.vx);
                soundManager.playBounce();
            } else if (b.x + b.radius >= WORLD_WIDTH) {
                b.x = WORLD_WIDTH - b.radius;
                b.vx = -Math.abs(b.vx);
                soundManager.playBounce();
            }

            // Rebote pared superior
            if (b.y + b.radius >= WORLD_HEIGHT) {
                b.y = WORLD_HEIGHT - b.radius;
                b.vy = -Math.abs(b.vy);
                soundManager.playBounce();
            }

            // Rebote contra Bumpers de Pinball (Boosters)
            for (Bumper bmp : bumpers) {
                float dx = b.x - bmp.x;
                float dy = b.y - bmp.y;
                float dist = (float) Math.hypot(dx, dy);
                float minDist = b.radius + bmp.radius;
                if (dist > 0f && dist < minDist) {
                    float nx = dx / dist;
                    float ny = dy / dist;
                    float speed = Math.min((float) Math.hypot(b.vx, b.vy) * 1.08f, 145f);
                    b.vx = nx * speed;
                    b.vy = ny * speed;
                    b.x = bmp.x + nx * (minDist + 0.2f);
                    b.y = bmp.y + ny * (minDist + 0.2f);
                    score += 50;
                    soundManager.playPowerUp();
                    spawnParticles(bmp.x, bmp.y, new float[]{0.95f, 0.30f, 0.85f, 1.0f});
                    notifyHud();
                }
            }

            // Rebote contra paleta
            if (b.vy < 0f &&
                    b.y - b.radius <= paddle.y &&
                    b.y + b.radius >= paddle.y - paddle.height &&
                    b.x >= paddle.x - b.radius &&
                    b.x <= paddle.x + paddle.width + b.radius) {
                float hitOffset = ((b.x - paddle.x) / paddle.width) - 0.5f;
                float speed = (float) Math.hypot(b.vx, b.vy);
                double angle = hitOffset * (Math.PI * 0.72);
                b.vx = (float) (speed * Math.sin(angle));
                b.vy = (float) (speed * Math.cos(angle));
                b.y = paddle.y + b.radius;
                soundManager.playBounce();
            }

            // Colisión contra ladrillos
            checkBrickCollisions(b);

            // Pérdida de pelota en borde inferior
            if (b.y + b.radius < 0f) {
                bIt.remove();
            }
        }

        if (balls.isEmpty()) {
            lives--;
            soundManager.playLoseLife();
            notifyHud();
            if (lives <= 0) {
                gameOver = true;
                boolean record = scoreManager.saveIfHighScore(score);
                listener.onGameOver(score, record);
                return;
            } else {
                resetBallOnPaddle();
            }
        }

        // Verificar si se completó el nivel
        boolean remaining = false;
        for (Brick br : bricks) {
            if (!br.destroyed) {
                remaining = true;
                break;
            }
        }
        if (!remaining) {
            level++;
            score += 500;
            loadLevel();
            resetBallOnPaddle();
            notifyHud();
        }
    }

    private void checkBrickCollisions(Ball b) {
        for (Brick br : bricks) {
            if (br.destroyed) continue;

            float closestX = Math.max(br.x, Math.min(b.x, br.x + br.width));
            float closestY = Math.max(br.y - br.height, Math.min(b.y, br.y));
            float dx = b.x - closestX;
            float dy = b.y - closestY;

            if (dx * dx + dy * dy <= b.radius * b.radius) {
                if (!b.fireMode) {
                    if (Math.abs(dx) > Math.abs(dy)) {
                        b.vx = -b.vx;
                    } else {
                        b.vy = -b.vy;
                    }
                }
                damageBrick(br);
                break;
            }
        }
    }

    private void damageBrick(Brick br) {
        if (br.destroyed) return;
        br.hp--;
        if (br.hp <= 0) {
            br.destroyed = true;
            score += (br.type == Brick.Type.GRANITE) ? 200 : 100;
            spawnParticles(br.x + br.width / 2f, br.y - br.height / 2f, br.getColor());

            if (br.type == Brick.Type.EXPLOSIVE) {
                soundManager.playExplosion();
                triggerExplosion(br);
            } else {
                soundManager.playBrickHit();
                if (rng.nextFloat() < 0.25f) {
                    PowerUp.Kind[] kinds = PowerUp.Kind.values();
                    powerUps.add(new PowerUp(br.x + br.width / 2f, br.y - br.height, kinds[rng.nextInt(kinds.length)]));
                }
            }
        } else {
            soundManager.playBounce();
        }
        notifyHud();
    }

    private void triggerExplosion(Brick center) {
        for (Brick neighbor : bricks) {
            if (!neighbor.destroyed &&
                    Math.abs(neighbor.row - center.row) <= 1 &&
                    Math.abs(neighbor.col - center.col) <= 1) {
                neighbor.destroyed = true;
                score += 150;
                spawnParticles(neighbor.x + neighbor.width / 2f, neighbor.y - neighbor.height / 2f, neighbor.getColor());
            }
        }
    }

    private void applyPowerUp(PowerUp.Kind kind) {
        soundManager.playPowerUp();
        score += 150;
        switch (kind) {
            case MULTIBALL:
                if (!balls.isEmpty()) {
                    Ball ref = balls.get(0);
                    Ball extra1 = new Ball(ref.x, ref.y);
                    extra1.launched = true;
                    extra1.vx = -Math.abs(ref.vx);
                    extra1.vy = Math.abs(ref.vy);
                    Ball extra2 = new Ball(ref.x, ref.y);
                    extra2.launched = true;
                    extra2.vx = Math.abs(ref.vx) * 0.8f;
                    extra2.vy = Math.abs(ref.vy);
                    balls.add(extra1);
                    balls.add(extra2);
                }
                activePowerLabel = "Multiball x3";
                break;
            case EXPAND_PADDLE:
                paddle.setExpanded(true, WORLD_WIDTH);
                powerUpTimer = 12f;
                activePowerLabel = "Paleta Grande";
                break;
            case SHRINK_PADDLE:
                paddle.setShrunk(WORLD_WIDTH);
                powerUpTimer = 10f;
                activePowerLabel = "Power-Down: Paleta Corta";
                break;
            case FIRE_BALL:
                for (Ball b : balls) b.fireMode = true;
                powerUpTimer = 9f;
                activePowerLabel = "Bola de Fuego";
                break;
        }
        notifyHud();
    }

    private void spawnParticles(float cx, float cy, float[] color) {
        for (int i = 0; i < 8; i++) {
            double angle = (2 * Math.PI * i) / 8.0;
            float speed = 15f + rng.nextFloat() * 20f;
            particles.add(new Particle(cx, cy, (float) (Math.cos(angle) * speed), (float) (Math.sin(angle) * speed), color));
        }
    }

    private void notifyHud() {
        listener.onHudUpdated(score, lives, level, activePowerLabel);
    }
}
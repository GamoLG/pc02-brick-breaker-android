package com.unsaac.brickbreaker.core;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import com.unsaac.brickbreaker.engine.GameEngine;
import com.unsaac.brickbreaker.model.Ball;
import com.unsaac.brickbreaker.model.Brick;
import com.unsaac.brickbreaker.model.Particle;
import com.unsaac.brickbreaker.model.PowerUp;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class GameRenderer implements GLSurfaceView.Renderer {
    private final GameEngine engine;
    private ShapeRenderer renderer;
    private final float[] mvpMatrix = new float[16];
    private long lastFrameTime;

    public GameRenderer(GameEngine engine) {
        this.engine = engine;
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES20.glClearColor(0.07f, 0.09f, 0.14f, 1.0f);
        ShaderProgram shader = new ShaderProgram();
        renderer = new ShapeRenderer(shader);
        lastFrameTime = System.nanoTime();
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        GLES20.glViewport(0, 0, width, height);
        Matrix.orthoM(mvpMatrix, 0, 0f, GameEngine.WORLD_WIDTH, 0f, GameEngine.WORLD_HEIGHT, -1f, 1f);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        long now = System.nanoTime();
        float dt = (now - lastFrameTime) / 1_000_000_000f;
        lastFrameTime = now;

        engine.update(dt);

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);

        synchronized (engine) {
            // 1. Ladrillos
            for (Brick b : engine.bricks) {
                if (!b.destroyed) {
                    renderer.drawRect(b.x, b.y, b.width, b.height, b.getColor(), mvpMatrix);
                }
            }

            // 2. Power-Ups
            for (PowerUp pu : engine.powerUps) {
                renderer.drawRect(pu.x, pu.y, pu.width, pu.height, pu.getColor(), mvpMatrix);
            }

            // 3. Partículas
            for (Particle p : engine.particles) {
                renderer.drawRect(p.x, p.y, 1.3f, 1.3f, p.color, mvpMatrix);
            }
            // 3.5 Bumpers de Pinball (Boosters)
            float[] bumperColor = {0.90f, 0.25f, 0.78f, 1.0f};
            for (GameEngine.Bumper bmp : engine.bumpers) {
                renderer.drawCircle(bmp.x, bmp.y, bmp.radius, bumperColor, mvpMatrix);
            }

            // 4. Paleta
            float[] paddleColor = {0.95f, 0.96f, 0.98f, 1.0f};
            renderer.drawRect(engine.paddle.x, engine.paddle.y, engine.paddle.width, engine.paddle.height, paddleColor, mvpMatrix);

            // 5. Pelotas
            for (Ball ball : engine.balls) {
                float[] ballColor = ball.fireMode
                        ? new float[]{1.0f, 0.45f, 0.05f, 1.0f}
                        : new float[]{1.0f, 0.88f, 0.25f, 1.0f};
                renderer.drawCircle(ball.x, ball.y, ball.radius, ballColor, mvpMatrix);
            }
        }
    }
}
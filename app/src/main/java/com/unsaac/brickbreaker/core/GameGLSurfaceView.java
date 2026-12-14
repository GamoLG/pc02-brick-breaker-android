package com.unsaac.brickbreaker.core;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;
import com.unsaac.brickbreaker.engine.GameEngine;

public class GameGLSurfaceView extends GLSurfaceView {
    private final GameEngine engine;

    public GameGLSurfaceView(Context context, GameEngine engine) {
        super(context);
        this.engine = engine;
        setEGLContextClientVersion(2);
        setRenderer(new GameRenderer(engine));
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float normX = event.getX() / Math.max(1, getWidth());
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                engine.onTouchMove(normX);
                engine.onTouchTap();
                return true;
            case MotionEvent.ACTION_MOVE:
                engine.onTouchMove(normX);
                return true;
        }
        return super.onTouchEvent(event);
    }
}
package com.unsaac.brickbreaker.model;

public class Ball {
    public float x;
    public float y;
    public float vx;
    public float vy;
    public float radius = 2.0f;
    public boolean launched = false;
    public boolean fireMode = false;

    public Ball(float startX, float startY) {
        this.x = startX;
        this.y = startY;
    }

    public void launch(float speed) {
        if (!launched) {
            launched = true;
            vx = speed * 0.65f;
            vy = speed * 0.85f;
        }
    }
}
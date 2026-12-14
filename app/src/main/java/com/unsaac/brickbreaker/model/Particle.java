package com.unsaac.brickbreaker.model;

public class Particle {
    public float x;
    public float y;
    public float vx;
    public float vy;
    public float life = 0.45f;
    public float[] color;

    public Particle(float x, float y, float vx, float vy, float[] color) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.color = color;
    }
}
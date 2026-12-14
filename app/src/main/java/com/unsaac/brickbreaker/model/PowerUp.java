package com.unsaac.brickbreaker.model;

public class PowerUp {
    public enum Kind {
        MULTIBALL,
        EXPAND_PADDLE,
        SHRINK_PADDLE,
        FIRE_BALL
    }

    public float x;
    public float y;
    public float width = 5.5f;
    public float height = 3.0f;
    public float vy = -38f;
    public Kind kind;
    public boolean active = true;

    public PowerUp(float x, float y, Kind kind) {
        this.x = x;
        this.y = y;
        this.kind = kind;
    }

    public float[] getColor() {
        switch (kind) {
            case MULTIBALL:
                return new float[]{0.20f, 0.85f, 0.45f, 1.0f}; // Verde
            case EXPAND_PADDLE:
                return new float[]{0.25f, 0.55f, 1.00f, 1.0f}; // Azul
            case SHRINK_PADDLE:
                return new float[]{0.75f, 0.20f, 0.90f, 1.0f}; // Morado (Power-Down)
            default:
                return new float[]{1.00f, 0.65f, 0.00f, 1.0f}; // Naranja Fuego
        }
    }
}
package com.unsaac.brickbreaker.model;

public class Brick {
    public enum Type {
        NORMAL,
        GRANITE,
        EXPLOSIVE
    }

    public float x;
    public float y;
    public float width;
    public float height;
    public int row;
    public int col;
    public Type type;
    public int hp;
    public boolean destroyed = false;

    public Brick(float x, float y, float width, float height, int row, int col, Type type) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.row = row;
        this.col = col;
        this.type = type;
        this.hp = (type == Type.GRANITE) ? 2 : 1;
    }

    public float[] getColor() {
        switch (type) {
            case GRANITE:
                return (hp == 2)
                        ? new float[]{0.55f, 0.60f, 0.68f, 1.0f}  // Gris piedra intacto
                        : new float[]{0.78f, 0.82f, 0.88f, 1.0f}; // Gris agrietado (1 HP)
            case EXPLOSIVE:
                return new float[]{0.95f, 0.26f, 0.21f, 1.0f};    // Rojo explosivo
            default:
                float hueShift = (row % 4) * 0.12f;
                return new float[]{0.18f + hueShift, 0.65f - hueShift * 0.4f, 0.92f, 1.0f};
        }
    }
}
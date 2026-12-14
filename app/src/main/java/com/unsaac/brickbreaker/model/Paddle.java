package com.unsaac.brickbreaker.model;

public class Paddle {
    public float x;
    public float y;
    public float width;
    public float height;
    public final float baseWidth = 22f;

    public Paddle(float worldWidth) {
        this.width = baseWidth;
        this.height = 3.2f;
        this.x = (worldWidth - width) / 2f;
        this.y = 14f;
    }

    public void moveToCenterX(float targetCenterX, float worldWidth) {
        this.x = targetCenterX - (width / 2f);
        if (this.x < 1f) this.x = 1f;
        if (this.x + width > worldWidth - 1f) this.x = worldWidth - 1f - width;
    }

    public void setExpanded(boolean expanded, float worldWidth) {
        float center = x + width / 2f;
        this.width = expanded ? 32f : baseWidth;
        moveToCenterX(center, worldWidth);
    }

    public void setShrunk(float worldWidth) {
        float center = x + width / 2f;
        this.width = 14f;
        moveToCenterX(center, worldWidth);
    }
}
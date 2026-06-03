package com.marley.spacedefender.entities;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Enemy {
    public float x, y;
    public float width = 36, height = 36;
    private float speed;
    public boolean alive = true;

    public Enemy(float x, float y, float speed) {
        this.x = x;
        this.y = y;
        this.speed = speed;
    }

    public void update(float delta) {
        y -= speed * delta; // move downward
    }

    public boolean isOffScreen() {
        return y + height < 0;
    }

    public void render(ShapeRenderer sr) {
        // Body
        sr.setColor(1f, 0.2f, 0.2f, 1f); // Red
        sr.rect(x, y, width, height);

        // Eye left
        sr.setColor(0f, 0f, 0f, 1f);
        sr.circle(x + 10, y + height - 12, 5);

        // Eye right
        sr.circle(x + width - 10, y + height - 12, 5);

        // Mouth
        sr.setColor(0.8f, 0f, 0f, 1f);
        sr.rect(x + 8, y + 6, width - 16, 5);

        // Left wing
        sr.setColor(0.8f, 0.1f, 0.1f, 1f);
        sr.triangle(
            x,      y + height / 2,
            x - 16, y + height,
            x - 16, y + height / 2
        );

        // Right wing
        sr.triangle(
            x + width,      y + height / 2,
            x + width + 16, y + height,
            x + width + 16, y + height / 2
        );
    }
}
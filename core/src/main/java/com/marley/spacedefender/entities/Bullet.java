package com.marley.spacedefender.entities;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Bullet {
    public float x, y;
    public float width = 4, height = 14;
    private float speed = 500f;
    public boolean active = true;

    public Bullet(float x, float y) {
        this.x = x - width / 2;
        this.y = y;
    }

    public void update(float delta) {
        y += speed * delta;
    }

    public boolean isOffScreen() {
        return y > 600;
    }

    public void render(ShapeRenderer sr) {
        sr.setColor(1f, 1f, 0.3f, 1f); // Yellow bullet
        sr.rect(x, y, width, height);
    }
}
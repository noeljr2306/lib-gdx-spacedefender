package com.marley.spacedefender.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import java.util.ArrayList;

public class Player {
    public float x, y;
    public float width = 40, height = 50;
    private float speed = 250f;

    private float shootCooldown = 0f;
    private float shootDelay = 0.3f; // seconds between shots

    public Player() {
        x = (800 / 2f) - (width / 2f);
        y = 60;
    }

    public void update(float delta, ArrayList<Bullet> bullets) {
        // Movement
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) {
            x -= speed * delta;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) {
            x += speed * delta;
        }
        x = Math.max(0, Math.min(800 - width, x));

        // Shooting
        shootCooldown -= delta;
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE) && shootCooldown <= 0) {
            bullets.add(new Bullet(x + width / 2, y + height));
            shootCooldown = shootDelay;
        }
    }

    public void render(ShapeRenderer sr) {
        // Engine glow
        sr.setColor(1f, 0.5f, 0f, 1f);
        sr.triangle(
            x + width / 2, y - 10,
            x + 10,        y,
            x + width - 10, y
        );
        // Ship body
        sr.setColor(0.2f, 0.8f, 1f, 1f);
        sr.triangle(
            x + width / 2, y + height,
            x,             y,
            x + width,     y
        );
        // Cockpit
        sr.setColor(0.8f, 0.95f, 1f, 1f);
        sr.circle(x + width / 2, y + height / 2, 6);
    }
}
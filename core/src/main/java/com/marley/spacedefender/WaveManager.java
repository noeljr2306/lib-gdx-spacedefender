package com.marley.spacedefender;

import com.marley.spacedefender.entities.Enemy;
import java.util.ArrayList;
import java.util.Random;

public class WaveManager {
    private int wave = 1;
    private float spawnTimer = 0f;
    private float spawnInterval = 1.5f; // seconds between spawns
    private int enemiesSpawnedThisWave = 0;
    private int enemiesPerWave = 5;
    private Random random = new Random();

    public void update(float delta, ArrayList<Enemy> enemies) {
        spawnTimer += delta;

        if (spawnTimer >= spawnInterval && enemiesSpawnedThisWave < enemiesPerWave) {
            spawnEnemy(enemies);
            spawnTimer = 0;
            enemiesSpawnedThisWave++;
        }

        // Advance wave when all enemies are cleared
        if (enemiesSpawnedThisWave >= enemiesPerWave && enemies.isEmpty()) {
            nextWave();
        }
    }

    private void spawnEnemy(ArrayList<Enemy> enemies) {
        float x = random.nextFloat() * (800 - 52) + 16; // random x with margin
        float speed = 60f + (wave * 15f); // faster each wave
        enemies.add(new Enemy(x, 620, speed));
    }

    private void nextWave() {
        wave++;
        enemiesPerWave += 2;       // more enemies each wave
        spawnInterval = Math.max(0.5f, spawnInterval - 0.15f); // spawn faster
        enemiesSpawnedThisWave = 0;
    }

    public int getWave() {
        return wave;
    }
}
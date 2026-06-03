package com.marley.spacedefender.screens;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.marley.spacedefender.SpaceDefenderGame;
import com.marley.spacedefender.WaveManager;
import com.marley.spacedefender.entities.Bullet;
import com.marley.spacedefender.entities.Enemy;
import com.marley.spacedefender.entities.Player;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class GameScreen implements Screen {
    private SpaceDefenderGame game;
    private ShapeRenderer shapeRenderer;
    private SpriteBatch batch;
    private BitmapFont font;
    private OrthographicCamera camera;

    private Player player;
    private ArrayList<Bullet> bullets;
    private ArrayList<Enemy> enemies;
    private WaveManager waveManager;

    private int score = 0;
    private int lives = 3;
    private boolean gameOver = false;

    private float[] starX, starY, starSpeed, starSize;
    private static final int STAR_COUNT = 120;
    private Random random = new Random();

    public GameScreen(SpaceDefenderGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        shapeRenderer = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.4f);

        player = new Player();
        bullets = new ArrayList<>();
        enemies = new ArrayList<>();
        waveManager = new WaveManager();

        initStars();
    }

    private void initStars() {
        int W = Gdx.graphics.getWidth();
        int H = Gdx.graphics.getHeight();
        starX     = new float[STAR_COUNT];
        starY     = new float[STAR_COUNT];
        starSpeed = new float[STAR_COUNT];
        starSize  = new float[STAR_COUNT];
        for (int i = 0; i < STAR_COUNT; i++) {
            starX[i]     = random.nextFloat() * W;
            starY[i]     = random.nextFloat() * H;
            starSpeed[i] = 20f + random.nextFloat() * 60f;
            starSize[i]  = 0.5f + random.nextFloat() * 2f;
        }
    }

    private void updateAndDrawStars(float delta) {
        int H = Gdx.graphics.getHeight();
        int W = Gdx.graphics.getWidth();
        for (int i = 0; i < STAR_COUNT; i++) {
            starY[i] -= starSpeed[i] * delta;
            if (starY[i] < 0) {
                starY[i] = H;
                starX[i] = random.nextFloat() * W;
            }
            float brightness = 0.4f + (starSize[i] / 3f) * 0.6f;
            shapeRenderer.setColor(brightness, brightness, brightness, 1f);
            shapeRenderer.circle(starX[i], starY[i], starSize[i]);
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        int W = Gdx.graphics.getWidth();
        int H = Gdx.graphics.getHeight();

        camera.setToOrtho(false, W, H);
        camera.update();
        shapeRenderer.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        if (gameOver) {
            game.setScreen(new GameOverScreen(game, score));
            return;
        }

        player.update(delta, bullets);
        waveManager.update(delta, enemies);

        Iterator<Enemy> enemyIter = enemies.iterator();
        while (enemyIter.hasNext()) {
            Enemy e = enemyIter.next();
            e.update(delta);
            if (e.isOffScreen()) {
                enemyIter.remove();
                lives--;
                if (lives <= 0) gameOver = true;
                continue;
            }
            if (overlaps(e.x, e.y, e.width, e.height,
                         player.x, player.y, player.width, player.height)) {
                enemyIter.remove();
                lives--;
                if (lives <= 0) gameOver = true;
            }
        }

        Iterator<Bullet> bulletIter = bullets.iterator();
        while (bulletIter.hasNext()) {
            Bullet b = bulletIter.next();
            b.update(delta);
            if (b.isOffScreen()) { bulletIter.remove(); continue; }

            boolean hit = false;
            Iterator<Enemy> eIter = enemies.iterator();
            while (eIter.hasNext()) {
                Enemy e = eIter.next();
                if (overlaps(b.x, b.y, b.width, b.height,
                             e.x, e.y, e.width, e.height)) {
                    eIter.remove();
                    hit = true;
                    score += 100;
                    break;
                }
            }
            if (hit) bulletIter.remove();
        }

        // Draw
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        updateAndDrawStars(delta);
        player.render(shapeRenderer);
        for (Bullet b : bullets) b.render(shapeRenderer);
        for (Enemy e : enemies) e.render(shapeRenderer);

        // Lives icons anchored bottom left
        for (int i = 0; i < lives; i++) {
            float lx = 20 + i * 30;
            float ly = 28;
            shapeRenderer.setColor(0.2f, 0.8f, 1f, 1f);
            shapeRenderer.triangle(lx + 8, ly + 16, lx, ly, lx + 16, ly);
        }
        shapeRenderer.end();

        // HUD text
        batch.begin();
        font.setColor(1f, 1f, 1f, 1f);
        font.draw(batch, "SCORE: " + score,          16,       H - 10);
        font.draw(batch, "WAVE: " + waveManager.getWave(), W - 120, H - 10);
        font.setColor(0.2f, 0.8f, 1f, 1f);
        font.draw(batch, "LIVES:", 16, 68);
        batch.end();
    }

    private boolean overlaps(float ax, float ay, float aw, float ah,
                              float bx, float by, float bw, float bh) {
        return ax < bx + bw && ax + aw > bx &&
               ay < by + bh && ay + ah > by;
    }

    @Override
    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
        initStars();
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        shapeRenderer.dispose();
        batch.dispose();
        font.dispose();
    }
}
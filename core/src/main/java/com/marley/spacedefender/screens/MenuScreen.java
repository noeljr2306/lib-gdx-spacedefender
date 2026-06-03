package com.marley.spacedefender.screens;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.marley.spacedefender.SpaceDefenderGame;
import java.util.Random;

public class MenuScreen implements Screen {
    private SpaceDefenderGame game;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont titleFont;
    private BitmapFont font;
    private OrthographicCamera camera;

    private float[] starX, starY, starSpeed, starSize;
    private static final int STAR_COUNT = 120;
    private Random random = new Random();

    public MenuScreen(SpaceDefenderGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());

        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        titleFont = new BitmapFont();
        titleFont.getData().setScale(3.5f);
        titleFont.setColor(0.2f, 0.9f, 1f, 1f);

        font = new BitmapFont();
        font.getData().setScale(1.5f);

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

    private void updateStars(float delta) {
        int H = Gdx.graphics.getHeight();
        int W = Gdx.graphics.getWidth();
        for (int i = 0; i < STAR_COUNT; i++) {
            starY[i] -= starSpeed[i] * delta;
            if (starY[i] < 0) {
                starY[i] = H;
                starX[i] = random.nextFloat() * W;
            }
        }
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        int W = Gdx.graphics.getWidth();
        int H = Gdx.graphics.getHeight();
        float cx = W / 2f;

        camera.setToOrtho(false, W, H);
        camera.update();
        shapeRenderer.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        updateStars(delta);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < STAR_COUNT; i++) {
            float brightness = 0.4f + (starSize[i] / 3f) * 0.6f;
            shapeRenderer.setColor(brightness, brightness, brightness, 1f);
            shapeRenderer.circle(starX[i], starY[i], starSize[i]);
        }

        // Decorative ship centered
        float sx = cx - 20, sy = H * 0.38f;
        shapeRenderer.setColor(1f, 0.5f, 0f, 1f);
        shapeRenderer.triangle(sx + 20, sy - 10, sx + 8, sy + 10, sx + 32, sy + 10);
        shapeRenderer.setColor(0.2f, 0.8f, 1f, 1f);
        shapeRenderer.triangle(sx + 20, sy + 60, sx, sy + 10, sx + 40, sy + 10);
        shapeRenderer.setColor(0.8f, 0.95f, 1f, 1f);
        shapeRenderer.circle(sx + 20, sy + 35, 6);
        shapeRenderer.end();

        batch.begin();
        titleFont.draw(batch, "SPACE DEFENDER",      cx - 195, H * 0.88f);
        font.setColor(1f, 0.85f, 0.2f, 1f);
        font.draw(batch, "A / D  or  ARROWS  =  MOVE", cx - 160, H * 0.60f);
        font.draw(batch, "SPACE  =  SHOOT",             cx - 105, H * 0.54f);
        font.setColor(0.3f, 1f, 0.3f, 1f);
        font.draw(batch, "PRESS  ENTER  TO  START",  cx - 160, H * 0.28f);
        font.setColor(0.5f, 0.5f, 0.6f, 1f);
        font.draw(batch, "PRESS  ESC  TO  QUIT",     cx - 135, H * 0.20f);
        batch.end();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.setScreen(new GameScreen(game));
            dispose();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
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
        batch.dispose();
        shapeRenderer.dispose();
        titleFont.dispose();
        font.dispose();
    }
}
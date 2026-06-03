package com.marley.spacedefender;

import com.badlogic.gdx.Game;
import com.marley.spacedefender.screens.MenuScreen;

public class SpaceDefenderGame extends Game {
    @Override
    public void create() {
        setScreen(new MenuScreen(this));
    }
}
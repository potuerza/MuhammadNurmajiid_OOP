package com.MuhammadNurmajiid.frontend;

import com.MuhammadNurmajiid.frontend.network.ScoreboardFacade;
import com.MuhammadNurmajiid.frontend.systems.AssetManager;
import com.MuhammadNurmajiid.frontend.systems.AudioManager;
import com.MuhammadNurmajiid.frontend.systems.StageFacade;
import com.MuhammadNurmajiid.frontend.ui.GameHUD;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;

public class Main extends ApplicationAdapter {
    public static final String PLAYER_NAME = "Muhammad Nurmajiid / 2506634733";
    private static final int LEADERBOARD_SIZE = 5;

    private SpriteBatch batch;
    private GameHUD gameHUD;
    private StageFacade stage;
    private ScoreboardFacade scoreboard;
    private boolean scoreSubmitted = false;

    @Override
    public void create() {
        batch = new SpriteBatch();
        gameHUD = new GameHUD();
        AssetManager.getInstance().init();
        AudioManager.getInstance().init();
        AudioManager.getInstance().play("bgm_intro", "bgm_loop");

        stage = new StageFacade(gameHUD);
        scoreboard = new ScoreboardFacade();
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        if (Gdx.input != null && Gdx.input.isKeyJustPressed(Input.Keys.R)
            && (stage.isGameOver() || stage.isStageClear())) {
            stage.restart();
            scoreSubmitted = false;
            gameHUD.clearScoreboard();
            AudioManager.getInstance().play("bgm_intro", "bgm_loop");
        }

        stage.update(delta);
        gameHUD.setStageClear(stage.isStageClear());

        submitScoreOnRunEnd();

        ScreenUtils.clear(0.1f, 0.1f, 0.15f, 1f);
        batch.begin();
        stage.render(batch);
        gameHUD.render(batch);
        batch.end();

        gameHUD.renderBackground();
        stage.renderOverlay(gameHUD.getShapeRenderer());
    }

    private void submitScoreOnRunEnd() {
        if ((!stage.isGameOver() && !stage.isStageClear()) || scoreSubmitted) {
            return;
        }
        scoreSubmitted = true;
        AudioManager.getInstance().stopMusic();
        gameHUD.setScoreboardStatus("Saving score...");
        scoreboard.submitScore(PLAYER_NAME, stage.getScore(),
            saved -> {
                gameHUD.setScoreboardStatus("Saved as " + saved.getPlayerName());
                scoreboard.fetchLeaderboard(LEADERBOARD_SIZE,
                    gameHUD::showLeaderboard, gameHUD::setScoreboardStatus);
            },
            gameHUD::setScoreboardStatus);
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (gameHUD != null) gameHUD.dispose();
        AssetManager.getInstance().dispose();
    }
}

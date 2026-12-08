package com.trevor.game.javafxfirstgame;

import javafx.animation.AnimationTimer;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GameController {
    private SceneHandler sceneHandler;
    private enum InGameState {
        PLAYING,
        PAUSED,
        GAME_OVER,
        WIN
    }
    private EnemyManager enemyManager;
    private WaveManager waveManager;

    private InGameState inGameState;
    private GameWorld gameWorld;
    private InputManager inputManager;
    private Player player;
    private PlayerView playerView;
    private Barrel barrel;
    private BarrelView barrelView;
    private ProjectileManager projectileManager;
    private final double[] cursorPos = {300, 200};
    @FXML
    private Pane gamePane;
    @FXML
    private VBox gameOverPane;
    @FXML
    private VBox winPane;
    @FXML
    private VBox pausePane;
    @FXML
    private StackPane overlayLayer;
    @FXML
    private Label scoreLabel;
    @FXML
    private Label finalScoreLabel;
    @FXML
    private Label clicksLabel;
    @FXML
    private Label winScoreLabel;
    private AnimationTimer gameLoop;
    private int score;

    int numClicks;
    private static final double DELTA_TIME = 1.0 / 120.0; // 120 Hz physics
    private double accumulator = 0.0;
    private long lastTime = 0;

    public void setSceneHandler(SceneHandler sceneHandler) {
        this.sceneHandler = sceneHandler;
    }

    @FXML
    public void initialize() {
        // basically each loop of animation timer is a "frame"
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastTime == 0) {
                    lastTime = now;
                    accumulator = 0;
                    return;
                }
                double frameTime = (now - lastTime) / 1_000_000_000.0;
                lastTime = now;
                // clamp
                frameTime = Math.min(frameTime, 0.25);
                accumulator += frameTime;

                while (accumulator >= DELTA_TIME) {
                    if (inGameState == InGameState.WIN) {
                        return;
                    }
                    gameWorld.update(gamePane.getWidth(), gamePane.getHeight(), gameWorld.getGravity());
                    player.update(DELTA_TIME, inputManager, gameWorld);
                    enemyManager.update(DELTA_TIME, gameWorld);
                    projectileManager.update(DELTA_TIME, gameWorld);
                    checkCollisions();
                    accumulator -= DELTA_TIME;
                }
                enemyManager.resetOOBEnemies();
                playerView.render();
                barrelView.render();
            }
        };
    }
    public void addPlayer() {
        player = new Player();
        player.setxPosition(gamePane.getWidth() / 2);
        player.setyPosition(gamePane.getHeight() - player.getHeight());
        playerView = new PlayerView(player);
        barrelView = new BarrelView(player.getBarrel());
        barrel = barrelView.getBarrel();
        playerView.render();
        barrelView.render();
        gamePane.getChildren().addAll(playerView.getNode(), barrelView.getNode());
    }
    public void removePlayer() {
        gamePane.getChildren().remove(playerView.getNode());
        gamePane.getChildren().remove(barrelView.getNode());
        player = null;
        barrel = null;
    }

    public void addToScene(Node node) {
        gamePane.getChildren().add(node);
    }

    public void onSceneEnter() {
        setInGameState(InGameState.PLAYING);
        score = 0;
        numClicks = 60;
        clicksLabel.setText("Clicks left: " + numClicks);
        scoreLabel.setText("Score: " + score);

        gameWorld = new GameWorld(gamePane.getWidth(), gamePane.getHeight(),36);
        waveManager = new WaveManager();
        enemyManager = new EnemyManager(gamePane, waveManager, gameWorld);
        inputManager = new InputManager();
        projectileManager = new ProjectileManager(gamePane, gameWorld);
        addPlayer();

        gamePane.setOnMouseMoved(event -> {
            // make barrel point toward cursor
            cursorPos[0] = event.getX();
            cursorPos[1] = event.getY();
            double dx = barrel.getPivotPoint()[0] - cursorPos[0];
            double dy = barrel.getPivotPoint()[1] - cursorPos[1];

            double angle = -Math.toDegrees(Math.atan2(dx, dy));
            // barrel rotation lock
            if (-120 < angle && angle < 120) {
                barrel.setAngle(angle);
                barrelView.update();
            }
        });
        gamePane.setOnMouseDragged(event -> {
            // make barrel point toward cursor
            cursorPos[0] = event.getX();
            cursorPos[1] = event.getY();
            double dx = barrel.getPivotPoint()[0] - cursorPos[0];
            double dy = barrel.getPivotPoint()[1] - cursorPos[1];

            double angle = -Math.toDegrees(Math.atan2(dx, dy));
            // barrel rotation lock
            if (-90 < angle && angle < 90) {
                barrel.setAngle(angle);
                barrelView.update();
            }
        });

        gamePane.setOnKeyPressed(e -> inputManager.keyPressed(e.getCode()));
        gamePane.setOnKeyReleased(e -> inputManager.keyReleased(e.getCode()));
        // make clicking anywhere on game pane shoot a projectile
        gamePane.setOnMouseClicked(e -> {
            Projectile bullet = projectileManager.createProjectile(
                    900,
                    barrel.getMuzzle()
            );
            projectileManager.addProjectile(bullet);
            barrel.shoot(bullet);
        });
        for (int i = 0; i < 2; i++) {
            waveManager.createEmptyWave();
            for (int j = 0; j < i + 1; j++) {
                double randXVelocity = (Math.random() * 200) - 100; // between -100 and 100
                double randYVelocity = Math.random() * 100;
                double[] randStartVelocity = {randXVelocity, randYVelocity};
                waveManager.addToWave(i, 1, 0.2, randStartVelocity, 30, 1);
            }
        }
        waveManager.nextWave();
        enemyManager.spawnWave();
        gamePane.requestFocus();
        lastTime = 0;
        gameLoop.start();

    }
    private void setInGameState(InGameState inGameState) {
        this.inGameState = inGameState;
        switch (inGameState) {
            case GAME_OVER -> {
                overlayLayer.setMouseTransparent(false);
                gameLoop.stop();
                finalScoreLabel.setText("Score: " + score);
                gameOverPane.setVisible(true);
            }
            case PLAYING -> {
                overlayLayer.setMouseTransparent(true);
                gameOverPane.setVisible(false);
                pausePane.setVisible(false);
                gamePane.requestFocus();

                lastTime = 0;
                gameLoop.start();
            }
            case PAUSED -> {
                inputManager.clear();
                overlayLayer.setMouseTransparent(false);
                gameLoop.stop();
                pausePane.setVisible(true);
            }
            case WIN -> {
                projectileManager.removeAllProjectiles();
                overlayLayer.setMouseTransparent(false);
                gameLoop.stop();
                winScoreLabel.setText("Score: " + score);
                winPane.setVisible(true);
                removePlayer();
            }
        }
    }

    public void onHit(Enemy enemy) {
        score = (int) (score + Math.round(10 + 1000 / enemy.getWidth()));
        scoreLabel.setText("Score: " + score);
        enemyManager.removeEnemy(enemy);
        if (enemyManager.getEnemies().isEmpty()) {
            waveManager.removeWave();
            if (waveManager.nextWave()) {
                enemyManager.spawnWave();
            } else if (waveManager.isEmpty()) {
                win();
            }
        }
    }
    public void win() {
        setInGameState(InGameState.WIN);
    }
    public void onMiss() {
        numClicks -= 1;
        clicksLabel.setText("Clicks left: " + numClicks);
        if (numClicks <= 0) {
            setInGameState(InGameState.GAME_OVER);
        }
    }
    public void checkBulletsHit() {
        ArrayList<Enemy> enemiesToBeRemoved = new ArrayList<>();
        ArrayList<Projectile> projectilesToBeRemoved = new ArrayList<>();

        for (Projectile projectile : projectileManager.getProjectiles()) {
            for (Enemy enemy : enemyManager.getEnemies()) {
                if (projectile.getView().getNode().getBoundsInParent().intersects(enemy.getView().getNode().getBoundsInParent())) {
                    enemiesToBeRemoved.add(enemy);
                    projectilesToBeRemoved.add(projectile);
                    Explosion explosion = projectileManager.explode(projectile, 0.4);
                    projectileManager.addExplosion(explosion);
                    PauseTransition cleanup = new PauseTransition(Duration.seconds(explosion.getDuration()));
                    cleanup.setOnFinished(e -> projectileManager.removeExplosion(explosion));
                    cleanup.play();
                }
            }
        }
        for (Enemy enemy : enemiesToBeRemoved) {
            onHit(enemy);
        }
        for (Projectile projectile : projectilesToBeRemoved)
            projectileManager.removeProjectile(projectile);
    }
    public void checkExplosionHit() {
        ArrayList<Enemy> enemiesToBeRemoved = new ArrayList<>();
        for (Explosion explosion : projectileManager.getExplosions()) {
            for (Enemy enemy : enemyManager.getEnemies()) {
                if (explosion.getView().getNode().getBoundsInParent().intersects(enemy.getView().getNode().getBoundsInParent())) {
                    enemiesToBeRemoved.add(enemy);
                }
            }
        }
        for (Enemy enemy : enemiesToBeRemoved) {
            onHit(enemy);
        }
    }
    public void checkCollisions() {
        checkBulletsHit();
        checkExplosionHit();
    }
    public void exitToMenu() throws IOException {
        gameLoop.stop();
        sceneHandler.changeState(GameState.MENU);
    }
    public void restart() {
        projectileManager.removeAllProjectiles();
        enemyManager.restart();
        gameOverPane.setVisible(false);
        winPane.setVisible(false);
        removePlayer();
        onSceneEnter();
    }
    public void pause() {
        setInGameState(InGameState.PAUSED);
    }
    public void resume() {
        setInGameState(InGameState.PLAYING);
    }
}

package com.trevor.game.javafxfirstgame;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

public class GameController {
    private SceneHandler sceneHandler;
    private enum InGameState {
        PLAYING,
        PAUSED,
        GAME_OVER,
        WIN
    }

    private InGameState inGameState;
    private GameWorld gameWorld;
    private EnemyManager enemyManager;
    private WaveManager waveManager;
    private InputManager inputManager;
    private ExplosionManager explosionManager;
    private ProjectileManager projectileManager;
    private Player player;
    private Barrel barrel;
    private BarrelView barrelView;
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
    private Label healthLabel;
    @FXML
    private Label winScoreLabel;
    @FXML
    private Label ammoLabel;
    private AnimationTimer gameLoop;
    private int score;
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
                    enemyManager.update(DELTA_TIME, gameWorld, player);
                    projectileManager.update(DELTA_TIME, gameWorld, player);
                    //checkCollisions();
                    checkBulletsHit();
                    ammoLabel.setText("Ammo: " + player.getAmmo());
                    if (explosionManager.explosionsHitPlayer(player)) {
                        player.takeDamage(1);
                    };
                    healthLabel.setText("Health: " + player.getHealth());
                    if(checkIfNoEnemies()) {
                        win();
                        return;
                    }
                    if (player == null || player.getHealth() <= 0) {
                        setInGameState(InGameState.GAME_OVER);
                        return;
                    }
                    accumulator -= DELTA_TIME;
                }
                enemyManager.resetOOBEnemies();
                player.getView().render();
                barrelView.render();
            }
        };
    }
    public void addPlayer() {
        player = new Player();
        player.setxPosition(gamePane.getWidth() / 2);
        player.setyPosition(gamePane.getHeight() - player.getHeight());
        barrelView = new BarrelView(player.getBarrel());
        barrel = barrelView.getBarrel();
        player.getView().render();
        barrelView.render();
        gamePane.getChildren().addAll(player.getView().getNode(), barrelView.getNode());
    }
    public void removePlayer() {
        if (player == null) {
            return;
        }
        gamePane.getChildren().remove(player.getView().getNode());
        gamePane.getChildren().remove(barrelView.getNode());
        player = null;
        barrel = null;
    }

    public void addToScene(Node node) {
        gamePane.getChildren().add(node);
    }

    public void onSceneEnter() {
        score = 0;
        scoreLabel.setText("Score: " + score);

        gameWorld = new GameWorld(gamePane.getWidth(), gamePane.getHeight(),36);
        waveManager = new WaveManager();
        inputManager = new InputManager();
        explosionManager = new ExplosionManager(gamePane, gameWorld);
        enemyManager = new EnemyManager(gamePane, waveManager, explosionManager, gameWorld);
        projectileManager = new ProjectileManager(explosionManager, gamePane, gameWorld);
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
            if (-120 < angle && angle < 120) {
                barrel.setAngle(angle);
                barrelView.update();
            }
        });

        gamePane.setOnKeyPressed(e -> inputManager.keyPressed(e.getCode()));
        gamePane.setOnKeyReleased(e -> inputManager.keyReleased(e.getCode()));
        // make clicking anywhere on game pane shoot a projectile
        gamePane.setOnMouseClicked(e -> {
            if (player.getAmmo() <= 0) {
                return;
            }
            Projectile bullet = projectileManager.createProjectile(
                    1600,
                    barrel.getMuzzle()
            );
            projectileManager.addProjectile(bullet);
            barrel.shoot(bullet);
            player.setAmmo(player.getAmmo() - 1);
        });
        for (int i = 0; i < 25; i++) {
            waveManager.createEmptyWave();
            for (int j = 0; j < i + 1; j++) {
                double randSize = 45 + Math.random() * i * 2;
                double randXVelocity = (Math.random() * 100) - 50; // between -50 and 50
                double randYVelocity = (Math.random() * 100) + i*20;
                double[] randStartVelocity = {randXVelocity, randYVelocity};
                waveManager.addToWave(i, 1, 0.2, randStartVelocity, randSize, 1);
            }
        }

        waveManager.nextWave();
        enemyManager.spawnWave();
        setInGameState(InGameState.PLAYING);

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

    public void onHit(Enemy enemy, boolean scores) {
        if (!enemyManager.getEnemies().contains(enemy)) {
            return;
        }
        score += (int) Math.round(10 + 1000/enemy.getWidth());
        scoreLabel.setText("Score: " + score);
        enemyManager.removeEnemy(enemy);
    }
    public boolean checkIfNoEnemies() {
        if (enemyManager.getEnemies().isEmpty() && explosionManager.getExplosions().isEmpty()) {
            waveManager.removeWave();
            if (waveManager.nextWave()) {
                enemyManager.spawnWave();
                player.setAmmo(6);
            } else if (waveManager.isEmpty()) {
                return true;
            }
        }
        return false;
    }
    public void win() {
        setInGameState(InGameState.WIN);
    }
    public void checkBulletsHit() {
        Set<Enemy> enemiesHit = new LinkedHashSet<>();
        for (Projectile projectile : projectileManager.getProjectiles()) {
            for (Enemy enemy : enemyManager.getEnemies()) {
                if (projectile.getView().getNode().getBoundsInParent()
                        .intersects(enemy.getView().getNode().getBoundsInParent())) {
                    projectile.setxVelocity(0);
                    projectile.setyVelocity(0);
                    enemiesHit.add(enemy);
                }
            }
        }
        for (Enemy enemy : enemiesHit) {
            enemyManager.explode(enemy);
            onHit(enemy, true);
        }
    }
    public void checkCollisions() {
        checkBulletsHit();
        for (Enemy enemy : explosionManager.getExplodedEnemies((enemyManager.getEnemies()))) {
            enemy.setxVelocity(0);
            enemy.setyVelocity(0);
        }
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

package com.trevor.game.javafxfirstgame;

import javafx.animation.PauseTransition;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

import java.util.ArrayList;

//TODO: Fix enemies dragging down the wall

public class EnemyManager {
    private ArrayList<Enemy> enemies;
    private ArrayList<Explosion> explosions;
    private final Pane gamePane;
    private final WaveManager waveManager;
    private final GameWorld world;

    public EnemyManager(Pane gamePane, WaveManager waveManager, GameWorld world) {
        this.gamePane = gamePane;
        this.waveManager = waveManager;
        enemies = new ArrayList<>();
        this.world = world;
        this.explosions = new ArrayList<>();
    }
    public ArrayList<Enemy> getEnemies() {
        return enemies;
    }
    public ArrayList<Explosion> getExplosions() {return explosions;}

    public Enemy createEnemy(EnemyData data) {
        double x = Math.random() * (world.getWidth() - data.getWidth());
        double y = -(Math.random() * 100 + data.getHeight());

        double xVelocity = data.getStartingXVelocity();
        double yVelocity = data.getStartingYVelocity();
        return new Enemy(
                x,
                y,
                xVelocity,
                yVelocity,
                data.getMass(),
                data.getWidth(),
                data.getHeight(),
                data.getGravityMult(),
                data.getRestitution(),
                data.getType());
    }

    public void spawnWave() {
        for (EnemyData data : waveManager.getCurrentWave()) {
            Enemy enemy = createEnemy(data);
            addEnemy(enemy);
        }
    }

    public void addEnemy(Enemy enemy) {
        enemy.getView().render();
        enemies.add(enemy);
        gamePane.getChildren().add(enemy.getView().getNode());
    }
    public void addExplosion(Explosion explosion) {
        explosion.getView().render();
        explosions.add(explosion);
        gamePane.getChildren().add(explosion.getView().getNode());
    }
    public void removeExplosion(Explosion explosion) {
        gamePane.getChildren().remove(explosion.getView().getNode());
        explosions.remove(explosion);
    }
    public void update(
            double dt,
            GameWorld gameWorld
    )
    {
        ArrayList<Enemy> enemiesToBeRemoved = new ArrayList<>();

        for (Enemy enemy : enemies) {
            double left = 0;
            double right = gameWorld.getWidth() - enemy.getWidth();
            double ceiling = 0;
            double floor = gameWorld.getHeight() - enemy.getHeight();
            // check if it's ready to explode
            if (enemy.getSpeed() <= 10) {
                enemiesToBeRemoved.add(enemy);
                Explosion explosion = explode(enemy, enemy.getPosition(), 0.4);
                addExplosion(explosion);
                PauseTransition cleanup = new PauseTransition(Duration.seconds(explosion.getDuration()));
                cleanup.setOnFinished(e -> removeExplosion(explosion));
                cleanup.play();
                continue;
            }
            // Integrate gravity
            double gravity = world.getGravity() * enemy.getGravityMult() * dt;
            if (!enemy.onGround(world)) {
                enemy.setyVelocity(
                        enemy.getyVelocity() + gravity);
            }



            // position equals velocity times change in time
            double nextY = enemy.getyPosition() + enemy.getyVelocity() * dt;
            double nextX = enemy.getxPosition() + enemy.getxVelocity() * dt;
            // --- Y collisions ---
            // enemy hits ground
            if (nextY >= floor) {
                double newYVelocity = enemy.getyVelocity() * (1 - enemy.getRestitution());
                double newXVelocity = enemy.getxVelocity() * (1 - enemy.getRestitution());

                enemy.setyVelocity(newYVelocity); // finalizing velocities
                enemy.setxVelocity(newXVelocity);
            }

            // --- X collisions ---
            if (
                    nextX + enemy.getWidth() > world.getWidth() ||
                    nextX < 0
            ) {
                if (enemy.getyPosition() + enemy.getHeight() > 0) {
                    double newYVelocity = enemy.getyVelocity() * (1 - enemy.getRestitution());
                    double newXVelocity = enemy.getxVelocity() * (1 - enemy.getRestitution());

                    enemy.setyVelocity(newYVelocity); // finalizing velocities
                    enemy.setxVelocity(newXVelocity);
                }
            }

            // finalizing enemy position
            enemy.setxPosition(nextX);
            enemy.setyPosition(nextY);

            enemy.getView().render();
        }
        for (Enemy enemy : enemiesToBeRemoved) {
            removeEnemy(enemy);
        }
    }

    //  move the misbehaving enemy to where you want it to go
    public void resetEnemyPosition(Enemy enemy) {
        double x = Math.random() * (world.getWidth() - enemy.getWidth());
        double y = -(Math.random() * 100 + enemy.getHeight());
        double xVelocity = (Math.random() * 200) - 100; // between -100 and 100
        double yVelocity = Math.random() * 10;
        enemy.setxPosition(x);
        enemy.setyPosition(y);
        enemy.setxVelocity(xVelocity);
        enemy.setyVelocity(yVelocity);
    }
    public void resetOOBEnemies() {
        for (Enemy enemy : enemies) {
            if (enemy.isOutOfXBounds(world)) {
                resetEnemyPosition(enemy);
            }
        }
    }
    public void removeEnemy(Enemy enemy) {
        enemies.remove(enemy);
        gamePane.getChildren().remove(enemy.getView().getNode());

    }
    public void restart() {
        for (Enemy enemy : enemies) {
            gamePane.getChildren().remove(enemy.getView().getNode());

        }
        enemies.clear();
        waveManager.getWaveQueue().clear();
    }
    //EXPLODE

    public Explosion explode(Enemy enemy, double[] position, double duration) {
        double size = enemy.getWidth() + Math.random() * enemy.getWidth();
        return new Explosion(
                position[0] - size / 2,
                position[1] - size / 2,
                0,
                0,
                1,
                size,
                size,
                duration);
    }
}

package com.trevor.game.javafxfirstgame;

import javafx.scene.layout.Pane;

import java.util.ArrayList;

public class ExplosionManager {
    private ArrayList<Explosion> explosions;
    private final Pane gamePane;
    private final GameWorld world;
    public ExplosionManager(Pane gamePane, GameWorld gameWorld) {
        this.gamePane = gamePane;
        this.world = gameWorld;
        this.explosions = new ArrayList<>();
    }
    public ArrayList<Explosion> getExplosions() {return this.explosions;}
    public void addExplosion(Explosion explosion) {
        explosion.getView().render();
        explosions.add(explosion);
        gamePane.getChildren().add(explosion.getView().getNode());
    }
    public void removeExplosion(Explosion explosion) {
        gamePane.getChildren().remove(explosion.getView().getNode());
        explosions.remove(explosion);
    }
    public void removeAllExplosions() {
        this.explosions.clear();
    }
    public Explosion getExplosion(double size, double[] position, double duration) {
        return new Explosion(
                position[0] - size,
                position[1] - size,
                0,
                0,
                1,
                size,
                size,
                duration);
    }
    public ArrayList<Enemy> getExplodedEnemies(ArrayList<Enemy> enemies) {
        ArrayList<Enemy> enemiesToBeRemoved = new ArrayList<>();
        for (Explosion explosion : explosions) {
            for (Enemy enemy : enemies) {
                if (explosion.getView().getNode().getBoundsInParent().intersects(enemy.getView().getNode().getBoundsInParent())) {
                    enemiesToBeRemoved.add(enemy);
                }
            }
        }
        return enemiesToBeRemoved;
    }
}

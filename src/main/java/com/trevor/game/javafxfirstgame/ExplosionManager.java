package com.trevor.game.javafxfirstgame;

import javafx.scene.layout.Pane;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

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
    public Explosion getExplosion(GameObject objectExploding, double[] position, double size) {
        Explosion explosion = new Explosion(
                position[0] - size/2,
                position[1] - size/2,
                0,
                0,
                1,
                size,
                size,
                objectExploding.getWidth()/100);
        return explosion;
    }
    public Set<Enemy> getExplodedEnemies(ArrayList<Enemy> enemies) {
        Set<Enemy> enemiesToBeRemoved = new LinkedHashSet<>();
        for (Explosion explosion : explosions) {
            for (Enemy enemy : enemies) {
                if (explosion.getView().getNode().getBoundsInParent().intersects(enemy.getView().getNode().getBoundsInParent())) {
                    enemiesToBeRemoved.add(enemy);
                }
            }
        }
        return enemiesToBeRemoved;
    }
    public boolean explosionsHitPlayer(Player player) {
        for (Explosion explosion : explosions) {
            if (explosion.getView().getNode().getBoundsInParent().intersects(player.getView().getNode().getBoundsInParent())) {
                return true;
            }
        }
        return false;
    }
}

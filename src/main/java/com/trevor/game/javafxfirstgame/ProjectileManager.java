package com.trevor.game.javafxfirstgame;

import javafx.animation.PauseTransition;
import javafx.geometry.Bounds;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.ArrayList;

public class ProjectileManager {
    private ArrayList<Projectile> projectiles;
    private ExplosionManager explosionManager;
    private final Pane gamePane;
    private final GameWorld world;

    public ProjectileManager(ExplosionManager explosionManager, Pane gamePane, GameWorld world) {
        projectiles = new ArrayList<>();
        this.gamePane = gamePane;
        this.world = world;
        this.explosionManager = explosionManager;
    }
    public ArrayList<Projectile> getProjectiles() {return projectiles;}
    public Projectile createProjectile(double startSpeed, double[] origin) {
        return new Projectile(
                startSpeed,
                origin[0],
                origin[1],
                0, 0, 1, 7, 7, 1, 1);
    }
    public void addProjectile(Projectile projectile) {
        projectile.getView().render();
        projectiles.add(projectile);
        gamePane.getChildren().add(projectile.getView().getNode());
    }

    public void update(
            double dt,
            GameWorld gameWorld,
            Player player
    )
    {
        ArrayList<Projectile> projectilesToBeRemoved = new ArrayList<>();
        for (Projectile projectile : projectiles) {
            Bounds bounds = projectile.getView().getNode().getBoundsInParent();
            double left = 0;
            double right = gameWorld.getWidth() - projectile.getWidth();
            double ceiling = 0;
            double floor = gameWorld.getHeight() - projectile.getHeight();
            // check if it's ready to explode
            if (projectile.getSpeed() <= 1) {
                projectilesToBeRemoved.add(projectile);
                explode(projectile);
                continue;
            }
            // Integrate gravity
            double gravity = world.getGravity() * projectile.getGravityMult() * dt;
            if (!projectile.onGround(world)) {
                projectile.setyVelocity(
                        projectile.getyVelocity() + gravity);
            }
            // position equals velocity times change in time
            double nextY = projectile.getyPosition() + projectile.getyVelocity() * dt;
            double nextX = projectile.getxPosition() + projectile.getxVelocity() * dt;
            // --- Y collisions ---
            // enemy hits ground
            if (nextY >= floor) {
                double newYVelocity = projectile.getyVelocity() * (1 - projectile.getRestitution());
                double newXVelocity = projectile.getxVelocity() * (1 - projectile.getRestitution());

                projectile.setyVelocity(newYVelocity); // finalizing velocities
                projectile.setxVelocity(newXVelocity);
            }

            // --- X collisions ---
            if (
                    bounds.getMinX() <= 0 ||
                    bounds.getMaxX() >= world.getWidth()
            ) {
                if (bounds.getMaxY() >= 0) {
                    projectile.setyVelocity(0); // finalizing velocities
                    projectile.setxVelocity(0);
                    nextY = projectile.getyPosition();
                    nextX = projectile.getxPosition();
                }
            }

            // finalizing enemy position
            projectile.setxPosition(nextX);
            projectile.setyPosition(nextY);

            projectile.getView().render();
        }
        for (Projectile projectile : projectilesToBeRemoved) {
            removeProjectile(projectile);
        }
    }
    public void explode(Projectile projectile) {
        double[] position = {
                projectile.getxPosition() + projectile.getWidth() / 2,
                projectile.getyPosition() + projectile.getHeight() / 2
        };
        double size = projectile.getWidth() * 5;
        Explosion explosion = explosionManager.getExplosion(projectile, position, size);
        explosionManager.addExplosion(explosion);
        PauseTransition cleanup = new PauseTransition(Duration.seconds(explosion.getDuration()));
        cleanup.setOnFinished(e -> explosionManager.removeExplosion(explosion));
        cleanup.play();
    };
    public void removeProjectile(Projectile projectile) {
        gamePane.getChildren().remove(projectile.getView().getNode());
        projectiles.remove(projectile);
    }
    public void removeAllProjectiles() {
        for (Projectile projectile : projectiles) {
            gamePane.getChildren().remove(projectile.getView().getNode());
        }
        projectiles.clear();
    }
}

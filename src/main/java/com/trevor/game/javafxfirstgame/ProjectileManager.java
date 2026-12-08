//TODO: Fix wall collisions (projectiles sink further into left wall than right)

package com.trevor.game.javafxfirstgame;

import javafx.animation.PauseTransition;
import javafx.geometry.Bounds;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.ArrayList;

public class ProjectileManager {
    private ArrayList<Projectile> projectiles;
    private ArrayList<Explosion> explosions;
    private final Pane gamePane;
    private final GameWorld world;

    public ProjectileManager(Pane gamePane, GameWorld world) {
        projectiles = new ArrayList<>();
        this.gamePane = gamePane;
        this.world = world;
        this.explosions = new ArrayList<>();
    }
    public ArrayList<Projectile> getProjectiles() {return projectiles;}
    public ArrayList<Explosion> getExplosions() {return explosions;}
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
    public void addExplosion(Explosion explosion) {
        explosion.getView().render();
        explosions.add(explosion);
        gamePane.getChildren().add(explosion.getView().getNode());
    }

    public void update(
            double dt,
            GameWorld gameWorld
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
                Explosion explosion = explode(projectile, 0.4);
                addExplosion(explosion);
                PauseTransition cleanup = new PauseTransition(Duration.seconds(explosion.getDuration()));
                cleanup.setOnFinished(e -> removeExplosion(explosion));
                cleanup.play();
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
            if (nextY + projectile.getHeight() >= floor) {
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

    // EXPLODE
    public Explosion explode(Projectile projectile, double duration) {
        double[] position = projectile.getPosition();
        double size = projectile.getWidth() * 3;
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
    public void removeExplosion(Explosion explosion) {
        gamePane.getChildren().remove(explosion.getView().getNode());
        explosions.remove(explosion);
    }
}

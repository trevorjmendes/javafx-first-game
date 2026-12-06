package com.trevor.game.javafxfirstgame;

import javafx.scene.layout.Pane;

import java.util.ArrayList;

public class ProjectileManager {
    private ArrayList<Projectile> projectiles;
    private final Pane gamePane;
    private final GameWorld world;

    public ProjectileManager(Pane gamePane, GameWorld world) {
        projectiles = new ArrayList<>();
        this.gamePane = gamePane;
        this.world = world;
    }
    public ArrayList<Projectile> getProjectiles() {return projectiles;}
    public Projectile createProjectile(double startSpeed, double[] origin) {
        return new Projectile(
                startSpeed,
                origin[0],
                origin[1],
                0, 0, 1, 7, 7, 1, 0.93);
    }


    public void addProjectile(Projectile projectile) {
        projectile.getView().render();
        projectiles.add(projectile);
        gamePane.getChildren().add(projectile.getView().getNode());
    }

    public void update(
            double dt,
            GameWorld gameWorld
    )
    {
        for (Projectile projectile : projectiles) {
            double left = 0;
            double right = gameWorld.getWidth() - projectile.getWidth();
            double ceiling = 0;
            double floor = gameWorld.getHeight() - projectile.getHeight();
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
                    nextX + projectile.getWidth() > world.getWidth() ||
                            nextX < 0
            ) {
                if (projectile.getyPosition() + projectile.getHeight() > 0) {
                    double newYVelocity = projectile.getyVelocity() * (1 - projectile.getRestitution());
                    double newXVelocity = projectile.getxVelocity() * (1 - projectile.getRestitution());

                    projectile.setyVelocity(newYVelocity); // finalizing velocities
                    projectile.setxVelocity(newXVelocity);
                }
            }

            // finalizing enemy position
            projectile.setxPosition(nextX);
            projectile.setyPosition(nextY);

            projectile.getView().render();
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
}

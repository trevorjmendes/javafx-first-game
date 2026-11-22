package com.trevor.game.javafxfirstgame;

import javafx.scene.shape.Circle;

public class ProjectileView extends GameObjectView {
    public ProjectileView(Projectile projectile) {
        super(
                projectile,
                new Circle(
                        projectile.getWidth()));
        super.setStyleClass("projectile");
    }
    public Projectile getProjectile() {
        return (Projectile) getGameObject();
    }
}

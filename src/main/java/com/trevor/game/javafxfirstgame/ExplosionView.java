package com.trevor.game.javafxfirstgame;

import javafx.scene.shape.Circle;

public class ExplosionView extends GameObjectView {
    public ExplosionView(Explosion explosion) {
        super(
                explosion,
                new Circle(
                explosion.getWidth() / 2,
                explosion.getHeight() / 2,
                explosion.getWidth() / 2));
        super.setStyleClass("explosion");
    }
    public Explosion getExplosion() {return (Explosion) getGameObject();}
}

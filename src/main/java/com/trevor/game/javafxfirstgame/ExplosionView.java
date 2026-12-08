package com.trevor.game.javafxfirstgame;

import javafx.scene.shape.Circle;

public class ExplosionView extends GameObjectView {
    public ExplosionView(Explosion explosion) {
        super(
                explosion,
                new Circle(
                explosion.getWidth(),
                explosion.getWidth(),
                explosion.getHeight()));
        super.setStyleClass("explosion");
    }
    public Explosion getExplosion() {return (Explosion) getGameObject();}
}

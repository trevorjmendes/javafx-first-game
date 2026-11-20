package com.trevor.game.javafxfirstgame;

import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;

public class BarrelView extends GameObjectView {
    private final Rotate rotateTransform;
    public BarrelView(Barrel barrel) {
        super(
                barrel,
                new Rectangle(
                barrel.getWidth(),
                barrel.getHeight()));
        super.setStyleClass("barrel");
        this.rotateTransform = new Rotate(barrel.getAngle(), barrel.getWidth() / 2, barrel.getHeight());
        this.getNode().getTransforms().add(this.rotateTransform);
    }
    public void update() {
        rotateTransform.setAngle(getBarrel().getAngle());
    }
    public Barrel getBarrel() {return (Barrel) getGameObject();}
}

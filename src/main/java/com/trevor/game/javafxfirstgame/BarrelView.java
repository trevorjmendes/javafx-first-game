package com.trevor.game.javafxfirstgame;

import javafx.scene.shape.Rectangle;

public class BarrelView extends GameObjectView {
    public BarrelView(Barrel barrel) {
        super(barrel, new Rectangle(barrel.getWidth(), barrel.getHeight()));
        super.setStyleClass("barrel");
    }
    public Barrel getBarrel() {return (Barrel) getGameObject();}
}

package com.trevor.game.javafxfirstgame;

public class Explosion extends GameObject {
    private final double duration;
    private final ExplosionView view;
    public Explosion(double xPosition,
                     double yPosition,
                     double xVelocity,
                     double yVelocity,
                     double mass,
                     double width,
                     double height,
                     double duration) {
        super(
                xPosition,
                yPosition,
                xVelocity,
                yVelocity,
                mass,
                width,
                height
        );
        this.view = new ExplosionView(this);
        this.duration = duration;
    }
    public double getDuration() {return duration;}
    public ExplosionView getView() {return view;}
}

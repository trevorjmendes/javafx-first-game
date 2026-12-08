package com.trevor.game.javafxfirstgame;

public class Explosion extends GameObject {
    private final double duration;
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
        this.duration = duration;
    }
    public double getDuration() {return duration;}
}

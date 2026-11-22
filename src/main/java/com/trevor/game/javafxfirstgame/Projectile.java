package com.trevor.game.javafxfirstgame;

public class Projectile extends GameObject {
    private final double startSpeed;
    private final ProjectileView view;
    private double gravityMult;
    private double restitution;
    public Projectile(
            double startSpeed,
            double xPosition,
            double yPosition,
            double xVelocity,
            double yVelocity,
            double mass,
            double width,
            double height,
            double gravityMult,
            double restitution) {
        super(xPosition, yPosition, xVelocity, yVelocity, mass, width, height);
        this.startSpeed = startSpeed;
        this.view = new ProjectileView(this);
        this.gravityMult = gravityMult;
        this.restitution = restitution;
    }
    public ProjectileView getView() {return view;}
    public double getStartSpeed() {
        return startSpeed;
    }
    public double getGravityMult() {return gravityMult;}
    public double getRestitution() {return restitution;}
}

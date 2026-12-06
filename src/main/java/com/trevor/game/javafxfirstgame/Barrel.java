package com.trevor.game.javafxfirstgame;

import javafx.scene.transform.Rotate;

import java.util.ArrayList;

public class Barrel extends GameObject {
    private double angle;
    private ArrayList<Projectile> ammunition;
    public Barrel(double xPosition,
                  double yPosition,
                  double xVelocity,
                  double yVelocity,
                  double mass,
                  double width,
                  double height) {
        super(xPosition, yPosition, xVelocity, yVelocity, mass, width, height);

    }
    public double getAngle() {return angle;}
    public void setAngle(double angle) {this.angle = angle;}
    public void setPosition(Player player) {
        double x = player.getxPosition() + player.getWidth() / 2 - getWidth() / 2;
        double y = player.getyPosition() - getHeight() + 1;
        setxPosition(x);
        setyPosition(y);
    }
    public double[] getPivotPoint() {
        return new double[]{getxPosition() + getWidth() / 2, getyPosition() + getHeight()};
    }
    public double[] getMuzzle() {
        double angleToRad = Math.toRadians(angle);
        return new double[]{
                getPivotPoint()[0] + getHeight() * Math.sin(angleToRad),
                getPivotPoint()[1] + getHeight() * -Math.cos(angleToRad)
        };
    }
    public void shoot(Projectile projectile) {
        double angleToRad = Math.toRadians(angle);
        projectile.setxVelocity(Math.sin(angleToRad) * projectile.getStartSpeed());
        projectile.setyVelocity(-Math.cos(angleToRad) * projectile.getStartSpeed());
    }

}

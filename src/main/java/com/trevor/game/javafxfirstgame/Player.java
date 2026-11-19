package com.trevor.game.javafxfirstgame;

//TODO: Add projectile shooter
//TODO: Make velocity loss mathematically correct
//TODO: Player has-a barrel

public class Player extends GameObject {
    private Barrel barrel;
    private double barrelWidth;
    private double barrelHeight;
    private double gravityMult;
    private double speed;
    private double jumpSpeed;
    private double kineticFrictionCoef;
    private boolean onGround;
    public Player() {
        super(0, 0, 0, 0, 80,  60, 30);
        barrelWidth = 8;
        barrelHeight = 40;
        barrel = new Barrel(
                getxPosition() + getWidth() / 2 - barrelWidth / 2,
                getyPosition() - barrelHeight,
                getxVelocity(),
                getyVelocity(),
                getMass(),
                barrelWidth,
                barrelHeight);
        gravityMult = 8;
        speed = 8;
        jumpSpeed = 75;
        kineticFrictionCoef = 0.93;
    }
    public void setGravityMult(double gravityMult) {this.gravityMult = gravityMult;}
    public Barrel getBarrel() {return barrel;}
    public void update(double dt, InputManager inputManager, GameWorld world) {
        // input
        if (inputManager.isLeftPressed()) {
            if (onGround) {
                setxVelocity(getxVelocity() - speed);
            }
        }
        if (inputManager.isRightPressed()) {
            if (onGround) {
                setxVelocity(getxVelocity() + speed);
            }
        }
        if (inputManager.isJumpPressed() && onGround) {
            setyVelocity(-jumpSpeed);
        }
        double newXVelocity;
        // Integrate gravity
        setyVelocity(getyVelocity() + world.getGravity() * gravityMult * dt);

        double nextY = getyPosition() + getyVelocity() * dt;
        double nextX = getxPosition() + getxVelocity() * dt;

        // --- Y collisions ---
        double floor = world.getHeight() - getHeight();
        double ceiling = 0;
        double right = world.getWidth() - getWidth();
        double left = 0;
        if (nextY >= floor) {
            setyVelocity(0);
            setxVelocity(getxVelocity() * kineticFrictionCoef); // <---- KINETIC FRICTION
            nextY = floor;
            onGround = true;
        } else {
            onGround = false;
        }
        if (nextY <= ceiling) {
            double newYVelocity = Math.abs(getyVelocity() + world.getGravity());
            setyVelocity(newYVelocity); // bounce down
            nextY = ceiling;
        }


        // --- X collisions ---
        if (nextX >= right) {
            newXVelocity = 0;
            nextX = right;
            setxVelocity(newXVelocity);
        } else if (nextX <= left) {
            newXVelocity = 0;
            nextX = left;
            setxVelocity(newXVelocity);
        }

        // finalizing enemy position
        setxPosition(nextX);
        setyPosition(nextY);
        barrel.setxPosition(nextX + getWidth() / 2 - barrelWidth / 2);
        barrel.setyPosition(nextY - barrelHeight);
    }

}

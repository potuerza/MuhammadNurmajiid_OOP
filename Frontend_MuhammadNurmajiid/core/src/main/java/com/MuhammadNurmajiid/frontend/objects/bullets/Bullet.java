package com.MuhammadNurmajiid.frontend.objects.bullets;


import com.MuhammadNurmajiid.frontend.objects.Collidable;
import com.MuhammadNurmajiid.frontend.objects.GameObject;
import com.MuhammadNurmajiid.frontend.objects.bullets.BulletType;
import com.MuhammadNurmajiid.frontend.objects.enemies.Enemy;
import com.MuhammadNurmajiid.frontend.objects.patterns.bulletStrategy.BulletMovementPattern;
import com.badlogic.gdx.graphics.Color;

import com.MuhammadNurmajiid.frontend.objects.patterns.bulletStrategy.HomingBulletMovement;


import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;


public class Bullet extends GameObject {
    private  BulletType bulletType;
    private int damage;
    private BulletMovementPattern movementPattern;
    private static final float PLAYER_SHOT_HITBOX = 12f;

    public Rectangle getShotHitbox() {
        if (!isPlayerBullet) {
            return getCoreHitbox();
        }
        return new Rectangle(x + (width - PLAYER_SHOT_HITBOX) / 2f, y + (height - PLAYER_SHOT_HITBOX) / 2f,
            PLAYER_SHOT_HITBOX, PLAYER_SHOT_HITBOX);
    }

    float vx, vy;
    float angle = 90f;
    boolean isPlayerBullet;
    boolean grazed;

    // Overloaded constructor with custom speed
    public Bullet(float x, float y, float speed, BulletType bulletType, int damage) {
        super(x, y, 16, 16, speed, Color.YELLOW);
        this.bulletType = bulletType;
        this.damage = damage;
        this.vx = 0;
        this.vy = speed;
        if (speed < 0) {
            this.angle = 270f;
        } else {
            this.angle = 90f;
        }
        this.isPlayerBullet = true;
        this.grazed = false;
    }

    // Constructor with default speed (speed = 400f)
    public Bullet(float x, float y, BulletType bulletType, int damage) {
        this(x, y, 400f, bulletType, damage);
    }


    // Pool Re-initialization for the Object Pool Pattern
    public void init(float x, float y, float vx, float vy, BulletType bulletType, int damage, boolean isPlayerBullet) {
        // TODO:
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.angle = (float) Math.toDegrees(Math.atan2(vy, vx));
        this.speed = (float)Math.hypot(vx, vy);
        this.bulletType = bulletType;
        this.damage = damage;
        this.isPlayerBullet = isPlayerBullet;
        this.active = true;
        this.stateTime = 0;
        this.grazed = false;
            // 1. Update position (x, y) and velocity vector components (vx, vy) from the argument parameters
            // 2. Calculate the visual rotation angle using Math.atan2 as explained above, then convert it to degrees
            // 3. Update speed by calculating the resultant length of both velocity vectors using Math.hypot as explained above
            // 4. Save the bullet's identity attributes (bulletType, damage, and isPlayerBullet) from the parameters
            // 5. Reactivate this bullet and reset its animation state time from 0
            // 6. Make sure the grazed status is reset to inactive so this recycled bullet can be grazed again
        this.movementPattern = null;

    }




    public BulletType getBulletType() {
        return bulletType;
    }

    public int getDamage(){
        return damage;
    }

    public boolean isPlayerBullet() {
        return isPlayerBullet;
    }

    public float getVx (){
        return vx;
    }

    public float getVy (){
        return vy;
    }

    public float getAngle() {
        return angle;
    }

    public void setAngle(float angle) {
        this.angle = angle;
    }

    public boolean hasBeenGrazed() {
        return grazed;
    }

    public void setGrazed(boolean grazed) {
        this.grazed = grazed;
    }

    public BulletMovementPattern getMovementPattern() { return movementPattern; }
    public void setMovementPattern(BulletMovementPattern movementPattern) { this.movementPattern = movementPattern; }

    @Override
    public void render(SpriteBatch batch) {
        if (batch != null && active) {
            if (sprite != null) {
                batch.draw(sprite, x, y, width/2f, height/2f,width,height,1f,1f,angle-90f);
                // sprite, position (x, y), rotation pivot origin at center (width / 2f, height / 2f),
                // dimensions (width, height), scale (1f, 1f), and rotation angle (angle - 90f)
            } else {
                super.render(batch);
            }
        }
    }


    @Override
    public void update(float delta) {
        super.update(delta);
        // TODO (6 points):
        // Check whether movementPattern is not null:
        if (movementPattern != null){
            movementPattern.move(this, delta);
        }
            else {
            x += vx * delta;
            y += vy * delta;
        }
    }




    @Override
    public void onCollision(Collidable other) {
        if (other instanceof Enemy enemy) {
            System.out.println("Bullet hit " + enemy.getName() + " for " + damage + " DMG!");
            // 1. Display a message indicating that the Bullet hit the Enemy in the format:
            //    Bullet hit [EnemyName] for [damage] DMG!
            // 2. Call the Enemy's takeDamage() method with this Bullet's damage.
            enemy.takeDamage(damage);
            // 3. Destroy the bullet after hitting the Enemy, regardless of the result
            //    (whether the enemy is defeated or still alive), because one bullet
            //    can only hit one target.
            destroy();
        }
    }


}

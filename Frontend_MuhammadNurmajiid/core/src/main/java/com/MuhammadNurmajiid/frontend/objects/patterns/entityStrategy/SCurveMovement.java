package com.MuhammadNurmajiid.frontend.objects.patterns.entityStrategy;

import com.MuhammadNurmajiid.frontend.objects.GameObject;

/**
 * Touhou 6 EoSD Sub0 S-Curve Movement Pattern (Strategy Pattern).
 * Emulates ZUN's iconic sweeping fairy stream: dives straight downward,
 * curves outward with angular velocity, reverses curvature inward (S-curve),
 * and finally straightens out towards the screen bottom.
 */
public class SCurveMovement implements EntityMovementPattern {
    private float speed;
    private float angle; // in radians
    private boolean mirrored;
    private float timer = 0f;

    public SCurveMovement(float speed, float initialAngle, boolean mirrored) {
        this.speed = speed;
        this.angle = initialAngle;
        this.mirrored = mirrored;
    }

    public float getSpeed() { return speed; }
    public void setSpeed(float speed) { this.speed = speed; }

    public float getAngle() { return angle; }
    public void setAngle(float angle) { this.angle = angle; }

    public boolean isMirrored() { return mirrored; }
    public void setMirrored(boolean mirrored) { this.mirrored = mirrored; }

    @Override
    public void move(GameObject entity, float delta) {
        if (entity != null) {
            timer += delta;
            float w;
            if (timer < 0.67f) {
                // Straight dive (approx 40 ticks in EoSD)
                w = 0f;
            } else if (timer < 2.0f) {
                // Turn 1 (80 ticks in EoSD): curve inward toward the screen center
                // LibGDX Cartesian coordinates (Y-up): downward is 270° (3pi/2).
                // Increasing angle (+w) moves towards Quadrant IV (cos > 0), bending RIGHT.
                // In EoSD DirectX coordinates (Y-down), downward was 90° (pi/2), where -w curved RIGHT.
                // Hence for LibGDX: left wave uses +1.4726 rad/s, mirrored right wave uses -1.4726 rad/s.
                w = mirrored ? -1.4726f : 1.4726f;
            } else if (timer < 3.67f) {
                // Turn 2 (100 ticks in EoSD): reverse curve back downward toward screen bottom (270°)
                // Exactly cancels Turn 1 rotation: 1.4726 * 1.333s = 1.963rad, 1.1781 * 1.667s = 1.963rad.
                w = mirrored ? 1.1781f : -1.1781f;
            } else {
                // Straight dive downward towards screen exit
                w = 0f;
            }

            angle += w * delta;
            float vx = (float) Math.cos(angle) * speed;
            float vy = (float) Math.sin(angle) * speed;

            entity.setX(entity.getX() + vx * delta);
            entity.setY(entity.getY() + vy * delta);
        }
    }
}

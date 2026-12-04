package com.MuhammadNurmajiid.frontend.states;

import com.MuhammadNurmajiid.frontend.objects.GameObject;
import com.MuhammadNurmajiid.frontend.objects.enemies.Boss;
import com.MuhammadNurmajiid.frontend.objects.patterns.entityStrategy.EntityMovementPattern;
import com.MuhammadNurmajiid.frontend.objects.patterns.entityStrategy.TargetPointMovement;
import com.MuhammadNurmajiid.frontend.systems.BulletManager;
import com.MuhammadNurmajiid.frontend.systems.LevelWaveManager;

import java.util.List;
import java.util.function.Supplier;

public class MidbossWaveState implements WaveState {
    private float phaseTimer = 0f;
    private static final float TIMEOUT = 20f;
    private boolean retreated = false;

    private List<Supplier<Attack>> attacks;
    private Attack currentAttack;
    private int attackCount = 0;

    private final float[] movePositions = {280f, 200f, 120f, 200f, 280f};

    @Override
    public void onEnter(LevelWaveManager manager) {
        Boss boss = manager.getBoss();
        if (boss == null || boss.isDestroyed()) {
            boss = manager.spawnBoss(280, 464, "Rumia (Midboss)", 6000);
        }
        boss.setSurvivesAtZeroHp(true);
        boss.setDamageable(false);
        boss.setCollidable(false);

        boss.setMovementPattern(glideTo(280f, 320f));

        attacks = RumiaAttacks.midbossAttacks(manager.getPlayer());
        currentAttack = null;
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        phaseTimer += delta;
        Boss boss = manager.getBoss();

        if (boss != null && !boss.isDestroyed() && phaseTimer >= 1.0f) {
            if (currentAttack == null) {
                boss.setDamageable(true);
                boss.setCollidable(true);
                startNextAttack(boss);
            }

            currentAttack.update(boss, manager.getBulletManager(), delta);

            if (currentAttack.isFinished()) {
                startNextAttack(boss);
            }
        }

        if ((phaseTimer >= TIMEOUT || (boss != null && boss.getHp() <= 0)) && !retreated) {
            retreated = true;
            BulletManager bm = manager.getBulletManager();
            if (bm != null) bm.clearEnemyBullets();
            if (boss != null) boss.destroy();

            manager.setState(new FairyWaveState2());
        }
    }

    private void startNextAttack(Boss boss) {
        currentAttack = attacks.get(attackCount % attacks.size()).get();

        int movePhase = attackCount % movePositions.length;
        attackCount++;

        float targetX = movePositions[movePhase];
        boss.setMovementPattern(glideTo(targetX, 320f));
    }

    private EntityMovementPattern glideTo(float targetX, float targetY) {
        return new TargetPointMovement(targetX, targetY, 0f) {
            private boolean initialized = false;
            private float startX, startY, elapsed = 0f;
            private final float duration = 1.0f;

            @Override
            public void move(GameObject entity, float delta) {
                if (entity == null) return;
                if (!initialized) {
                    startX = entity.getX();
                    startY = entity.getY();
                    initialized = true;
                }
                elapsed += Math.max(0f, delta);
                float u = Math.min(1f, elapsed / duration);
                if (u >= 1f) {
                    entity.setX(targetX);
                    entity.setY(targetY);
                } else {
                    float remaining = 1f - u;
                    float eased = 1f - remaining * remaining;
                    entity.setX(startX + (targetX - startX) * eased);
                    entity.setY(startY + (targetY - startY) * eased);
                }
            }
        };
    }
}

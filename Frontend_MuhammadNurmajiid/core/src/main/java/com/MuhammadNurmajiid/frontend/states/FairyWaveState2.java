package com.MuhammadNurmajiid.frontend.states;

import com.MuhammadNurmajiid.frontend.objects.Player;
import com.MuhammadNurmajiid.frontend.objects.enemies.Fairy;
import com.MuhammadNurmajiid.frontend.objects.patterns.entityStrategy.DiveAndBankMovement;
import com.MuhammadNurmajiid.frontend.objects.patterns.entityStrategy.EntityMovementPattern;
import com.MuhammadNurmajiid.frontend.objects.patterns.ShootingPattern;
import com.MuhammadNurmajiid.frontend.objects.patterns.shootingStrategy.SpreadShot;
import com.MuhammadNurmajiid.frontend.systems.LevelWaveManager;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class FairyWaveState2 implements WaveState {
    private float waveTimer = 0f;
    private Queue<SpawnEvent> timelineQueue = new LinkedList<>();

    @Override
    public void onEnter(LevelWaveManager manager) {
        waveTimer = 0f;
        timelineQueue.clear();
        buildStage1Timeline(manager.getPlayer());
    }

    @Override
    public void update(LevelWaveManager manager, float delta) {
        waveTimer += delta;
        while (!timelineQueue.isEmpty() && timelineQueue.peek().getTriggerTime() < waveTimer) {
            timelineQueue.poll().execute(manager);
        }

        updateActiveFairies(manager, delta);

        boolean waveFinished = (timelineQueue.isEmpty() && manager.areAllFairiesDefeated()) || waveTimer > 18.0f;
        if (waveFinished) {
            manager.setState(new BossPhase1State());
        }
    }

    private void buildStage1Timeline(Player player) {
        // 1. Red fairies return with barrage
        for (int i = 0; i < 6; i++) {
            float time = 2.0f + i * 0.5f;
            timelineQueue.add(new SpawnEvent(time, 100f + i * 20f, 480f, "Red Barrage Fairy", 8,
                new DiveAndBankMovement(130f, (float) Math.toRadians(270), 1.67f, 1.1781f, 1.67f),
                new SpreadShot(120f, 3, 45f, 10, player, "bullet_danmaku_red"), null, "RED"));
        }

        // 2. Four waves of blue two-column fairies
        for (int wave = 0; wave < 4; wave++) {
            float baseTime = 6.0f + wave * 2.0f;
            for (int i = 0; i < 2; i++) {
                float x = (i == 0) ? 280f : 320f; // Two columns
                timelineQueue.add(new SpawnEvent(baseTime, x, 480f, "Blue Column Fairy", 8,
                    new DiveAndBankMovement(140f, (float) Math.toRadians(270), 1.67f, 0.785f, 1.67f),
                    null));
            }
        }
    }

    private void updateActiveFairies(LevelWaveManager manager, float delta) {
        List<Fairy> fairies = manager.getFairies();
        if (fairies != null) {
            var fIter = fairies.iterator();
            while (fIter.hasNext()) {
                Fairy fairy = fIter.next();
                if (fairy == null || fairy.isDestroyed() || fairy.isOffScreen(416, 464)) {
                    if (fairy != null && !fairy.isDestroyed()) fairy.destroy();
                    fIter.remove();
                    continue;
                }
                boolean insidePlayfield = fairy.getX() >= 20 && fairy.getX() <= 420 && fairy.getY() >= 0 && fairy.getY() <= 464;
                if (fairy.getShootingPattern() != null && fairy.canShoot(delta) && insidePlayfield) {
                    fairy.shootBullet(manager.getBulletManager());
                }
            }
        }
    }
}

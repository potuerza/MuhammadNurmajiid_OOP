package com.MuhammadNurmajiid.frontend.states;

import com.MuhammadNurmajiid.frontend.objects.enemies.Boss;
import com.MuhammadNurmajiid.frontend.systems.LevelWaveManager;

public class StageClearState implements WaveState {
    // TODO: Implement @Override methods from WaveState:
    @Override
    public void onEnter(LevelWaveManager manager) {
        System.out.println("You completed the Stagie");
        Boss boss = manager.getBoss();
        if (boss != null && !boss.isDestroyed()) {
            boss.destroy();
        }
    }
    @Override
    public void update(LevelWaveManager manager, float delta) {

        // 1. When entering the state, print a stage clear message, then get the boss from manager.
        //    (HINT: Use the Helper in LevelWaveManager!)
        //    1.1. Check! if `boss != null && !boss.isDestroyed()`
        //    1.2. Then destroy that boss (preparation for when the boss is added in CS).
        // 2. Just leave update(manager, delta) empty.
    }
}

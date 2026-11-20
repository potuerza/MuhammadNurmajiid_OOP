package com.MuhammadNurmajiid.frontend.states;

import com.MuhammadNurmajiid.frontend.systems.LevelWaveManager;

public interface WaveState {
    // TODO: Fill in according to the UML!
    void onEnter(LevelWaveManager manager);
    void update(LevelWaveManager manager, float delta);
}

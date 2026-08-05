package com.foldedearth.home.data.range;

public interface RangeRepository {
    interface Listener {
        void onRangeStateChanged(RangeUiState state);
    }

    RangeUiState getState();

    void start(Listener listener);

    void stop();

    void cycleDriveMode();
}
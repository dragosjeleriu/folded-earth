package com.foldedearth.home.data.range;

public interface RangeRepository {
    RangeUiState getState();

    void cycleDriveMode();
}

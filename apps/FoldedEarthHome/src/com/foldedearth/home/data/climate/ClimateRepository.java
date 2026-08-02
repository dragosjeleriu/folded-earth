package com.foldedearth.home.data.climate;

public interface ClimateRepository {
    ClimateUiState getState();

    void cycleFanLevel();

    void toggleAirConditioning();

    void cycleSeatHeating();
}

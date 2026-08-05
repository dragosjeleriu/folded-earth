package com.foldedearth.home.data.climate;

public interface ClimateRepository {
    interface Listener {
        void onClimateStateChanged(ClimateUiState state);
    }

    ClimateUiState getState();

    void start(Listener listener);

    void stop();

    void cycleFanLevel();

    void toggleAirConditioning();

    void cycleSeatHeating();
}
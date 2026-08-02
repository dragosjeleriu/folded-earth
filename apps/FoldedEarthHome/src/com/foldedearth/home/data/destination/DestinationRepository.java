package com.foldedearth.home.data.destination;

public interface DestinationRepository {
    DestinationUiState getState();

    void startNavigation();
}

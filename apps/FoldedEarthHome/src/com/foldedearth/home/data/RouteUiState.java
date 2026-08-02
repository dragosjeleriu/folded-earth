package com.foldedearth.home.data;

public final class RouteUiState {
    public final String distanceValue;
    public final String distanceUnit;
    public final String instruction;
    public final String roadName;
    public final String destinationName;
    public final String destinationSummary;
    public final String arrivalTime;
    public final String arrivalLabel;

    public RouteUiState(
            String distanceValue,
            String distanceUnit,
            String instruction,
            String roadName,
            String destinationName,
            String destinationSummary,
            String arrivalTime,
            String arrivalLabel) {
        this.distanceValue = distanceValue;
        this.distanceUnit = distanceUnit;
        this.instruction = instruction;
        this.roadName = roadName;
        this.destinationName = destinationName;
        this.destinationSummary = destinationSummary;
        this.arrivalTime = arrivalTime;
        this.arrivalLabel = arrivalLabel;
    }
}
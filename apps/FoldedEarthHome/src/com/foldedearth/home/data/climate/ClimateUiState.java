package com.foldedearth.home.data.climate;

public final class ClimateUiState {
    private final boolean mAvailable;
    private final String mTemperatureValue;
    private final String mTemperatureUnit;
    private final int mFanLevel;
    private final boolean mAirConditioningOn;
    private final int mSeatHeatingLevel;
    private final boolean mClimatePowerOn;

    public ClimateUiState(
            boolean available,
            String temperatureValue,
            String temperatureUnit,
            int fanLevel,
            boolean climatePowerOn,
            boolean airConditioningOn,
            int seatHeatingLevel) {
        mAvailable = available;
        mTemperatureValue = temperatureValue;
        mTemperatureUnit = temperatureUnit;
        mFanLevel = fanLevel;
        mClimatePowerOn = climatePowerOn;
        mAirConditioningOn = airConditioningOn;
        mSeatHeatingLevel = seatHeatingLevel;
    }

    public boolean isAvailable() {
        return mAvailable;
    }

    public boolean isClimatePowerOn() {
        return mClimatePowerOn;
    }

    public String getTemperatureValue() {
        return mTemperatureValue;
    }

    public String getTemperatureUnit() {
        return mTemperatureUnit;
    }

    public int getFanLevel() {
        return mFanLevel;
    }

    public boolean isAirConditioningOn() {
        return mAirConditioningOn;
    }

    public int getSeatHeatingLevel() {
        return mSeatHeatingLevel;
    }
}

package com.foldedearth.home.data.climate;

import android.content.Context;

import com.foldedearth.home.R;

public final class DemoClimateRepository implements ClimateRepository {
    private final Context mContext;

    private int mFanLevel = 3;
    private boolean mAirConditioningOn = true;
    private int mSeatHeatingLevel = 2;

    public DemoClimateRepository(Context context) {
        mContext = context.getApplicationContext();
    }

    @Override
    public ClimateUiState getState() {
        return new ClimateUiState(
                true,
                mContext.getString(R.string.fe_climate_temperature_value),
                mContext.getString(R.string.fe_climate_temperature_unit),
                mFanLevel,
                mAirConditioningOn,
                mSeatHeatingLevel);
    }

    @Override
    public void cycleFanLevel() {
        mFanLevel = (mFanLevel + 1) % 5;
    }

    @Override
    public void toggleAirConditioning() {
        mAirConditioningOn = !mAirConditioningOn;
    }

    @Override
    public void cycleSeatHeating() {
        mSeatHeatingLevel = (mSeatHeatingLevel + 1) % 4;
    }
}

package com.foldedearth.home.data.climate;

import android.content.Context;

import com.foldedearth.home.R;

public final class DemoClimateRepository implements ClimateRepository {
    private final Context mContext;

    private int mFanLevel = 3;
    private boolean mAirConditioningOn = true;
    private int mSeatHeatingLevel = 2;
    private Listener mListener;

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
                true,
                mAirConditioningOn,
                mSeatHeatingLevel);
    }

    @Override
    public void start(Listener listener) {
        mListener = listener;
        publishState();
    }

    @Override
    public void stop() {
        mListener = null;
    }

    private void publishState() {
        if (mListener != null) {
            mListener.onClimateStateChanged(getState());
        }
    }

    @Override
    public void cycleFanLevel() {
        mFanLevel = (mFanLevel + 1) % 5;
        publishState();
    }

    @Override
    public void toggleAirConditioning() {
        mAirConditioningOn = !mAirConditioningOn;
        publishState();
    }

    @Override
    public void cycleSeatHeating() {
        mSeatHeatingLevel = (mSeatHeatingLevel + 1) % 4;
        publishState();
    }
}

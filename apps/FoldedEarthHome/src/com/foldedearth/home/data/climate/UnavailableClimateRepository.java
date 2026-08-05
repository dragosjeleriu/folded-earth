package com.foldedearth.home.data.climate;

import android.content.Context;

import com.foldedearth.home.R;

public final class UnavailableClimateRepository implements ClimateRepository {
    private final Context mContext;

    public UnavailableClimateRepository(Context context) {
        mContext = context.getApplicationContext();
    }

    @Override
    public ClimateUiState getState() {
        return new ClimateUiState(
                false,
                mContext.getString(R.string.fe_climate_unavailable_value),
                "",
                0,
                false,
                false,
                0);
    }

    @Override
    public void start(Listener listener) {
        listener.onClimateStateChanged(getState());
    }

    @Override
    public void stop() {}

    @Override
    public void cycleFanLevel() {}

    @Override
    public void toggleAirConditioning() {}

    @Override
    public void cycleSeatHeating() {}
}

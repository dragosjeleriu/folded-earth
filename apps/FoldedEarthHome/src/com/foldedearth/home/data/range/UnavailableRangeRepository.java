package com.foldedearth.home.data.range;

import android.content.Context;

import com.foldedearth.home.R;

public final class UnavailableRangeRepository implements RangeRepository {
    private final Context mContext;

    public UnavailableRangeRepository(Context context) {
        mContext = context.getApplicationContext();
    }

    @Override
    public void start(Listener listener) {
        listener.onRangeStateChanged(getState());
    }

    @Override
    public void stop() {}

    @Override
    public RangeUiState getState() {
        return new RangeUiState(
                false,
                0,
                0,
                mContext.getString(R.string.fe_range_unavailable_mode));
    }

    @Override
    public void cycleDriveMode() {}
}

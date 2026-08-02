package com.foldedearth.home.data.destination;

import android.content.Context;

import com.foldedearth.home.R;

public final class DemoDestinationRepository implements DestinationRepository {
    private final Context mContext;
    private boolean mNavigating;

    public DemoDestinationRepository(Context context) {
        mContext = context.getApplicationContext();
    }

    @Override
    public DestinationUiState getState() {
        return new DestinationUiState(
                true,
                mNavigating,
                mContext.getString(R.string.fe_destination_name),
                mContext.getString(R.string.fe_destination_summary),
                mContext.getString(
                        mNavigating ? R.string.fe_navigating_label : R.string.fe_nav_navigate));
    }

    @Override
    public void startNavigation() {
        mNavigating = true;
    }
}

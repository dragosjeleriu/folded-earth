package com.foldedearth.home.data.destination;

import android.content.Context;

import com.foldedearth.home.R;

public final class UnavailableDestinationRepository implements DestinationRepository {
    private final Context mContext;

    public UnavailableDestinationRepository(Context context) {
        mContext = context.getApplicationContext();
    }

    @Override
    public DestinationUiState getState() {
        return new DestinationUiState(
                false,
                false,
                mContext.getString(R.string.fe_destination_unavailable_title),
                mContext.getString(R.string.fe_destination_unavailable_summary),
                mContext.getString(R.string.fe_nav_navigate));
    }

    @Override
    public void startNavigation() {}
}

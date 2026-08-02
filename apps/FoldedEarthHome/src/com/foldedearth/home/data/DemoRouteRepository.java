package com.foldedearth.home.data;

import android.content.Context;

import com.foldedearth.home.R;

public final class DemoRouteRepository {
    private final Context mContext;

    public DemoRouteRepository(Context context) {
        mContext = context.getApplicationContext();
    }

    public RouteUiState getCurrentRoute() {
        return new RouteUiState(
                mContext.getString(R.string.fe_turn_distance_value),
                mContext.getString(R.string.fe_turn_distance_unit),
                mContext.getString(R.string.fe_turn_instruction),
                mContext.getString(R.string.fe_turn_road),
                mContext.getString(R.string.fe_destination_name),
                mContext.getString(R.string.fe_destination_summary),
                mContext.getString(R.string.fe_arrival_time),
                mContext.getString(R.string.fe_arrival_label));
    }
}
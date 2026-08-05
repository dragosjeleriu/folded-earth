package com.foldedearth.home.data.range;

import android.content.Context;

import com.foldedearth.home.R;

public final class DemoRangeRepository implements RangeRepository {
    private static final int ENERGY_PERCENT = 78;

    private final Context mContext;
    private final DriveMode[] mDriveModes;
    private int mDriveModeIndex;
    private Listener mListener;

    public DemoRangeRepository(Context context) {
        mContext = context.getApplicationContext();
        mDriveModes =
                new DriveMode[] {
                    new DriveMode(R.string.fe_drive_mode_eco, 236),
                    new DriveMode(R.string.fe_drive_mode_comfort, 218),
                    new DriveMode(R.string.fe_drive_mode_sport, 194),
                };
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
            mListener.onRangeStateChanged(getState());
        }
    }

    @Override
    public RangeUiState getState() {
        DriveMode driveMode = mDriveModes[mDriveModeIndex];
        return new RangeUiState(
                true,
                ENERGY_PERCENT,
                driveMode.mEstimatedRangeKm,
                mContext.getString(driveMode.mNameResource));
    }

    @Override
    public void cycleDriveMode() {
        mDriveModeIndex = (mDriveModeIndex + 1) % mDriveModes.length;
        publishState();
    }

    private static final class DriveMode {
        private final int mNameResource;
        private final int mEstimatedRangeKm;

        private DriveMode(int nameResource, int estimatedRangeKm) {
            mNameResource = nameResource;
            mEstimatedRangeKm = estimatedRangeKm;
        }
    }
}

package com.foldedearth.home.data.range;

public final class RangeUiState {
    private final boolean mAvailable;
    private final int mEnergyPercent;
    private final int mEstimatedRangeKm;
    private final String mDriveMode;

    public RangeUiState(
            boolean available,
            int energyPercent,
            int estimatedRangeKm,
            String driveMode) {
        mAvailable = available;
        mEnergyPercent = Math.max(0, Math.min(100, energyPercent));
        mEstimatedRangeKm = Math.max(0, estimatedRangeKm);
        mDriveMode = driveMode;
    }

    public boolean isAvailable() {
        return mAvailable;
    }

    public int getEnergyPercent() {
        return mEnergyPercent;
    }

    public int getEstimatedRangeKm() {
        return mEstimatedRangeKm;
    }

    public String getDriveMode() {
        return mDriveMode;
    }
}

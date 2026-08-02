package com.foldedearth.home.data.destination;

public final class DestinationUiState {
    private final boolean mAvailable;
    private final boolean mNavigating;
    private final String mName;
    private final String mSummary;
    private final String mActionLabel;

    public DestinationUiState(
            boolean available,
            boolean navigating,
            String name,
            String summary,
            String actionLabel) {
        mAvailable = available;
        mNavigating = navigating;
        mName = name;
        mSummary = summary;
        mActionLabel = actionLabel;
    }

    public boolean isAvailable() {
        return mAvailable;
    }

    public boolean isNavigating() {
        return mNavigating;
    }

    public String getName() {
        return mName;
    }

    public String getSummary() {
        return mSummary;
    }

    public String getActionLabel() {
        return mActionLabel;
    }
}

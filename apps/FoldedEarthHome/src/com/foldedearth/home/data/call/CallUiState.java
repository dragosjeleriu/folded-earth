package com.foldedearth.home.data.call;

public final class CallUiState {
    private final boolean mAvailable;
    private final boolean mCallActive;
    private final String mInitials;
    private final String mName;
    private final String mSubtitle;

    public CallUiState(
            boolean available,
            boolean callActive,
            String initials,
            String name,
            String subtitle) {
        mAvailable = available;
        mCallActive = callActive;
        mInitials = initials;
        mName = name;
        mSubtitle = subtitle;
    }

    public boolean isAvailable() {
        return mAvailable;
    }

    public boolean isCallActive() {
        return mCallActive;
    }

    public String getInitials() {
        return mInitials;
    }

    public String getName() {
        return mName;
    }

    public String getSubtitle() {
        return mSubtitle;
    }
}

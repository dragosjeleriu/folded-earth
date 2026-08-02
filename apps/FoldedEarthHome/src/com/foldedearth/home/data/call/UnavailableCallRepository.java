package com.foldedearth.home.data.call;

import android.content.Context;

import com.foldedearth.home.R;

public final class UnavailableCallRepository implements CallRepository {
    private final Context mContext;

    public UnavailableCallRepository(Context context) {
        mContext = context.getApplicationContext();
    }

    @Override
    public CallUiState getState() {
        return new CallUiState(
                false,
                false,
                mContext.getString(R.string.fe_contact_unavailable_initials),
                mContext.getString(R.string.fe_calls_unavailable_title),
                mContext.getString(R.string.fe_calls_unavailable_subtitle));
    }

    @Override
    public void startCall() {}

    @Override
    public void endCall() {}
}

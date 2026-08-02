package com.foldedearth.home.data.call;

import android.content.Context;

import com.foldedearth.home.R;

public final class DemoCallRepository implements CallRepository {
    private final Context mContext;
    private boolean mCallActive;

    public DemoCallRepository(Context context) {
        mContext = context.getApplicationContext();
    }

    @Override
    public CallUiState getState() {
        return new CallUiState(
                true,
                mCallActive,
                mContext.getString(R.string.fe_contact_initials),
                mContext.getString(R.string.fe_contact_name),
                mContext.getString(
                        mCallActive ? R.string.fe_calling_status : R.string.fe_contact_type));
    }

    @Override
    public void startCall() {
        mCallActive = true;
    }

    @Override
    public void endCall() {
        mCallActive = false;
    }
}

package com.foldedearth.home.data.media;

import android.content.Context;

import com.foldedearth.home.R;

public final class UnavailableMediaRepository implements MediaRepository {
    private final Context mContext;

    public UnavailableMediaRepository(Context context) {
        mContext = context.getApplicationContext();
    }

    @Override
    public MediaUiState getState() {
        return new MediaUiState(
                false,
                false,
                0,
                mContext.getString(R.string.fe_media_unavailable_title),
                mContext.getString(R.string.fe_media_unavailable_artist),
                mContext.getString(R.string.fe_media_elapsed_start),
                mContext.getString(R.string.fe_media_elapsed_start),
                0f);
    }

    @Override
    public void skipToPrevious() {}

    @Override
    public void togglePlayback() {}

    @Override
    public void skipToNext() {}
}

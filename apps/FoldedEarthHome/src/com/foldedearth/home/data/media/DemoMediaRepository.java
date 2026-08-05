package com.foldedearth.home.data.media;

import android.content.Context;

import com.foldedearth.home.R;

public final class DemoMediaRepository implements MediaRepository {
    private final Context mContext;
    private final Track[] mTracks;

    private int mTrackIndex;
    private boolean mPlaying;
    private Listener mListener;

    public DemoMediaRepository(Context context) {
        mContext = context.getApplicationContext();
        mTracks =
                new Track[] {
                    new Track(
                            R.string.fe_media_title,
                            R.string.fe_media_artist,
                            R.string.fe_media_elapsed,
                            R.string.fe_media_duration,
                            88f / 225f),
                    new Track(
                            R.string.fe_media_title_second,
                            R.string.fe_media_artist_second,
                            R.string.fe_media_elapsed_start,
                            R.string.fe_media_duration_second,
                            0f),
                    new Track(
                            R.string.fe_media_title_third,
                            R.string.fe_media_artist_third,
                            R.string.fe_media_elapsed_start,
                            R.string.fe_media_duration_third,
                            0f),
                };
    }

    @Override
    public void start(Listener listener) {
        mListener = listener;
        notifyStateChanged();
    }

    @Override
    public void stop() {
        mListener = null;
    }

    private void notifyStateChanged() {
        if (mListener != null) {
            mListener.onMediaStateChanged(getState());
        }
    }

    @Override
    public MediaUiState getState() {
        Track track = mTracks[mTrackIndex];
        return new MediaUiState(
                true,
                mPlaying,
                null,
                null,
                R.drawable.forest_drive_album_art,
                mContext.getString(track.mTitleResource),
                mContext.getString(track.mArtistResource),
                mContext.getString(track.mElapsedResource),
                mContext.getString(track.mDurationResource),
                track.mProgressFraction);
    }

    @Override
    public void skipToPrevious() {
        mTrackIndex = (mTrackIndex + mTracks.length - 1) % mTracks.length;
        notifyStateChanged();
    }

    @Override
    public void togglePlayback() {
        mPlaying = !mPlaying;
        notifyStateChanged();
    }

    @Override
    public void skipToNext() {
        mTrackIndex = (mTrackIndex + 1) % mTracks.length;
        notifyStateChanged();
    }
    private static final class Track {
        private final int mTitleResource;
        private final int mArtistResource;
        private final int mElapsedResource;
        private final int mDurationResource;
        private final float mProgressFraction;

        private Track(
                int titleResource,
                int artistResource,
                int elapsedResource,
                int durationResource,
                float progressFraction) {
            mTitleResource = titleResource;
            mArtistResource = artistResource;
            mElapsedResource = elapsedResource;
            mDurationResource = durationResource;
            mProgressFraction = progressFraction;
        }
    }
}

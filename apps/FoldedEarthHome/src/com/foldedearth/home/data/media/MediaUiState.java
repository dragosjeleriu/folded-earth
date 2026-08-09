package com.foldedearth.home.data.media;

import android.graphics.Bitmap;
import android.net.Uri;

public final class MediaUiState {
    private final boolean mAvailable;
    private final boolean mPlaying;
    private final Bitmap mArtworkBitmap;
    private final Uri mArtworkUri;
    private final int mArtworkResource;
    private final String mTitle;
    private final String mArtist;
    private final String mElapsed;
    private final String mDuration;
    private final float mProgressFraction;

    public MediaUiState(
            boolean available,
            boolean playing,
            Bitmap artworkBitmap,
            Uri artworkUri,
            int artworkResource,
            String title,
            String artist,
            String elapsed,
            String duration,
            float progressFraction) {
        mAvailable = available;
        mPlaying = playing;
        mArtworkBitmap = artworkBitmap;
        mArtworkUri = artworkUri;
        mArtworkResource = artworkResource;
        mTitle = title;
        mArtist = artist;
        mElapsed = elapsed;
        mDuration = duration;
        mProgressFraction =
                Float.isFinite(progressFraction)
                        ? Math.max(0f, Math.min(1f, progressFraction))
                        : 0f;
    }

    public boolean isAvailable() {
        return mAvailable;
    }

    public boolean isPlaying() {
        return mPlaying;
    }

    public Bitmap getArtworkBitmap() {
        return mArtworkBitmap;
    }

    public Uri getArtworkUri() {
        return mArtworkUri;
    }

    public int getArtworkResource() {
        return mArtworkResource;
    }

    public String getTitle() {
        return mTitle;
    }

    public String getArtist() {
        return mArtist;
    }

    public String getElapsed() {
        return mElapsed;
    }

    public String getDuration() {
        return mDuration;
    }

    public float getProgressFraction() {
        return mProgressFraction;
    }
}

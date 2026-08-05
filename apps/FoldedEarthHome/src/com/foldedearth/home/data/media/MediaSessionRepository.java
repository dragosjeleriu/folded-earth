package com.foldedearth.home.data.media;

import android.content.Context;
import android.media.MediaDescription;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.graphics.Bitmap;
import android.net.Uri;

import com.foldedearth.home.R;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class MediaSessionRepository implements MediaRepository {
    private static final String TAG = "FoldedEarthMedia";
    private static final long PROGRESS_UPDATE_INTERVAL_MS = 1000L;
    
    private final Context mContext;
    private final MediaRepository mFallback;
    private final MediaSessionManager mSessionManager;
    private final Handler mMainHandler;
    private final Runnable mProgressTicker = this::handleProgressTick;
    
    private Listener mListener;
    private MediaController mController;
    private MediaUiState mState;
    private boolean mStarted;

    private final Listener mFallbackListener =
            state -> {
                if (mController == null) {
                    publishState(state);
                }
            };

    private final MediaSessionManager.OnActiveSessionsChangedListener mSessionsListener =
            this::handleActiveSessions;

    private final MediaController.Callback mControllerCallback =
            new MediaController.Callback() {
                @Override
                public void onMetadataChanged(MediaMetadata metadata) {
                    publishControllerState();
                }

                @Override
                public void onPlaybackStateChanged(PlaybackState state) {
                    publishControllerState();
                    updateProgressTicker();
                }

                @Override
                public void onSessionDestroyed() {
                    refreshSessions();
                }
            };

    public MediaSessionRepository(Context context, MediaRepository fallback) {
        mContext = context.getApplicationContext();
        mFallback = Objects.requireNonNull(fallback);
        mSessionManager = mContext.getSystemService(MediaSessionManager.class);
        mMainHandler = new Handler(Looper.getMainLooper());
        mState = mFallback.getState();
    }

    @Override
    public MediaUiState getState() {
        return mState;
    }

    @Override
    public void start(Listener listener) {
        mListener = Objects.requireNonNull(listener);

        if (mStarted) {
            publishState(mState);
            return;
        }

        mStarted = true;
        mFallback.start(mFallbackListener);

        if (mSessionManager == null) {
            Log.w(TAG, "MediaSessionManager is unavailable; using demo media");
            return;
        }

        try {
            mSessionManager.addOnActiveSessionsChangedListener(
                    mSessionsListener,
                    null,
                    mMainHandler);
            refreshSessions();
        } catch (SecurityException exception) {
            Log.e(TAG, "MEDIA_CONTENT_CONTROL was not granted", exception);
            switchController(null);
        }
    }

    @Override
    public void stop() {
        if (!mStarted) {
            mListener = null;
            return;
        }

        if (mSessionManager != null) {
            mSessionManager.removeOnActiveSessionsChangedListener(mSessionsListener);
        }

        detachController();
        mFallback.stop();
        mStarted = false;
        mListener = null;
    }

    @Override
    public void skipToPrevious() {
        if (mController == null) {
            mFallback.skipToPrevious();
            return;
        }

        mController.getTransportControls().skipToPrevious();
    }

    @Override
    public void togglePlayback() {
        if (mController == null) {
            mFallback.togglePlayback();
            return;
        }

        if (isPlaybackActive(mController.getPlaybackState())) {
            mController.getTransportControls().pause();
        } else {
            mController.getTransportControls().play();
        }
    }

    @Override
    public void skipToNext() {
        if (mController == null) {
            mFallback.skipToNext();
            return;
        }

        mController.getTransportControls().skipToNext();
    }

    private void refreshSessions() {
        if (!mStarted || mSessionManager == null) {
            return;
        }

        try {
            handleActiveSessions(mSessionManager.getActiveSessions(null));
        } catch (SecurityException exception) {
            Log.e(TAG, "Unable to read active media sessions", exception);
            switchController(null);
        }
    }

    private void handleActiveSessions(List<MediaController> controllers) {
        if (!mStarted) {
            return;
        }

        MediaController selectedController = selectController(controllers);
        switchController(selectedController);
    }

    private MediaController selectController(List<MediaController> controllers) {
        if (controllers == null || controllers.isEmpty()) {
            return null;
        }

        // Prefer a session which is actively producing or preparing playback.
        for (MediaController controller : controllers) {
            if (isPlaybackActive(controller.getPlaybackState())) {
                return controller;
            }
        }

        // Otherwise retain a paused/stopped session with useful metadata.
        for (MediaController controller : controllers) {
            PlaybackState playbackState = controller.getPlaybackState();
            boolean hasError =
                    playbackState != null
                            && playbackState.getState() == PlaybackState.STATE_ERROR;

            if (!hasError && controller.getMetadata() != null) {
                return controller;
            }
        }

        return null;
    }

    private void switchController(MediaController newController) {
        if (isSameSession(mController, newController)) {
            publishControllerState();
            updateProgressTicker();
            return;
        }

        detachController();
        mController = newController;

        if (mController == null) {
            Log.i(TAG, "No usable media session; using demo media");
            publishState(mFallback.getState());
            return;
        }

        Log.i(TAG, "Using media session from " + mController.getPackageName());
        mController.registerCallback(mControllerCallback, mMainHandler);
        publishControllerState();
        updateProgressTicker();
    }

    private void detachController() {
        mMainHandler.removeCallbacks(mProgressTicker);
        if (mController != null) {
            mController.unregisterCallback(mControllerCallback);
            mController = null;
        }
    }

    private boolean isSameSession(
            MediaController first, MediaController second) {
        if (first == null || second == null) {
            return first == second;
        }

        return Objects.equals(
                first.getSessionToken(),
                second.getSessionToken());
    }

    private void publishControllerState() {
        if (mController == null) {
            publishState(mFallback.getState());
            return;
        }

        publishState(createUiState(mController));
    }

    private void publishState(MediaUiState state) {
        mState = state;

        if (mListener != null) {
            mListener.onMediaStateChanged(state);
        }
    }

    private MediaUiState createUiState(MediaController controller) {
        MediaUiState fallbackState = mFallback.getState();
        MediaMetadata metadata = controller.getMetadata();
        PlaybackState playbackState = controller.getPlaybackState();

        MediaDescription description =
                metadata != null ? metadata.getDescription() : null;
        
        Bitmap artworkBitmap =
                description != null ? description.getIconBitmap() : null;

        Uri artworkUri =
                description != null ? description.getIconUri() : null;

        CharSequence title =
                firstNonEmpty(
                        metadata != null
                                ? metadata.getText(MediaMetadata.METADATA_KEY_TITLE)
                                : null,
                        description != null ? description.getTitle() : null);

        CharSequence artist =
                firstNonEmpty(
                        metadata != null
                                ? metadata.getText(MediaMetadata.METADATA_KEY_ARTIST)
                                : null,
                        metadata != null
                                ? metadata.getText(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                                : null,
                        description != null ? description.getSubtitle() : null);

        long duration =
                metadata != null
                        ? Math.max(
                                0L,
                                metadata.getLong(MediaMetadata.METADATA_KEY_DURATION))
                        : 0L;

        long position = calculatePosition(playbackState, duration);
        boolean playing = isPlaybackActive(playbackState);

        String elapsedText =
                duration > 0L
                        ? formatTime(position)
                        : mContext.getString(R.string.fe_media_time_unknown);

        String durationText =
                duration > 0L
                        ? formatTime(duration)
                        : mContext.getString(R.string.fe_media_time_unknown);

        float progress =
                duration > 0L
                        ? (float) position / (float) duration
                        : 0f;

        return new MediaUiState(
                true,
                playing,
                artworkBitmap,
                artworkUri,
                fallbackState.getArtworkResource(),
                !TextUtils.isEmpty(title)
                        ? title.toString()
                        : mContext.getString(R.string.fe_media_unknown_title),
                !TextUtils.isEmpty(artist)
                        ? artist.toString()
                        : mContext.getString(R.string.fe_media_unknown_artist),
                elapsedText,
                durationText,
                progress);
    }

    private long calculatePosition(
            PlaybackState playbackState, long duration) {
        if (playbackState == null) {
            return 0L;
        }

        long position = Math.max(0L, playbackState.getPosition());

        if (playbackState.getState() == PlaybackState.STATE_PLAYING
                && playbackState.getLastPositionUpdateTime() > 0L) {
            long elapsedSinceUpdate =
                    Math.max(
                            0L,
                            SystemClock.elapsedRealtime()
                                    - playbackState.getLastPositionUpdateTime());

            position +=
                    Math.round(
                            elapsedSinceUpdate
                                    * playbackState.getPlaybackSpeed());
        }

        if (duration > 0L) {
            position = Math.min(position, duration);
        }

        return Math.max(0L, position);
    }

    private boolean isPlaybackActive(PlaybackState state) {
        if (state == null) {
            return false;
        }

        switch (state.getState()) {
            case PlaybackState.STATE_PLAYING:
            case PlaybackState.STATE_BUFFERING:
            case PlaybackState.STATE_CONNECTING:
            case PlaybackState.STATE_FAST_FORWARDING:
            case PlaybackState.STATE_REWINDING:
            case PlaybackState.STATE_SKIPPING_TO_NEXT:
            case PlaybackState.STATE_SKIPPING_TO_PREVIOUS:
            case PlaybackState.STATE_SKIPPING_TO_QUEUE_ITEM:
                return true;

            default:
                return false;
        }
    }

    private CharSequence firstNonEmpty(CharSequence... values) {
        for (CharSequence value : values) {
            if (!TextUtils.isEmpty(value)) {
                return value;
            }
        }

        return null;
    }

    private String formatTime(long milliseconds) {
        long totalSeconds = Math.max(0L, milliseconds / 1000L);
        long hours = totalSeconds / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;

        if (hours > 0L) {
            return String.format(
                    Locale.getDefault(),
                    "%d:%02d:%02d",
                    hours,
                    minutes,
                    seconds);
        }

        return String.format(
                Locale.getDefault(),
                "%d:%02d",
                minutes,
                seconds);
    }

    private void handleProgressTick() {
        if (!shouldUpdateProgress()) {
            return;
        }

        publishControllerState();
        mMainHandler.postDelayed(
                mProgressTicker,
                PROGRESS_UPDATE_INTERVAL_MS);
    }

    private void updateProgressTicker() {
        mMainHandler.removeCallbacks(mProgressTicker);

        if (shouldUpdateProgress()) {
            mMainHandler.postDelayed(
                    mProgressTicker,
                    PROGRESS_UPDATE_INTERVAL_MS);
        }
    }

    private boolean shouldUpdateProgress() {
        if (!mStarted || mController == null) {
            return false;
        }

        PlaybackState state = mController.getPlaybackState();
        return state != null
                && state.getState() == PlaybackState.STATE_PLAYING
                && state.getPlaybackSpeed() != 0f;
    }
}
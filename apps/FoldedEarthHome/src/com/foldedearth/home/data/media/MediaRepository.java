package com.foldedearth.home.data.media;

public interface MediaRepository {
    interface Listener {
        void onMediaStateChanged(MediaUiState state);
    }

    MediaUiState getState();

    /**
     * Starts observing media state. Implementations must immediately deliver
     * their current state to the listener.
     */
    void start(Listener listener);

    /**
     * Stops observation and releases callbacks owned by the repository.
     */
    void stop();

    void skipToPrevious();

    void togglePlayback();

    void skipToNext();
}
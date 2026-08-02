package com.foldedearth.home.data.media;

public interface MediaRepository {
    MediaUiState getState();

    void skipToPrevious();

    void togglePlayback();

    void skipToNext();
}

package com.foldedearth.home.data.call;

public interface CallRepository {
    CallUiState getState();

    void startCall();

    void endCall();
}

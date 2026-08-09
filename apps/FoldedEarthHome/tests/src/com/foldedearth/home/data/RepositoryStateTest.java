package com.foldedearth.home.data;

import static com.google.common.truth.Truth.assertThat;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.foldedearth.home.R;
import com.foldedearth.home.data.call.CallUiState;
import com.foldedearth.home.data.call.DemoCallRepository;
import com.foldedearth.home.data.call.UnavailableCallRepository;
import com.foldedearth.home.data.climate.ClimateUiState;
import com.foldedearth.home.data.climate.DemoClimateRepository;
import com.foldedearth.home.data.climate.UnavailableClimateRepository;
import com.foldedearth.home.data.destination.DemoDestinationRepository;
import com.foldedearth.home.data.destination.DestinationUiState;
import com.foldedearth.home.data.destination.UnavailableDestinationRepository;
import com.foldedearth.home.data.media.DemoMediaRepository;
import com.foldedearth.home.data.media.MediaUiState;
import com.foldedearth.home.data.media.UnavailableMediaRepository;
import com.foldedearth.home.data.range.DemoRangeRepository;
import com.foldedearth.home.data.range.RangeUiState;
import com.foldedearth.home.data.range.UnavailableRangeRepository;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicReference;

@RunWith(AndroidJUnit4.class)
public final class RepositoryStateTest {
    private Context mContext;

    @Before
    public void setUp() {
        mContext = ApplicationProvider.getApplicationContext();
    }

    @Test
    public void routeRepository_providesMetricRoute() {
        RouteUiState state = new DemoRouteRepository(mContext).getCurrentRoute();

        assertThat(state.distanceUnit).isEqualTo("km");
        assertThat(state.distanceValue).isNotEmpty();
        assertThat(state.instruction).isNotEmpty();
        assertThat(state.destinationName).isNotEmpty();
    }

    @Test
    public void demoMediaRepository_transitionsAndWrapsTracks() {
        DemoMediaRepository repository = new DemoMediaRepository(mContext);
        AtomicReference<MediaUiState> publishedState = new AtomicReference<>();
        repository.start(publishedState::set);

        assertThat(publishedState.get().getTitle())
                .isEqualTo(mContext.getString(R.string.fe_media_title));
        assertThat(publishedState.get().isPlaying()).isFalse();

        repository.togglePlayback();
        assertThat(publishedState.get().isPlaying()).isTrue();

        repository.skipToNext();
        assertThat(publishedState.get().getTitle())
                .isEqualTo(mContext.getString(R.string.fe_media_title_second));

        repository.skipToPrevious();
        assertThat(publishedState.get().getTitle())
                .isEqualTo(mContext.getString(R.string.fe_media_title));

        repository.skipToPrevious();
        assertThat(publishedState.get().getTitle())
                .isEqualTo(mContext.getString(R.string.fe_media_title_third));
    }

    @Test
    public void demoCallRepository_transitionsBetweenIdleAndActive() {
        DemoCallRepository repository = new DemoCallRepository(mContext);

        assertThat(repository.getState().isCallActive()).isFalse();
        repository.startCall();
        assertThat(repository.getState().isCallActive()).isTrue();
        repository.endCall();
        assertThat(repository.getState().isCallActive()).isFalse();
    }

    @Test
    public void demoDestinationRepository_transitionsToNavigating() {
        DemoDestinationRepository repository = new DemoDestinationRepository(mContext);

        assertThat(repository.getState().isNavigating()).isFalse();
        repository.startNavigation();
        assertThat(repository.getState().isNavigating()).isTrue();
        assertThat(repository.getState().getActionLabel())
                .isEqualTo(mContext.getString(R.string.fe_navigating_label));
    }

    @Test
    public void demoClimateRepository_publishesEachControlTransition() {
        DemoClimateRepository repository = new DemoClimateRepository(mContext);
        AtomicReference<ClimateUiState> publishedState = new AtomicReference<>();
        repository.start(publishedState::set);

        assertThat(publishedState.get().getFanLevel()).isEqualTo(3);
        assertThat(publishedState.get().isAirConditioningOn()).isTrue();
        assertThat(publishedState.get().getSeatHeatingLevel()).isEqualTo(2);

        repository.cycleFanLevel();
        assertThat(publishedState.get().getFanLevel()).isEqualTo(4);
        repository.cycleFanLevel();
        assertThat(publishedState.get().getFanLevel()).isEqualTo(0);

        repository.toggleAirConditioning();
        assertThat(publishedState.get().isAirConditioningOn()).isFalse();

        repository.cycleSeatHeating();
        assertThat(publishedState.get().getSeatHeatingLevel()).isEqualTo(3);
        repository.cycleSeatHeating();
        assertThat(publishedState.get().getSeatHeatingLevel()).isEqualTo(0);
    }

    @Test
    public void demoRangeRepository_cyclesAndWrapsDriveModes() {
        DemoRangeRepository repository = new DemoRangeRepository(mContext);
        AtomicReference<RangeUiState> publishedState = new AtomicReference<>();
        repository.start(publishedState::set);

        assertRangeState(publishedState.get(), R.string.fe_drive_mode_eco, 236);
        repository.cycleDriveMode();
        assertRangeState(publishedState.get(), R.string.fe_drive_mode_comfort, 218);
        repository.cycleDriveMode();
        assertRangeState(publishedState.get(), R.string.fe_drive_mode_sport, 194);
        repository.cycleDriveMode();
        assertRangeState(publishedState.get(), R.string.fe_drive_mode_eco, 236);
    }

    @Test
    public void unavailableRepositories_publishUnavailableStatesAndIgnoreActions() {
        UnavailableMediaRepository media = new UnavailableMediaRepository(mContext);
        AtomicReference<MediaUiState> mediaState = new AtomicReference<>();
        media.start(mediaState::set);
        media.togglePlayback();
        media.skipToNext();
        assertThat(mediaState.get().isAvailable()).isFalse();
        assertThat(media.getState().isPlaying()).isFalse();

        UnavailableCallRepository calls = new UnavailableCallRepository(mContext);
        calls.startCall();
        calls.endCall();
        CallUiState callState = calls.getState();
        assertThat(callState.isAvailable()).isFalse();
        assertThat(callState.isCallActive()).isFalse();

        UnavailableDestinationRepository destination =
                new UnavailableDestinationRepository(mContext);
        destination.startNavigation();
        DestinationUiState destinationState = destination.getState();
        assertThat(destinationState.isAvailable()).isFalse();
        assertThat(destinationState.isNavigating()).isFalse();

        UnavailableClimateRepository climate = new UnavailableClimateRepository(mContext);
        AtomicReference<ClimateUiState> climateState = new AtomicReference<>();
        climate.start(climateState::set);
        climate.cycleFanLevel();
        climate.toggleAirConditioning();
        climate.cycleSeatHeating();
        assertThat(climateState.get().isAvailable()).isFalse();
        assertThat(climate.getState().isClimatePowerOn()).isFalse();

        UnavailableRangeRepository range = new UnavailableRangeRepository(mContext);
        AtomicReference<RangeUiState> rangeState = new AtomicReference<>();
        range.start(rangeState::set);
        range.cycleDriveMode();
        assertThat(rangeState.get().isAvailable()).isFalse();
        assertThat(range.getState().getEnergyPercent()).isEqualTo(0);
    }

    private void assertRangeState(RangeUiState state, int driveModeResource, int rangeKm) {
        assertThat(state.isAvailable()).isTrue();
        assertThat(state.getEnergyPercent()).isEqualTo(78);
        assertThat(state.getEstimatedRangeKm()).isEqualTo(rangeKm);
        assertThat(state.getDriveMode()).isEqualTo(mContext.getString(driveModeResource));
    }
}

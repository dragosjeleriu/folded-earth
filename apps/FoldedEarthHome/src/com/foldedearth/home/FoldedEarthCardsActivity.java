package com.foldedearth.home;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.foldedearth.home.data.call.CallRepository;
import com.foldedearth.home.data.call.CallUiState;
import com.foldedearth.home.data.call.DemoCallRepository;
import com.foldedearth.home.data.climate.ClimateRepository;
import com.foldedearth.home.data.climate.ClimateUiState;
import com.foldedearth.home.data.climate.DemoClimateRepository;
import com.foldedearth.home.data.destination.DemoDestinationRepository;
import com.foldedearth.home.data.destination.DestinationRepository;
import com.foldedearth.home.data.destination.DestinationUiState;
import com.foldedearth.home.data.media.DemoMediaRepository;
import com.foldedearth.home.data.media.MediaRepository;
import com.foldedearth.home.data.media.MediaUiState;
import com.foldedearth.home.data.range.DemoRangeRepository;
import com.foldedearth.home.data.range.RangeRepository;
import com.foldedearth.home.data.range.RangeUiState;
import com.foldedearth.home.widget.RangeGaugeView;

public final class FoldedEarthCardsActivity extends Activity {
    private MediaRepository mMediaRepository;
    private CallRepository mCallRepository;
    private DestinationRepository mDestinationRepository;
    private ClimateRepository mClimateRepository;
    private RangeRepository mRangeRepository;

    private View mMediaCard;
    private ImageView mArtwork;
    private TextView mTitle;
    private TextView mArtist;
    private TextView mElapsed;
    private TextView mDuration;
    private View mProgressTrack;
    private View mProgressValue;
    private ImageButton mPrevious;
    private ImageButton mPlayPause;
    private ImageButton mNext;

    private View mCallsCard;
    private TextView mContactInitials;
    private TextView mContactName;
    private TextView mContactSubtitle;
    private View mCallButton;
    private View mHangupButton;

    private View mDestinationCard;
    private TextView mDestinationName;
    private TextView mDestinationSummary;
    private TextView mDestinationActionLabel;
    private View mDestinationAction;

    private View mClimateCard;
    private TextView mClimateTemperatureValue;
    private TextView mClimateTemperatureUnit;
    private TextView mClimateFanLevel;
    private View mClimateFanAction;
    private View mClimateAcAction;
    private View mClimateSeatAction;

    private View mRangeCard;
    private RangeGaugeView mRangeGauge;
    private TextView mRangePercentValue;
    private TextView mRangeDistance;
    private TextView mRangeDriveMode;
    private View mRangeModeAction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_folded_earth_cards);

        mMediaRepository = new DemoMediaRepository(this);
        mCallRepository = new DemoCallRepository(this);
        mDestinationRepository = new DemoDestinationRepository(this);
        mClimateRepository = new DemoClimateRepository(this);
        mRangeRepository = new DemoRangeRepository(this);
        bindViews();
        bindActions();
        renderMedia(mMediaRepository.getState());
        renderCall(mCallRepository.getState());
        renderDestination(mDestinationRepository.getState());
        renderClimate(mClimateRepository.getState());
        renderRange(mRangeRepository.getState());
    }

    private void bindViews() {
        mMediaCard = findViewById(R.id.fe_media_card);
        mArtwork = findViewById(R.id.fe_media_artwork);
        mTitle = findViewById(R.id.fe_media_title);
        mArtist = findViewById(R.id.fe_media_artist);
        mElapsed = findViewById(R.id.fe_media_elapsed);
        mDuration = findViewById(R.id.fe_media_duration);
        mProgressTrack = findViewById(R.id.fe_media_progress_track);
        mProgressValue = findViewById(R.id.fe_media_progress_value);
        mPrevious = findViewById(R.id.fe_media_previous);
        mPlayPause = findViewById(R.id.fe_media_play_pause);
        mNext = findViewById(R.id.fe_media_next);

        mCallsCard = findViewById(R.id.fe_calls_card);
        mContactInitials = findViewById(R.id.fe_contact_initials);
        mContactName = findViewById(R.id.fe_contact_name);
        mContactSubtitle = findViewById(R.id.fe_contact_subtitle);
        mCallButton = findViewById(R.id.fe_call_button);
        mHangupButton = findViewById(R.id.fe_hangup_button);

        mDestinationCard = findViewById(R.id.fe_destination_card);
        mDestinationName = findViewById(R.id.fe_destination_name);
        mDestinationSummary = findViewById(R.id.fe_destination_summary);
        mDestinationActionLabel = findViewById(R.id.fe_destination_action_label);
        mDestinationAction = findViewById(R.id.fe_destination_action);

        mClimateCard = findViewById(R.id.fe_climate_card);
        mClimateTemperatureValue = findViewById(R.id.fe_climate_temperature_value);
        mClimateTemperatureUnit = findViewById(R.id.fe_climate_temperature_unit);
        mClimateFanLevel = findViewById(R.id.fe_climate_fan_level);
        mClimateFanAction = findViewById(R.id.fe_climate_fan_action);
        mClimateAcAction = findViewById(R.id.fe_climate_ac_action);
        mClimateSeatAction = findViewById(R.id.fe_climate_seat_action);

        mRangeCard = findViewById(R.id.fe_range_card);
        mRangeGauge = findViewById(R.id.fe_range_gauge);
        mRangePercentValue = findViewById(R.id.fe_range_percent_value);
        mRangeDistance = findViewById(R.id.fe_range_distance);
        mRangeDriveMode = findViewById(R.id.fe_range_drive_mode);
        mRangeModeAction = findViewById(R.id.fe_range_mode_action);
    }

    private void bindActions() {
        mPrevious.setOnClickListener(
                view -> {
                    mMediaRepository.skipToPrevious();
                    renderMedia(mMediaRepository.getState());
                    announceMediaAction(R.string.fe_media_previous_announcement);
                });

        mPlayPause.setOnClickListener(
                view -> {
                    mMediaRepository.togglePlayback();
                    MediaUiState state = mMediaRepository.getState();
                    renderMedia(state);
                    announceMediaAction(
                            state.isPlaying()
                                    ? R.string.fe_media_playing_announcement
                                    : R.string.fe_media_paused_announcement);
                });

        mNext.setOnClickListener(
                view -> {
                    mMediaRepository.skipToNext();
                    renderMedia(mMediaRepository.getState());
                    announceMediaAction(R.string.fe_media_next_announcement);
                });

        mCallButton.setOnClickListener(
                view -> {
                    mCallRepository.startCall();
                    CallUiState state = mCallRepository.getState();
                    renderCall(state);
                    announceCallAction(R.string.fe_call_started_announcement, state.getName());
                });

        mHangupButton.setOnClickListener(
                view -> {
                    mCallRepository.endCall();
                    CallUiState state = mCallRepository.getState();
                    renderCall(state);
                    announceCallAction(R.string.fe_call_ended_announcement, state.getName());
                });

        mDestinationAction.setOnClickListener(
                view -> {
                    mDestinationRepository.startNavigation();
                    DestinationUiState state = mDestinationRepository.getState();
                    renderDestination(state);
                    announceDestinationAction(state.getName());
                });

        mClimateFanAction.setOnClickListener(
                view -> {
                    mClimateRepository.cycleFanLevel();
                    ClimateUiState state = mClimateRepository.getState();
                    renderClimate(state);
                    announceClimateAction(
                            getString(R.string.fe_fan_level_description, state.getFanLevel()));
                });

        mClimateAcAction.setOnClickListener(
                view -> {
                    mClimateRepository.toggleAirConditioning();
                    ClimateUiState state = mClimateRepository.getState();
                    renderClimate(state);
                    announceClimateAction(
                            getString(
                                    state.isAirConditioningOn()
                                            ? R.string.fe_air_conditioning_on
                                            : R.string.fe_air_conditioning_off));
                });

        mClimateSeatAction.setOnClickListener(
                view -> {
                    mClimateRepository.cycleSeatHeating();
                    ClimateUiState state = mClimateRepository.getState();
                    renderClimate(state);
                    announceClimateAction(
                            getString(
                                    R.string.fe_seat_heating_level_description,
                                    state.getSeatHeatingLevel()));
                });

        mRangeModeAction.setOnClickListener(
                view -> {
                    mRangeRepository.cycleDriveMode();
                    RangeUiState state = mRangeRepository.getState();
                    renderRange(state);
                    announceRangeAction(state);
                });
    }

    private void renderMedia(MediaUiState state) {
        mTitle.setText(state.getTitle());
        mArtist.setText(state.getArtist());
        mElapsed.setText(state.getElapsed());
        mDuration.setText(state.getDuration());

        if (state.getArtworkResource() != 0) {
            mArtwork.setImageResource(state.getArtworkResource());
        } else {
            mArtwork.setImageDrawable(null);
        }

        mPrevious.setEnabled(state.isAvailable());
        mPlayPause.setEnabled(state.isAvailable());
        mNext.setEnabled(state.isAvailable());
        mArtwork.setAlpha(state.isAvailable() ? 1f : 0.45f);

        mPlayPause.setImageResource(
                state.isPlaying() ? R.drawable.ic_fe_pause : R.drawable.ic_fe_play);
        mPlayPause.setContentDescription(
                getString(
                        state.isPlaying()
                                ? R.string.fe_pause_description
                                : R.string.fe_play_description));

        mMediaCard.setContentDescription(
                getString(
                        R.string.fe_media_content_description,
                        state.getTitle(),
                        state.getArtist(),
                        state.getElapsed(),
                        state.getDuration()));

        mProgressTrack.post(
                () -> {
                    int trackWidth = mProgressTrack.getWidth();
                    if (trackWidth <= 0) {
                        return;
                    }
                    int progressWidth = Math.round(trackWidth * state.getProgressFraction());
                    mProgressValue.getLayoutParams().width = progressWidth;
                    mProgressValue.requestLayout();
                });
    }

    private void renderCall(CallUiState state) {
        mContactInitials.setText(state.getInitials());
        mContactName.setText(state.getName());
        mContactSubtitle.setText(state.getSubtitle());

        mCallButton.setEnabled(state.isAvailable() && !state.isCallActive());
        mHangupButton.setEnabled(state.isAvailable() && state.isCallActive());
        mCallButton.setContentDescription(
                getString(R.string.fe_call_contact_description, state.getName()));
        mHangupButton.setContentDescription(
                getString(R.string.fe_hangup_contact_description, state.getName()));
        mCallsCard.setContentDescription(
                getString(
                        R.string.fe_calls_card_content_description,
                        state.getName(),
                        state.getSubtitle()));
    }

    private void renderDestination(DestinationUiState state) {
        mDestinationName.setText(state.getName());
        mDestinationSummary.setText(state.getSummary());
        mDestinationActionLabel.setText(state.getActionLabel());
        mDestinationAction.setEnabled(state.isAvailable() && !state.isNavigating());
        mDestinationAction.setContentDescription(
                getString(R.string.fe_navigate_to_description, state.getName()));
        mDestinationCard.setContentDescription(
                getString(
                        R.string.fe_destination_card_content_description,
                        state.getName(),
                        state.getSummary()));
    }

    private void renderClimate(ClimateUiState state) {
        mClimateTemperatureValue.setText(state.getTemperatureValue());
        mClimateTemperatureUnit.setText(state.getTemperatureUnit());
        mClimateFanLevel.setText(Integer.toString(state.getFanLevel()));

        mClimateFanAction.setEnabled(state.isAvailable());
        mClimateAcAction.setEnabled(state.isAvailable());
        mClimateSeatAction.setEnabled(state.isAvailable());
        mClimateFanAction.setActivated(state.getFanLevel() > 0);
        mClimateAcAction.setActivated(state.isAirConditioningOn());
        mClimateSeatAction.setActivated(state.getSeatHeatingLevel() > 0);

        mClimateFanAction.setContentDescription(
                getString(R.string.fe_fan_level_description, state.getFanLevel()));
        mClimateAcAction.setContentDescription(
                getString(
                        state.isAirConditioningOn()
                                ? R.string.fe_air_conditioning_on
                                : R.string.fe_air_conditioning_off));
        mClimateSeatAction.setContentDescription(
                getString(
                        R.string.fe_seat_heating_level_description,
                        state.getSeatHeatingLevel()));
        mClimateCard.setContentDescription(
                getString(
                        R.string.fe_climate_card_content_description,
                        state.getTemperatureValue(),
                        state.getTemperatureUnit(),
                        state.getFanLevel()));
    }

    private void renderRange(RangeUiState state) {
        mRangeGauge.setProgress(state.getEnergyPercent());
        mRangePercentValue.setText(Integer.toString(state.getEnergyPercent()));
        mRangeDistance.setText(
                getString(R.string.fe_range_distance_format, state.getEstimatedRangeKm()));
        mRangeDriveMode.setText(state.getDriveMode());

        mRangeModeAction.setEnabled(state.isAvailable());
        mRangeModeAction.setContentDescription(
                getString(R.string.fe_drive_mode_description, state.getDriveMode()));
        mRangeCard.setContentDescription(
                getString(
                        R.string.fe_range_card_content_description,
                        state.getEnergyPercent(),
                        state.getEstimatedRangeKm(),
                        state.getDriveMode()));
    }

    private void announceMediaAction(int stringResource) {
        View root = findViewById(R.id.fe_cards_root);
        root.announceForAccessibility(getString(stringResource));
    }

    private void announceCallAction(int stringResource, String contactName) {
        View root = findViewById(R.id.fe_cards_root);
        root.announceForAccessibility(getString(stringResource, contactName));
    }

    private void announceDestinationAction(String destinationName) {
        View root = findViewById(R.id.fe_cards_root);
        root.announceForAccessibility(
                getString(R.string.fe_navigation_started_announcement, destinationName));
    }

    private void announceClimateAction(String announcement) {
        View root = findViewById(R.id.fe_cards_root);
        root.announceForAccessibility(announcement);
    }

    private void announceRangeAction(RangeUiState state) {
        View root = findViewById(R.id.fe_cards_root);
        root.announceForAccessibility(
                getString(
                        R.string.fe_drive_mode_announcement,
                        state.getDriveMode(),
                        state.getEstimatedRangeKm()));
    }
}

package com.foldedearth.home;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.graphics.Bitmap;
import android.net.Uri;
import android.content.ActivityNotFoundException;
import android.content.Intent;

import java.util.Objects;

import com.foldedearth.home.data.call.CallRepository;
import com.foldedearth.home.data.call.CallUiState;
import com.foldedearth.home.data.call.UnavailableCallRepository;
// import com.foldedearth.home.data.call.DemoCallRepository;
import com.foldedearth.home.data.climate.ClimateRepository;
import com.foldedearth.home.data.climate.ClimateUiState;
import com.foldedearth.home.data.climate.CarClimateRepository;
import com.foldedearth.home.data.destination.DemoDestinationRepository;
import com.foldedearth.home.data.destination.DestinationRepository;
import com.foldedearth.home.data.destination.DestinationUiState;
import com.foldedearth.home.data.media.DemoMediaRepository;
import com.foldedearth.home.data.media.MediaSessionRepository;
import com.foldedearth.home.data.media.MediaRepository;
import com.foldedearth.home.data.media.MediaUiState;
import com.foldedearth.home.data.range.CarRangeRepository;
import com.foldedearth.home.data.range.RangeRepository;
import com.foldedearth.home.data.range.RangeUiState;
import com.foldedearth.home.widget.RangeGaugeView;

public final class FoldedEarthCardsActivity extends Activity {
    private static final String ACTION_MEDIA_TEMPLATE =
                "android.car.intent.action.MEDIA_TEMPLATE";
    private static final String ACTION_TOGGLE_HVAC_CONTROLS =
                "android.car.intent.action.TOGGLE_HVAC_CONTROLS";

    private static final String CAR_MEDIA_PACKAGE =
                "com.android.car.media";
    private static final String CAR_DIALER_PACKAGE =
                "com.android.car.dialer";
    private static final String CAR_SYSTEM_UI_PACKAGE =
                "com.android.systemui";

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
    private MediaUiState mCurrentMediaState;
    private Bitmap mRenderedArtworkBitmap;
    private Uri mRenderedArtworkUri;
    private int mRenderedArtworkResource = Integer.MIN_VALUE;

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
    private TextView mClimateSeatLevel;
    private View mClimateFanAction;
    private View mClimateAcAction;
    private View mClimateSeatAction;

    private View mRangeCard;
    private RangeGaugeView mRangeGauge;
    private TextView mRangePercentValue;
    private TextView mRangeDistance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_folded_earth_cards);

        mMediaRepository =
                new MediaSessionRepository(
                        this,
                        new DemoMediaRepository(this));
        mCallRepository = new UnavailableCallRepository(this);
        // mCallRepository = new DemoCallRepository(this);
        mDestinationRepository = new DemoDestinationRepository(this);
        mClimateRepository = new CarClimateRepository(this);
        mRangeRepository = new CarRangeRepository(this);
        bindViews();
        bindActions();
        renderMedia(mMediaRepository.getState());
        renderCall(mCallRepository.getState());
        renderDestination(mDestinationRepository.getState());
        renderClimate(mClimateRepository.getState());
        renderRange(mRangeRepository.getState());
    }

    @Override
    protected void onStart() {
        super.onStart();
        mMediaRepository.start(mMediaListener);
        mClimateRepository.start(mClimateListener);
        mRangeRepository.start(mRangeListener);
    }

    @Override
    protected void onStop() {
        mRangeRepository.stop();
        mClimateRepository.stop();
        mMediaRepository.stop();
        super.onStop();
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
        mClimateSeatLevel = findViewById(R.id.fe_climate_seat_level);

        mRangeCard = findViewById(R.id.fe_range_card);
        mRangeGauge = findViewById(R.id.fe_range_gauge);
        mRangePercentValue = findViewById(R.id.fe_range_percent_value);
        mRangeDistance = findViewById(R.id.fe_range_distance);
    }

    private void bindActions() {
        mMediaCard.setOnClickListener(view -> openMediaScreen());
        mCallsCard.setOnClickListener(view -> openCallsScreen());
        mClimateCard.setOnClickListener(view -> openClimatePanel());

        mPrevious.setOnClickListener(
                view -> {
                mMediaRepository.skipToPrevious();
                announceMediaAction(R.string.fe_media_previous_announcement);
                });

        mPlayPause.setOnClickListener(
                view -> {
                boolean requestedPlaying =
                        mCurrentMediaState == null || !mCurrentMediaState.isPlaying();

                mMediaRepository.togglePlayback();

                announceMediaAction(
                        requestedPlaying
                                ? R.string.fe_media_playing_announcement
                                : R.string.fe_media_paused_announcement);
                });

        mNext.setOnClickListener(
                view -> {
                mMediaRepository.skipToNext();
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
    }

    private void renderMedia(MediaUiState state) {
        mCurrentMediaState = state;
        mTitle.setText(state.getTitle());
        mArtist.setText(state.getArtist());
        mElapsed.setText(state.getElapsed());
        mDuration.setText(state.getDuration());

        renderMediaArtwork(state);

        mPrevious.setEnabled(state.isAvailable());
        mPlayPause.setEnabled(state.isAvailable());
        mNext.setEnabled(state.isAvailable());
        mMediaCard.setNextFocusForwardId(
                state.isAvailable() ? R.id.fe_media_previous : R.id.fe_calls_card);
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

    private void renderMediaArtwork(MediaUiState state) {
        Bitmap bitmap = state.getArtworkBitmap();
        Uri uri = state.getArtworkUri();
        int resource = state.getArtworkResource();

        if (bitmap == mRenderedArtworkBitmap
                && Objects.equals(uri, mRenderedArtworkUri)
                && resource == mRenderedArtworkResource) {
                return;
        }

        mRenderedArtworkBitmap = bitmap;
        mRenderedArtworkUri = uri;
        mRenderedArtworkResource = resource;

        mArtwork.setImageDrawable(null);

        if (bitmap != null) {
                mArtwork.setImageBitmap(bitmap);
        } else if (uri != null) {
                mArtwork.setImageURI(uri);
        } else if (resource != 0) {
                mArtwork.setImageResource(resource);
        }
    }

    private void renderCall(CallUiState state) {
        mContactInitials.setText(state.getInitials());
        mContactName.setText(state.getName());
        mContactSubtitle.setText(state.getSubtitle());

        mCallButton.setEnabled(state.isAvailable() && !state.isCallActive());
        mHangupButton.setEnabled(state.isAvailable() && state.isCallActive());
        updateCallFocusRouting();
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
        updateCallFocusRouting();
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

        int rawFanLevel = state.getFanLevel();

        boolean fanOff =
                !state.isClimatePowerOn() || rawFanLevel <= 1;
        boolean fanMaximum =
                state.isClimatePowerOn() && rawFanLevel >= 6;

        String fanLabel;
        String fanDescription;

        if (fanOff) {
                fanLabel = getString(R.string.fe_fan_off_label);
                fanDescription = getString(R.string.fe_fan_off_description);
        } else if (fanMaximum) {
                fanLabel = getString(R.string.fe_fan_max_label);
                fanDescription = getString(R.string.fe_fan_max_description);
        } else {
                int displayedLevel = rawFanLevel - 1;
                fanLabel = Integer.toString(displayedLevel);
                fanDescription =
                        getString(
                                R.string.fe_fan_level_description,
                                displayedLevel);
        }

        mClimateFanLevel.setText(fanLabel);
        mClimateFanAction.setContentDescription(fanDescription);
        mClimateSeatLevel.setText(Integer.toString(state.getSeatHeatingLevel()));

        mClimateFanAction.setEnabled(state.isAvailable());
        mClimateAcAction.setEnabled(state.isAvailable());
        mClimateSeatAction.setEnabled(state.isAvailable());
        mClimateCard.setNextFocusForwardId(
                state.isAvailable() ? R.id.fe_climate_fan_action : R.id.fe_media_card);
        mClimateFanAction.setActivated(
                state.isAvailable() && !fanOff);

        mClimateAcAction.setActivated(
                state.isAvailable()
                        && state.isClimatePowerOn()
                        && state.isAirConditioningOn());

        mClimateSeatAction.setActivated(
                state.isAvailable() && state.getSeatHeatingLevel() > 0);

        mClimateAcAction.setContentDescription(
                getString(
                        state.isAirConditioningOn()
                                ? R.string.fe_air_conditioning_on
                                : R.string.fe_air_conditioning_off));
        mClimateSeatAction.setContentDescription(
                getString(
                        R.string.fe_seat_heating_level_description,
                        state.getSeatHeatingLevel()));
        if (state.isAvailable()) {
                mClimateCard.setContentDescription(
                        getString(
                                R.string.fe_climate_card_content_description,
                                state.getTemperatureValue(),
                                state.getTemperatureUnit(),
                                fanDescription));
        } else {
                mClimateCard.setContentDescription(
                        getString(R.string.fe_climate_card_unavailable_description));
        }
    }

    private void updateCallFocusRouting() {
        int nextAfterCalls =
                mDestinationAction.isEnabled()
                        ? R.id.fe_destination_action
                        : R.id.fe_climate_card;

        mCallButton.setNextFocusForwardId(nextAfterCalls);
        mHangupButton.setNextFocusForwardId(nextAfterCalls);

        if (mCallButton.isEnabled()) {
                mCallsCard.setNextFocusForwardId(R.id.fe_call_button);
        } else if (mHangupButton.isEnabled()) {
                mCallsCard.setNextFocusForwardId(R.id.fe_hangup_button);
        } else {
                mCallsCard.setNextFocusForwardId(nextAfterCalls);
        }
    }

    private void renderRange(RangeUiState state) {
        if (!state.isAvailable()) {
                mRangeGauge.setProgress(0);
                mRangePercentValue.setText(R.string.fe_range_unavailable_value);
                mRangeDistance.setText(R.string.fe_range_unavailable_distance);
                mRangeCard.setContentDescription(
                        getString(R.string.fe_range_card_unavailable_description));
                return;
        }

        mRangeGauge.setProgress(state.getEnergyPercent());
        mRangePercentValue.setText(
                Integer.toString(state.getEnergyPercent()));
        mRangeDistance.setText(
                getString(
                        R.string.fe_range_distance_format,
                        state.getEstimatedRangeKm()));
        mRangeCard.setContentDescription(
                getString(
                        R.string.fe_range_card_content_description,
                        state.getEnergyPercent(),
                        state.getEstimatedRangeKm()));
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

    private void openMediaScreen() {
        Intent intent =
                new Intent(ACTION_MEDIA_TEMPLATE)
                        .setPackage(CAR_MEDIA_PACKAGE)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
                startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException exception) {
                mMediaCard.announceForAccessibility(
                        getString(R.string.fe_media_screen_unavailable));
        }
    }

    private void openCallsScreen() {
        Intent intent =
                new Intent(Intent.ACTION_DIAL)
                        .setPackage(CAR_DIALER_PACKAGE)
                        .addFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK
                                        | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        try {
                startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException exception) {
                mCallsCard.announceForAccessibility(
                        getString(R.string.fe_calls_screen_unavailable));
        }
    }

    private void openClimatePanel() {
        Intent intent =
                new Intent(ACTION_TOGGLE_HVAC_CONTROLS)
                        .setPackage(CAR_SYSTEM_UI_PACKAGE);

        try {
            sendBroadcast(intent);
        } catch (SecurityException exception) {
            mClimateCard.announceForAccessibility(
                    getString(R.string.fe_climate_panel_unavailable));
        }
    }

    private final MediaRepository.Listener mMediaListener =
        state ->
                runOnUiThread(
                        () -> {
                            if (!isFinishing() && !isDestroyed()) {
                                renderMedia(state);
                            }
                        });

    private final ClimateRepository.Listener mClimateListener =
        state ->
                runOnUiThread(
                        () -> {
                            if (!isFinishing() && !isDestroyed()) {
                                renderClimate(state);
                            }
                        });

    private final RangeRepository.Listener mRangeListener =
        state ->
                runOnUiThread(
                        () -> {
                            if (!isFinishing() && !isDestroyed()) {
                                renderRange(state);
                            }
                        });
}

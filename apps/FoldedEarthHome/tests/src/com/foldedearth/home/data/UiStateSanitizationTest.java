package com.foldedearth.home.data;

import static com.google.common.truth.Truth.assertThat;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.foldedearth.home.data.media.MediaUiState;
import com.foldedearth.home.data.range.RangeUiState;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public final class UiStateSanitizationTest {
    @Test
    public void mediaProgress_clampsToValidFraction() {
        assertThat(createMediaState(-0.25f).getProgressFraction()).isEqualTo(0f);
        assertThat(createMediaState(0.4f).getProgressFraction()).isEqualTo(0.4f);
        assertThat(createMediaState(1.25f).getProgressFraction()).isEqualTo(1f);
    }

    @Test
    public void mediaProgress_nonFiniteValueFallsBackToZero() {
        assertThat(createMediaState(Float.NaN).getProgressFraction()).isEqualTo(0f);
        assertThat(createMediaState(Float.POSITIVE_INFINITY).getProgressFraction()).isEqualTo(0f);
        assertThat(createMediaState(Float.NEGATIVE_INFINITY).getProgressFraction()).isEqualTo(0f);
    }

    @Test
    public void rangeValues_clampToDisplayableBounds() {
        RangeUiState belowMinimum = new RangeUiState(true, -10, -50, "Eco");
        RangeUiState aboveMaximum = new RangeUiState(true, 140, 250, "Eco");

        assertThat(belowMinimum.getEnergyPercent()).isEqualTo(0);
        assertThat(belowMinimum.getEstimatedRangeKm()).isEqualTo(0);
        assertThat(aboveMaximum.getEnergyPercent()).isEqualTo(100);
        assertThat(aboveMaximum.getEstimatedRangeKm()).isEqualTo(250);
    }

    private static MediaUiState createMediaState(float progressFraction) {
        return new MediaUiState(
                true, false, null, null, 0, "Title", "Artist", "0:00", "3:00", progressFraction);
    }
}

package com.foldedearth.home;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.foldedearth.home.data.DemoRouteRepository;
import com.foldedearth.home.data.RouteUiState;

public final class FoldedEarthMapActivity extends Activity {
    private static final int MAX_ZOOM_LEVEL = 2;
    private static final float ZOOM_STEP = 0.1f;

    private View mMapRoot;
    private View mMapContent;
    private View mZoomIn;
    private View mZoomOut;
    private int mZoomLevel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_folded_earth_map);

        RouteUiState route =
                new DemoRouteRepository(this).getCurrentRoute();

        setText(R.id.fe_turn_distance_value, route.distanceValue);
        setText(R.id.fe_turn_distance_unit, route.distanceUnit);
        setText(R.id.fe_turn_instruction, route.instruction);
        setText(R.id.fe_turn_road, route.roadName);
        setText(R.id.fe_destination_name, route.destinationName);
        setText(R.id.fe_destination_summary, route.destinationSummary);
        setText(R.id.fe_arrival_time, route.arrivalTime);
        setText(R.id.fe_arrival_label, route.arrivalLabel);

        View maneuverCard = findViewById(R.id.fe_maneuver_card);
        maneuverCard.setContentDescription(
                getString(
                        R.string.fe_maneuver_content_description,
                        route.distanceValue,
                        route.distanceUnit,
                        route.instruction,
                        route.roadName));

        View tripCard = findViewById(R.id.fe_trip_card);
        tripCard.setContentDescription(
                getString(
                        R.string.fe_trip_content_description,
                        route.destinationName,
                        route.destinationSummary,
                        route.arrivalTime));

        mMapRoot = findViewById(R.id.fe_map_root);
        mMapContent = findViewById(R.id.fe_map_content);
        mZoomIn = findViewById(R.id.fe_zoom_in);
        mZoomOut = findViewById(R.id.fe_zoom_out);

        float vehicleCentreX =
                getResources().getDimension(R.dimen.fe_vehicle_left)
                        + getResources().getDimension(R.dimen.fe_vehicle_size) / 2f;
        float vehicleCentreY =
                getResources().getDimension(R.dimen.fe_vehicle_top)
                        + getResources().getDimension(R.dimen.fe_vehicle_size) / 2f;

        mMapContent.setPivotX(vehicleCentreX);
        mMapContent.setPivotY(vehicleCentreY);

        mZoomIn.setOnClickListener(view -> changeZoom(1));
        mZoomOut.setOnClickListener(view -> changeZoom(-1));

        View compass = findViewById(R.id.fe_compass_control);
        compass.setOnClickListener(view -> resetMapView());

        updateZoomButtons();
    }

    private void setText(int viewId, String text) {
        TextView view = findViewById(viewId);
        view.setText(text);
    }

    private void changeZoom(int direction) {
        int nextLevel =
                Math.max(0, Math.min(MAX_ZOOM_LEVEL, mZoomLevel + direction));

        if (nextLevel == mZoomLevel) {
            return;
        }

        mZoomLevel = nextLevel;
        float scale = 1f + (mZoomLevel * ZOOM_STEP);

        mMapContent.animate()
                .scaleX(scale)
                .scaleY(scale)
                .setDuration(180)
                .start();

        updateZoomButtons();

        mMapRoot.announceForAccessibility(
                getString(
                        R.string.fe_zoom_level_announcement,
                        Math.round(scale * 100f)));
    }

    private void resetMapView() {
        mZoomLevel = 0;

        mMapContent.animate()
                .scaleX(1f)
                .scaleY(1f)
                .rotation(0f)
                .setDuration(180)
                .start();

        updateZoomButtons();

        mMapRoot.announceForAccessibility(
                getString(R.string.fe_map_reset_announcement));
    }

    private void updateZoomButtons() {
        mZoomIn.setEnabled(mZoomLevel < MAX_ZOOM_LEVEL);
        mZoomOut.setEnabled(mZoomLevel > 0);
    }
}
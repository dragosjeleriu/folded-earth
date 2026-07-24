package com.foldedearth.home;

import android.app.Activity;
import android.os.Bundle;
import android.view.Display;
import android.view.View;
import android.widget.TextView;

abstract class DiagnosticActivity extends Activity {
    private View mGalleryRoot;
    private TextView mDimensions;

    protected abstract int getPanelTitleResource();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_design_system_gallery);

        mGalleryRoot = findViewById(R.id.fe_gallery_root);
        mDimensions = findViewById(R.id.fe_gallery_dimensions);

        TextView title = findViewById(R.id.fe_gallery_title);
        title.setText(getPanelTitleResource());

        mGalleryRoot.addOnLayoutChangeListener(
                (view, left, top, right, bottom,
                        oldLeft, oldTop, oldRight, oldBottom) -> updateDimensions());

        mGalleryRoot.post(this::onGalleryReady);
    }

    protected void onGalleryReady() {
        // Optional hook for each panel.
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            updateDimensions();
        }
    }

    private void updateDimensions() {
        if (mGalleryRoot == null || mDimensions == null) {
            return;
        }

        Display display = getDisplay();
        int displayId = display == null ? -1 : display.getDisplayId();
        float density = getResources().getDisplayMetrics().density;

        int widthDp = Math.round(mGalleryRoot.getWidth() / density);
        int heightDp = Math.round(mGalleryRoot.getHeight() / density);

        mDimensions.setText(
                getString(
                        R.string.fe_gallery_dimensions,
                        widthDp,
                        heightDp,
                        displayId));
    }
}
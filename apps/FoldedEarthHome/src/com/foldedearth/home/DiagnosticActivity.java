package com.foldedearth.home;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.widget.TextView;

abstract class DiagnosticActivity extends Activity {
    private TextView mDiagnosticText;

    protected abstract String getPanelName();

    protected abstract int getPanelColor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mDiagnosticText = new TextView(this);
        mDiagnosticText.setBackgroundColor(getPanelColor());
        mDiagnosticText.setTextColor(Color.WHITE);
        mDiagnosticText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32);
        mDiagnosticText.setGravity(Gravity.CENTER);
        mDiagnosticText.setPadding(24, 24, 24, 24);

        mDiagnosticText.addOnLayoutChangeListener(
                (view, left, top, right, bottom,
                        oldLeft, oldTop, oldRight, oldBottom) -> updateDiagnosticText());

        setContentView(mDiagnosticText);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            updateDiagnosticText();
        }
    }

    private void updateDiagnosticText() {
        if (mDiagnosticText == null) {
            return;
        }

        Display display = getDisplay();
        int displayId = display == null ? -1 : display.getDisplayId();
        float density = getResources().getDisplayMetrics().density;

        int widthPx = mDiagnosticText.getWidth();
        int heightPx = mDiagnosticText.getHeight();
        int widthDp = Math.round(widthPx / density);
        int heightDp = Math.round(heightPx / density);

        mDiagnosticText.setText(
                getPanelName()
                        + "\n\n"
                        + widthPx + " × " + heightPx + " px"
                        + "\n"
                        + widthDp + " × " + heightDp + " dp"
                        + "\n"
                        + "Display " + displayId);
    }
}
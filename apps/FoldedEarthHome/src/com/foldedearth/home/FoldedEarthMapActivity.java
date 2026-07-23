package com.foldedearth.home;

import android.graphics.Color;

public final class FoldedEarthMapActivity extends DiagnosticActivity {
    @Override
    protected String getPanelName() {
        return "FOLDED EARTH — MAP PANEL";
    }

    @Override
    protected int getPanelColor() {
        return Color.rgb(192, 0, 64);
    }
}
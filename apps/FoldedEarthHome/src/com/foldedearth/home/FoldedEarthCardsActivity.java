package com.foldedearth.home;

import android.graphics.Color;

public final class FoldedEarthCardsActivity extends DiagnosticActivity {
    @Override
    protected String getPanelName() {
        return "FOLDED EARTH — CARDS PANEL";
    }

    @Override
    protected int getPanelColor() {
        return Color.rgb(0, 112, 128);
    }
}
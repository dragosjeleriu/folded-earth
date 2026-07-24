package com.foldedearth.home;

import android.view.View;
import android.widget.ScrollView;

public final class FoldedEarthCardsActivity extends DiagnosticActivity {
    @Override
    protected int getPanelTitleResource() {
        return R.string.fe_gallery_cards_title;
    }

    @Override
    protected void onGalleryReady() {
        ScrollView gallery = findViewById(R.id.fe_gallery_root);
        View components = findViewById(R.id.fe_components_section);
        gallery.scrollTo(0, components.getTop());
    }
}
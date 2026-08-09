package com.foldedearth.home;

import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static com.google.common.truth.Truth.assertThat;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;
import androidx.test.uiautomator.By;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject2;
import androidx.test.uiautomator.Until;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@LargeTest
@RunWith(AndroidJUnit4.class)
public final class FoldedEarthDockRouteTest {
    private static final long UI_TIMEOUT_MS = 10_000L;

    private static final String SYSTEM_UI_PACKAGE = "com.android.systemui";
    private static final String FOLDED_EARTH_PACKAGE = "com.foldedearth.home";
    private static final String MEDIA_PACKAGE = "com.android.car.media";
    private static final String LAUNCHER_PACKAGE = "com.android.car.carlauncher";
    private static final String DIALER_PACKAGE = "com.android.car.dialer";

    private UiDevice mDevice;

    @Before
    public void setUp() {
        mDevice = UiDevice.getInstance(getInstrumentation());
        closeClimatePanelIfOpen();
        clickDock("Navigate");
        assertPackageVisible(FOLDED_EARTH_PACKAGE);
    }

    @After
    public void tearDown() {
        closeClimatePanelIfOpen();
        clickDock("Navigate");
    }

    @Test
    public void navigateRoute_restoresBothFoldedEarthPanels() throws Exception {
        String activities = mDevice.executeShellCommand("dumpsys activity activities");

        assertThat(activities).contains(".FoldedEarthMapActivity");
        assertThat(activities).contains(".FoldedEarthCardsActivity");
        assertThat(findDock("Navigate").isSelected()).isTrue();
    }

    @Test
    public void mediaRoute_opensMediaAndClearsSelectionWhenAppsOpen() {
        clickDock("Media");
        assertPackageVisible(MEDIA_PACKAGE);
        assertThat(findDock("Media").isSelected()).isTrue();

        clickDock("Apps");
        assertPackageVisible(LAUNCHER_PACKAGE);
        assertThat(findDock("Apps").isSelected()).isTrue();
        assertThat(findDock("Media").isSelected()).isFalse();
    }

    @Test
    public void appsRoute_opensCarAppGrid() {
        clickDock("Apps");

        assertPackageVisible(LAUNCHER_PACKAGE);
        assertThat(findDock("Apps").isSelected()).isTrue();
    }

    @Test
    public void callsRoute_opensCarDialer() {
        clickDock("Calls");

        assertPackageVisible(DIALER_PACKAGE);
        assertThat(findDock("Calls").isSelected()).isTrue();
    }

    @Test
    public void climateRoute_togglesSystemUiPanel() {
        clickDock("Climate");
        assertThat(
                        mDevice.wait(
                                Until.hasObject(By.res(SYSTEM_UI_PACKAGE, "hvac_panel")),
                                UI_TIMEOUT_MS))
                .isTrue();

        clickDock("Climate");
        assertThat(mDevice.wait(Until.gone(By.res(SYSTEM_UI_PACKAGE, "hvac_panel")), UI_TIMEOUT_MS))
                .isTrue();
    }

    private void closeClimatePanelIfOpen() {
        if (mDevice.hasObject(By.res(SYSTEM_UI_PACKAGE, "hvac_panel"))) {
            clickDock("Climate");
            mDevice.wait(Until.gone(By.res(SYSTEM_UI_PACKAGE, "hvac_panel")), UI_TIMEOUT_MS);
        }
    }

    private void clickDock(String description) {
        UiObject2 button = findDock(description);
        button.click();
        mDevice.waitForIdle();
    }

    private UiObject2 findDock(String description) {
        UiObject2 button = mDevice.wait(Until.findObject(By.desc(description)), UI_TIMEOUT_MS);
        assertThat(button).isNotNull();
        return button;
    }

    private void assertPackageVisible(String packageName) {
        assertThat(mDevice.wait(Until.hasObject(By.pkg(packageName)), UI_TIMEOUT_MS)).isTrue();
    }
}

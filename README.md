# Folded Earth for AAOS 17

![Folded Earth running on the AAOS multi-display emulator](docs/images/folded-earth-aaos17.png)

Folded Earth is a custom Android Automotive OS 17 multi-display product for the
x86_64 emulator. It combines a two-pane navigation scene, live AAOS media and
vehicle-property integrations, branded system bars, runtime resource overlays,
and deterministic fallbacks into a reproducible development image.

The implementation is based on the `android-17.0.0_r1` AOSP manifest tag and is
intended for development and learning, not production vehicle deployment.

## Included

- `FoldedEarthHome`, with separate map and card activities for Scalable UI.
- Live media-session, HVAC, and range integrations.
- Graceful unavailable states for services such as an unpaired phone.
- Folded Earth framework, CarLauncher, CarSystemUI, and CarService RROs.
- Compile-time CarSystemUI resource overlays for the branded status bar, dock,
  and HVAC panel.
- Privileged and default runtime-permission configuration.
- A 1408x792 mdpi multi-display emulator product.
- Instrumentation coverage for UI-state sanitation, repository behavior, and
  dock routing.
- Ordered AOSP patch series for the two upstream projects modified by the
  product.

## Original design reference

This 1408x792 Phase 0 concept established the visual direction and served as
the implementation target. It is retained as a design artifact rather than
shipped as part of the launcher; the image at the top of this README is the
final verified AAOS implementation.

![Original 1408x792 Folded Earth design reference](docs/images/folded-earth-reference.png)

## Fresh installation

Start from an AAOS checkout at the exact manifest tag:

```bash
repo init -u https://android.googlesource.com/platform/manifest \
    -b android-17.0.0_r1
repo sync -c -j2
```

Clone this repository at its required path and create local branches for the
two patched AOSP projects:

```bash
git clone --branch aaos17-car/folded-earth \
    https://github.com/dragosjeleriu/folded-earth.git \
    vendor/foldedearth

repo start aaos17-car/folded-earth \
    device/generic/car \
    packages/apps/Car/SystemUI
```

Apply and verify the bundled patches:

```bash
vendor/foldedearth/scripts/apply-aosp-patches.sh
vendor/foldedearth/scripts/verify-aosp-tree.sh
```

The apply script accepts an explicit AOSP root as its only optional argument.
It refuses dirty projects and revisions other than the exact supported base or
an already-applied final source tree.

## Build and launch

```bash
source build/envsetup.sh
lunch folded_earth_car_x86_64-trunk_staging-userdebug
m -j2
emulator -wipe-data -no-snapshot
```

`-j2` is the conservative setting validated in a VM with dynamically allocated
RAM up to 48 GB. A larger job count may be safe on a different host after the
initial Soong analysis has completed.

Do not manually install the app, grant permissions, enable overlays, select a
launcher, or change the display geometry on the clean verification boot.

The expected package path is:

```text
package:/product/priv-app/FoldedEarthHome/FoldedEarthHome.apk
```

## Tests

```bash
source build/envsetup.sh
lunch folded_earth_car_x86_64-trunk_staging-userdebug
m FoldedEarthHomeTests CarLauncherTests CarSystemUITests -j2
```

The focused acceptance run completed with:

- Folded Earth instrumentation: 15/15 passed.
- CarLauncher instrumentation: 185/185 passed.
- CarSystemUI HVAC and system-bar instrumentation: 263/263 passed.
- Clean product build and wiped-data boot: passed.
- Post-boot crash buffer: clean.

See [docs/REPRODUCIBILITY.md](docs/REPRODUCIBILITY.md) for exact revisions and
verification details.

## Repository layout

```text
apps/          Folded Earth application and tests
emulator/      1408x792 multi-display emulator configuration
overlay/       compile-time resource overlays for CarSystemUI modules
overlays/      runtime resource overlays
patches/       git-am series for modified AOSP projects
permissions/   privileged and default runtime-permission configuration
products/      Folded Earth lunch product
scripts/       patch application and revision verification
docs/          reproducibility and asset-provenance notes
```

## Deliberate boundaries

- Distances and temperatures use the metric system.
- The map and route are deterministic design assets, not a navigation SDK.
- Calls require the standard AAOS phone-pairing path; an unpaired device shows
  an unavailable state.
- Media behavior follows the active AAOS media session and therefore depends on
  the selected media source.
- HVAC and range use emulator VHAL properties and degrade safely when their
  permissions or services are unavailable.

## License and assets

Code is provided under the Apache License 2.0. Asset origins and third-party
boundaries are documented in [docs/ASSETS.md](docs/ASSETS.md).

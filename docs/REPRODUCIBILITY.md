# Reproducibility record

## Verified baseline

| Item | Value |
|---|---|
| Verification date | 2026-08-10 |
| AOSP manifest tag | `android-17.0.0_r1` |
| Build ID | `CP2A.260605.016` |
| Lunch target | `folded_earth_car_x86_64-trunk_staging-userdebug` |
| Product output | `emulator_car64_x86_64` |
| Display | 1408x792 at 160 dpi |
| Emulator | 36.3.10, x86_64, `-wipe-data -no-snapshot` |
| Host used for validation | Linux x86_64 VM, dynamic RAM up to 48 GB |

## Source revisions

### Folded Earth vendor project

The complete implementation through the Phase 11 clean-boot gate is based on
this vendor history point:

```text
08885c31f038bf4e9cb2bfa44897f1c8fd33271f
```

Packaging and documentation commits may follow it. Verification requires this
commit to remain an ancestor of the checked-out vendor branch.

### `packages/apps/Car/SystemUI`

```text
base   8dd6b4135ad531ae26adc96f99a4f6f2eb693138
patch1 4d96fbcf0753e88a99377dc83735903a2610c644
final  e41ed0e5b86ac7774e992647ce5fb018213de26d
tree   03af194cdbe27c82a40550a9c6216e8da43de169
```

### `device/generic/car`

```text
base  f7883270a86b40fb7c3f11f2f755af4a43d0beef
final c9ae54c4d60f68b66cb1d03a9b2a77d4870e9179
tree  dc033fc4472053c253558849ee240e1eb1821a2b
```

The patch files preserve authorship, author timestamps, and commit messages.
`git am` records the importing user and time as committer metadata, so imported
commit IDs may differ from the source commits above. The installer and verifier
therefore compare the exact final Git tree IDs, which prove that the checked-out
file names, modes, and contents match the validated source.

## Clean verification procedure

The final gate was performed without an APK update or manual post-boot setup:

```bash
source build/envsetup.sh
lunch folded_earth_car_x86_64-trunk_staging-userdebug
m installclean
m -j10
emulator -wipe-data -no-snapshot
```

The clean boot produced all of the following without manual intervention:

- `FoldedEarthHome` loaded from `/product/priv-app`.
- Both Folded Earth activities populated the Scalable UI panels.
- Framework, CarLauncher, CarSystemUI, and CarService RROs were enabled.
- Privileged media, status-bar, and climate permissions were granted.
- The dangerous `CAR_ENERGY` permission was default-granted for the foreground
  automotive user.
- The persistent status and navigation bars used Folded Earth resources.
- No Folded Earth, CarLauncher, or CarSystemUI crash was present in the crash
  buffer.

## Test record

| Scope | Result |
|---|---:|
| Folded Earth instrumentation | 15/15 passed |
| CarLauncher instrumentation | 185/185 passed |
| Focused CarSystemUI HVAC/system-bar instrumentation | 263/263 passed |
| Full product build | Passed |
| Wiped-data first boot | Passed |
| Manual touch and DPAD smoke test | Passed |

The CarSystemUI result intentionally targets the Car-specific HVAC and
system-bar classes affected by Folded Earth. The much larger inherited APK also
contains phone/keyguard/accessibility tests whose assumptions do not describe
this automotive emulator configuration.

## Expected clean-boot checks

```bash
adb shell wm size
adb shell wm density
adb shell pm path com.foldedearth.home
adb shell cmd overlay list | rg -i foldedearth
adb shell dumpsys package com.foldedearth.home | \
    rg 'MEDIA_CONTENT_CONTROL|STATUS_BAR|CONTROL_CAR_CLIMATE|CAR_ENERGY|granted=true'
```

Expected geometry is 1408x792 at 160 dpi, and the package must resolve beneath
`/product/priv-app`, never `/data/app`.

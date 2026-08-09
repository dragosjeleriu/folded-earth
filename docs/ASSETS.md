# Asset provenance

## Generated raster assets

The Folded Earth concept, map imagery, and album artwork were generated for
this project with OpenAI's image-generation tooling on 2026-07-17. The WebP
files committed under `apps/FoldedEarthHome/res/drawable-nodpi` are cropped,
resized, or compressed derivatives prepared for the Android implementation.

`docs/images/folded-earth-reference.png` is the 1408x792 Phase 0 visual
reference derived from that generated concept. It is included for design
history and comparison only and is not packaged into the AAOS product. Its
SHA-256 digest is:

```text
57d06a9e00a965598c929907551bd3bda419fca67f36921dd3f4f3eb94de0ed2
```

The large climate-seat image was converted from the generated Folded Earth
reference artwork and cleaned for use without its original background.

## Code-native assets

The Android vector drawables, paths, gradients, shapes, and color resources
were authored specifically for Folded Earth. They use original geometric forms
and the project's design-token palette.

## Fonts

No font binaries are included. Folded Earth requests Android system font
families such as `sans-serif` and `sans-serif-medium`.

## Third-party content

No external map tiles, commercial icon packs, album artwork, logos,
trademarks, or third-party photographs are bundled. The built image still
contains ordinary AOSP components and resources governed by their respective
AOSP notices and licenses.

## Verified implementation screenshot

`docs/images/folded-earth-aaos17.png` is a 1408x792 screenshot from the final
wiped-data AAOS 17 verification boot. Its SHA-256 digest is:

```text
3518b58ce3e1857eac0b4a05686baaea27915c6c66e74552a39b76424afde700
```

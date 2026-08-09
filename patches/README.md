# Bundled AOSP patches

These patches contain the only Folded Earth changes outside
`vendor/foldedearth`. They are generated with `git format-patch` and applied
with `git am`, preserving authorship, author dates, and commit messages.

## `packages/apps/Car/SystemUI`

Base: `8dd6b4135ad531ae26adc96f99a4f6f2eb693138`

1. `0001-Fix-Scalable-UI-selection-for-redirected-tasks.patch`
2. `0002-CarSystemUI-support-privileged-HVAC-panel-toggle.patch`

Source commit: `e41ed0e5b86ac7774e992647ce5fb018213de26d`

Expected final tree: `03af194cdbe27c82a40550a9c6216e8da43de169`

## `device/generic/car`

Base: `f7883270a86b40fb7c3f11f2f755af4a43d0beef`

1. `0001-Fix-car-multi-display-property-partitions.patch`

Source commit: `c9ae54c4d60f68b66cb1d03a9b2a77d4870e9179`

Expected final tree: `dc033fc4472053c253558849ee240e1eb1821a2b`

Use `scripts/apply-aosp-patches.sh` instead of applying the files manually. It
checks patch digests, the supported tag, target revisions, and worktree
cleanliness before it changes either project. Imported commit IDs may differ
because the importing user and time become the new committer metadata; the
script verifies the exact resulting Git tree instead.

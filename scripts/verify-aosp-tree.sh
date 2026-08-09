#!/usr/bin/env bash

set -euo pipefail

readonly SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
readonly FOLDED_EARTH_ROOT="$(cd -- "${SCRIPT_DIR}/.." && pwd)"
readonly AOSP_TOP="${1:-$(cd -- "${FOLDED_EARTH_ROOT}/../.." && pwd)}"

readonly VENDOR_REQUIRED="08885c31f038bf4e9cb2bfa44897f1c8fd33271f"
readonly SYSTEMUI_FINAL_TREE="03af194cdbe27c82a40550a9c6216e8da43de169"
readonly DEVICE_CAR_FINAL_TREE="dc033fc4472053c253558849ee240e1eb1821a2b"

die() {
    printf 'error: %s\n' "$*" >&2
    exit 1
}

check_clean_tree() {
    local project_path="$1"
    local expected_tree="$2"
    local project="${AOSP_TOP}/${project_path}"

    [[ "$(git -C "${project}" rev-parse 'HEAD^{tree}')" == "${expected_tree}" ]] ||
        die "${project_path} does not have the expected source tree ${expected_tree}"
    [[ -z "$(git -C "${project}" status --porcelain)" ]] ||
        die "${project_path} has local changes"
}

[[ -f "${AOSP_TOP}/build/envsetup.sh" ]] ||
    die "${AOSP_TOP} does not look like an AOSP root"

git -C "${FOLDED_EARTH_ROOT}" merge-base --is-ancestor \
    "${VENDOR_REQUIRED}" HEAD || die "vendor/foldedearth lacks the verified implementation history"
[[ -z "$(git -C "${FOLDED_EARTH_ROOT}" status --porcelain)" ]] ||
    die "vendor/foldedearth has local changes"

git -C "${AOSP_TOP}/build/make" tag --points-at HEAD | \
    grep -qx 'android-17.0.0_r1' || die "build/make is not at android-17.0.0_r1"

check_clean_tree "packages/apps/Car/SystemUI" "${SYSTEMUI_FINAL_TREE}"
check_clean_tree "device/generic/car" "${DEVICE_CAR_FINAL_TREE}"

[[ -f "${FOLDED_EARTH_ROOT}/products/folded_earth_car_x86_64.mk" ]] ||
    die "Folded Earth product definition is missing"

printf '%s\n' \
    'Folded Earth tree verification passed.' \
    'Lunch target: folded_earth_car_x86_64-trunk_staging-userdebug'

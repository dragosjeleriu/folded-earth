#!/usr/bin/env bash

set -euo pipefail

readonly SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
readonly FOLDED_EARTH_ROOT="$(cd -- "${SCRIPT_DIR}/.." && pwd)"
readonly AOSP_TOP="${1:-$(cd -- "${FOLDED_EARTH_ROOT}/../.." && pwd)}"
readonly BASE_TAG="android-17.0.0_r1"

readonly SYSTEMUI_PATH="packages/apps/Car/SystemUI"
readonly SYSTEMUI_BASE="8dd6b4135ad531ae26adc96f99a4f6f2eb693138"
readonly SYSTEMUI_FINAL_TREE="03af194cdbe27c82a40550a9c6216e8da43de169"
readonly SYSTEMUI_PATCH_DIR="patches/packages-apps-Car-SystemUI"

readonly DEVICE_CAR_PATH="device/generic/car"
readonly DEVICE_CAR_BASE="f7883270a86b40fb7c3f11f2f755af4a43d0beef"
readonly DEVICE_CAR_FINAL_TREE="dc033fc4472053c253558849ee240e1eb1821a2b"
readonly DEVICE_CAR_PATCH_DIR="patches/device-generic-car"

die() {
    printf 'error: %s\n' "$*" >&2
    exit 1
}

verify_patch_files() {
    (
        cd -- "${FOLDED_EARTH_ROOT}/patches"
        sha256sum --check --status SHA256SUMS
    ) || die "bundled patch checksum verification failed"
}

project_head() {
    git -C "${AOSP_TOP}/$1" rev-parse HEAD
}

project_tree() {
    git -C "${AOSP_TOP}/$1" rev-parse 'HEAD^{tree}'
}

check_project() {
    local project_path="$1"
    local expected_base="$2"
    local expected_final_tree="$3"
    local project="${AOSP_TOP}/${project_path}"

    git -C "${project}" rev-parse --git-dir >/dev/null 2>&1 ||
        die "${project_path} is not a Git checkout"
    [[ -z "$(git -C "${project}" status --porcelain)" ]] ||
        die "${project_path} has local changes"

    local tag_revision
    tag_revision="$(git -C "${project}" rev-parse "${BASE_TAG}^{commit}")"
    [[ "${tag_revision}" == "${expected_base}" ]] ||
        die "${project_path}: ${BASE_TAG} resolves to ${tag_revision}, expected ${expected_base}"

    local current current_tree
    current="$(project_head "${project_path}")"
    current_tree="$(project_tree "${project_path}")"
    [[ "${current}" == "${expected_base}" || "${current_tree}" == "${expected_final_tree}" ]] ||
        die "${project_path} is at unsupported revision ${current}"
}

apply_series() {
    local project_path="$1"
    local expected_base="$2"
    local expected_final_tree="$3"
    local patch_directory="$4"
    local project="${AOSP_TOP}/${project_path}"

    if [[ "$(project_tree "${project_path}")" == "${expected_final_tree}" ]]; then
        printf '%s: patches already applied\n' "${project_path}"
        return
    fi

    [[ "$(project_head "${project_path}")" == "${expected_base}" ]] ||
        die "${project_path} is not at the expected patch base"

    mapfile -t patches < <(
        find "${FOLDED_EARTH_ROOT}/${patch_directory}" \
            -maxdepth 1 -type f -name '*.patch' -print | sort
    )
    [[ "${#patches[@]}" -gt 0 ]] || die "no patches found for ${project_path}"

    printf '%s: applying %d patch(es)\n' "${project_path}" "${#patches[@]}"
    if ! git -C "${project}" am "${patches[@]}"; then
        git -C "${project}" am --abort
        die "failed to apply patches to ${project_path}; the git-am operation was aborted"
    fi

    local actual_tree
    actual_tree="$(project_tree "${project_path}")"
    [[ "${actual_tree}" == "${expected_final_tree}" ]] ||
        die "${project_path} ended with tree ${actual_tree}, expected ${expected_final_tree}"
}

[[ -f "${AOSP_TOP}/build/envsetup.sh" ]] ||
    die "${AOSP_TOP} does not look like an AOSP root"

verify_patch_files
check_project "${SYSTEMUI_PATH}" "${SYSTEMUI_BASE}" "${SYSTEMUI_FINAL_TREE}"
check_project "${DEVICE_CAR_PATH}" "${DEVICE_CAR_BASE}" "${DEVICE_CAR_FINAL_TREE}"

apply_series \
    "${SYSTEMUI_PATH}" "${SYSTEMUI_BASE}" "${SYSTEMUI_FINAL_TREE}" "${SYSTEMUI_PATCH_DIR}"
apply_series \
    "${DEVICE_CAR_PATH}" "${DEVICE_CAR_BASE}" "${DEVICE_CAR_FINAL_TREE}" "${DEVICE_CAR_PATCH_DIR}"

printf 'Folded Earth AOSP patches applied successfully.\n'

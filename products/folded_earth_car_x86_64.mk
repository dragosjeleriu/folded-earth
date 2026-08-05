#
# Folded Earth
#
# SPDX-License-Identifier: Apache-2.0
#

# PRODUCT_COPY_FILES keeps the first source assigned to a destination.
# Add our config before inheriting the stock product so it wins.
PRODUCT_COPY_FILES += \
    vendor/foldedearth/emulator/config.ini.folded_earth_md:config.ini

# Full CarSystemUI bar layouts reference private target resources and custom
# SystemUI attributes, so compile them directly into their owning resource module.
PRODUCT_PACKAGE_OVERLAYS += \
    vendor/foldedearth/overlay

PRODUCT_ENFORCE_RRO_EXCLUDED_OVERLAYS += \
    vendor/foldedearth/overlay/packages/apps/Car/SystemUI/pods/systembar/standard/res \
    vendor/foldedearth/overlay/packages/apps/Car/SystemUI/pods/hvac/ui/res

# Retain the complete stock AAOS multi-display product.
$(call inherit-product, device/generic/car/sdk_car_md_x86_64.mk)

# Folded Earth application and runtime resource overlays.
PRODUCT_PACKAGES += \
    FoldedEarthHome \
    FoldedEarthFrameworkRRO \
    FoldedEarthLauncherRRO \
    FoldedEarthCarServiceRRO \
    FoldedEarthSystemUIRRO \
    allowed_privapp_com.foldedearth.home \
    allowed_default_com.foldedearth.home

# Scalable UI requires this system feature.
PRODUCT_COPY_FILES += \
    packages/services/Car/car_product/dewd/android.software.car.splitscreen_multitasking.xml:$(TARGET_COPY_OUT_PRODUCT)/etc/permissions/android.software.car.splitscreen_multitasking.xml

PRODUCT_NAME := folded_earth_car_x86_64
PRODUCT_DEVICE := emulator_car64_x86_64
PRODUCT_BRAND := Android
PRODUCT_MODEL := Folded Earth multi-display emulator
PRODUCT_MANUFACTURER := Folded Earth

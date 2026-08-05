package com.foldedearth.home.data.range;

import android.car.Car;
import android.car.VehiclePropertyIds;
import android.car.hardware.CarPropertyConfig;
import android.car.hardware.CarPropertyValue;
import android.car.hardware.property.CarPropertyManager;
import android.content.Context;
import android.util.Log;

import com.foldedearth.home.R;

public final class CarRangeRepository implements RangeRepository {
    private static final String TAG = "FoldedEarthRange";

    private static final int GLOBAL_AREA_ID = 0;
    private static final float METERS_PER_KILOMETER = 1000f;

    private final Context mContext;
    private final RangeRepository mUnavailableRepository;

    private Listener mListener;
    private Car mCar;
    private CarPropertyManager mPropertyManager;

    private boolean mStarted;
    private boolean mConfigured;

    private Float mRangeMeters;
    private Float mBatteryLevelWh;
    private Float mBatteryCapacityWh;

    public CarRangeRepository(Context context) {
        mContext = context.getApplicationContext();
        mUnavailableRepository = new UnavailableRangeRepository(mContext);
    }

    @Override
    public RangeUiState getState() {
        if (!hasUsableState()) {
            return mUnavailableRepository.getState();
        }

        int energyPercent =
                Math.round(
                        (mBatteryLevelWh / mBatteryCapacityWh)
                                * 100f);

        int estimatedRangeKm =
                Math.round(mRangeMeters / METERS_PER_KILOMETER);

        return new RangeUiState(
                true,
                energyPercent,
                estimatedRangeKm,
                mContext.getString(R.string.fe_range_live_data));
    }

    @Override
    public void start(Listener listener) {
        mListener = listener;

        if (mStarted) {
            publishState();
            return;
        }

        mStarted = true;
        publishState();

        try {
            mCar =
                    Car.createCar(
                            mContext,
                            null,
                            Car.CAR_WAIT_TIMEOUT_DO_NOT_WAIT,
                            mCarLifecycleListener);
        } catch (RuntimeException exception) {
            Log.w(TAG, "Could not connect to Car Service", exception);
            publishState();
        }
    }

    @Override
    public void stop() {
        mStarted = false;

        disconnectPropertyManager();

        Car car = mCar;
        mCar = null;
        if (car != null) {
            car.disconnect();
        }

        resetConfigurationAndValues();
        mListener = null;
    }

    @Override
    public void cycleDriveMode() {
        // AAOS does not define a standard vehicle drive-mode property.
        // A physical target may provide an OEM vendor property later.
    }

    private final Car.CarServiceLifecycleListener mCarLifecycleListener =
            (car, ready) -> {
                if (!mStarted) {
                    return;
                }

                if (!ready) {
                    disconnectPropertyManager();
                    resetConfigurationAndValues();
                    publishState();
                    return;
                }

                mCar = car;
                connectPropertyManager(car);
            };

    private void connectPropertyManager(Car car) {
        disconnectPropertyManager();
        resetConfigurationAndValues();

        try {
            mPropertyManager =
                    car.getCarManager(CarPropertyManager.class);

            if (mPropertyManager == null) {
                Log.w(TAG, "CarPropertyManager is unavailable");
                publishState();
                return;
            }

            configureProperties();
        } catch (RuntimeException exception) {
            Log.w(TAG, "Could not configure range properties", exception);
            disconnectPropertyManager();
            resetConfigurationAndValues();
            publishState();
        }
    }

    private void configureProperties() {
        CarPropertyConfig<?> rangeConfig =
                getConfig(
                        VehiclePropertyIds.RANGE_REMAINING,
                        Float.class);

        CarPropertyConfig<?> batteryLevelConfig =
                getConfig(
                        VehiclePropertyIds.EV_BATTERY_LEVEL,
                        Float.class);

        CarPropertyConfig<?> batteryCapacityConfig =
                getConfig(
                        VehiclePropertyIds.EV_CURRENT_BATTERY_CAPACITY,
                        Float.class);

        if (rangeConfig == null
                || batteryLevelConfig == null
                || batteryCapacityConfig == null) {
            Log.w(TAG, "One or more required range properties are unsupported");
            publishState();
            return;
        }

        if (!supportsGlobalArea(rangeConfig)
                || !supportsGlobalArea(batteryLevelConfig)
                || !supportsGlobalArea(batteryCapacityConfig)) {
            Log.w(TAG, "One or more range properties are not global");
            publishState();
            return;
        }

        if (!isReadable(rangeConfig)
                || !isReadable(batteryLevelConfig)
                || !isReadable(batteryCapacityConfig)) {
            Log.w(TAG, "One or more range properties are not readable");
            publishState();
            return;
        }

        mConfigured = true;

        boolean rangeRegistered =
                registerProperty(
                        VehiclePropertyIds.RANGE_REMAINING,
                        CarPropertyManager.SENSOR_RATE_NORMAL);

        boolean batteryLevelRegistered =
                registerProperty(
                        VehiclePropertyIds.EV_BATTERY_LEVEL,
                        CarPropertyManager.SENSOR_RATE_NORMAL);

        boolean batteryCapacityRegistered =
                registerProperty(
                        VehiclePropertyIds.EV_CURRENT_BATTERY_CAPACITY,
                        CarPropertyManager.SENSOR_RATE_ONCHANGE);

        if (!(rangeRegistered
                && batteryLevelRegistered
                && batteryCapacityRegistered)) {
            Log.w(TAG, "Could not register every range callback");
            mConfigured = false;
            unregisterPropertyCallbacks();
            clearValues();
        }

        // Each successful subscription delivers its initial value.
        publishState();
    }

    private CarPropertyConfig<?> getConfig(
            int propertyId,
            Class<?> expectedType) {
        CarPropertyConfig<?> config =
                mPropertyManager.getCarPropertyConfig(propertyId);

        if (config == null) {
            return null;
        }

        if (!expectedType.equals(config.getPropertyType())) {
            Log.w(
                    TAG,
                    "Unexpected type for property "
                            + propertyId
                            + ": "
                            + config.getPropertyType());
            return null;
        }

        return config;
    }

    private boolean registerProperty(
            int propertyId,
            float updateRateHz) {
        return mPropertyManager.registerCallback(
                mPropertyCallback,
                propertyId,
                updateRateHz);
    }

    private static boolean supportsGlobalArea(
            CarPropertyConfig<?> config) {
        for (int areaId : config.getAreaIds()) {
            if (areaId == GLOBAL_AREA_ID) {
                return true;
            }
        }

        return false;
    }

    private static boolean isReadable(
            CarPropertyConfig<?> config) {
        int access = config.getAccess();

        return access
                        == CarPropertyConfig.VEHICLE_PROPERTY_ACCESS_READ
                || access
                        == CarPropertyConfig.VEHICLE_PROPERTY_ACCESS_READ_WRITE;
    }

    private final CarPropertyManager.CarPropertyEventCallback mPropertyCallback =
            new CarPropertyManager.CarPropertyEventCallback() {
                @Override
                @SuppressWarnings("rawtypes")
                public void onChangeEvent(CarPropertyValue value) {
                    if (!mStarted
                            || !mConfigured
                            || value == null
                            || value.getAreaId() != GLOBAL_AREA_ID) {
                        return;
                    }

                    int propertyId = value.getPropertyId();

                    if (value.getStatus()
                            != CarPropertyValue.STATUS_AVAILABLE) {
                        clearValue(propertyId);
                        publishState();
                        return;
                    }

                    Object rawValue = value.getValue();

                    switch (propertyId) {
                        case VehiclePropertyIds.RANGE_REMAINING:
                            mRangeMeters =
                                    rawValue instanceof Float
                                            ? (Float) rawValue
                                            : null;
                            break;

                        case VehiclePropertyIds.EV_BATTERY_LEVEL:
                            mBatteryLevelWh =
                                    rawValue instanceof Float
                                            ? (Float) rawValue
                                            : null;
                            break;

                        case VehiclePropertyIds.EV_CURRENT_BATTERY_CAPACITY:
                            mBatteryCapacityWh =
                                    rawValue instanceof Float
                                            ? (Float) rawValue
                                            : null;
                            break;

                        default:
                            return;
                    }

                    publishState();
                }

                @Override
                public void onErrorEvent(int propertyId, int areaId) {
                    // This repository performs no property writes.
                }
            };

    private boolean hasUsableState() {
        return mConfigured
                && mRangeMeters != null
                && Float.isFinite(mRangeMeters)
                && mRangeMeters >= 0f
                && mBatteryLevelWh != null
                && Float.isFinite(mBatteryLevelWh)
                && mBatteryLevelWh >= 0f
                && mBatteryCapacityWh != null
                && Float.isFinite(mBatteryCapacityWh)
                && mBatteryCapacityWh > 0f;
    }

    private void clearValue(int propertyId) {
        switch (propertyId) {
            case VehiclePropertyIds.RANGE_REMAINING:
                mRangeMeters = null;
                break;

            case VehiclePropertyIds.EV_BATTERY_LEVEL:
                mBatteryLevelWh = null;
                break;

            case VehiclePropertyIds.EV_CURRENT_BATTERY_CAPACITY:
                mBatteryCapacityWh = null;
                break;

            default:
                break;
        }
    }

    private void clearValues() {
        mRangeMeters = null;
        mBatteryLevelWh = null;
        mBatteryCapacityWh = null;
    }

    private void disconnectPropertyManager() {
        unregisterPropertyCallbacks();
        mPropertyManager = null;
    }

    private void unregisterPropertyCallbacks() {
        if (mPropertyManager == null) {
            return;
        }

        try {
            mPropertyManager.unregisterCallback(mPropertyCallback);
        } catch (RuntimeException exception) {
            Log.w(TAG, "Could not unregister range callbacks", exception);
        }
    }

    private void resetConfigurationAndValues() {
        mConfigured = false;
        clearValues();
    }

    private void publishState() {
        Listener listener = mListener;
        if (listener != null) {
            listener.onRangeStateChanged(getState());
        }
    }
}
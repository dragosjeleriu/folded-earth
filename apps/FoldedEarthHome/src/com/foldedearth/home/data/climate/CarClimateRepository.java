package com.foldedearth.home.data.climate;

import android.car.Car;
import android.car.VehicleAreaSeat;
import android.car.VehiclePropertyIds;
import android.car.hardware.CarPropertyConfig;
import android.car.hardware.CarPropertyValue;
import android.car.hardware.property.CarPropertyManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.foldedearth.home.R;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class CarClimateRepository implements ClimateRepository {
    private static final String TAG = "FoldedEarthClimate";

    private static final int INVALID_AREA_ID = -1;
    private static final int DRIVER_SEAT = VehicleAreaSeat.SEAT_ROW_1_LEFT;

    private int mAutomaticModeAreaId = INVALID_AREA_ID;
    private int mClimatePowerAreaId = INVALID_AREA_ID;

    private Boolean mAutomaticModeOn;
    private Boolean mClimatePowerOn;

    private final Context mContext;
    private final Handler mMainHandler;
    private final ClimateRepository mUnavailableRepository;

    private Listener mListener;
    private Car mCar;
    private CarPropertyManager mPropertyManager;
    private ExecutorService mWriteExecutor;

    private boolean mStarted;
    private boolean mConfigured;

    private int mTemperatureAreaId = INVALID_AREA_ID;
    private int mFanAreaId = INVALID_AREA_ID;
    private int mAcAreaId = INVALID_AREA_ID;
    private int mSeatTemperatureAreaId = INVALID_AREA_ID;

    private int mFanMin;
    private int mFanMax;
    private int mFanUiMax;
    private int mSeatHeatingMax;

    private Float mTemperatureCelsius;
    private Integer mFanLevel;
    private Boolean mAirConditioningOn;
    private Integer mSeatTemperatureLevel;

    public CarClimateRepository(Context context) {
        mContext = context.getApplicationContext();
        mMainHandler = new Handler(Looper.getMainLooper());
        mUnavailableRepository = new UnavailableClimateRepository(mContext);
    }

    @Override
    public ClimateUiState getState() {
        if (!hasUsableClimateService()) {
            return mUnavailableRepository.getState();
        }

        boolean powerOn = Boolean.TRUE.equals(mClimatePowerOn);
        boolean hasTemperature = mTemperatureCelsius != null;

        return new ClimateUiState(
                true,
                hasTemperature
                        ? formatTemperature(mTemperatureCelsius)
                        : mContext.getString(R.string.fe_climate_unavailable_value),
                hasTemperature
                        ? mContext.getString(R.string.fe_climate_temperature_unit)
                        : "",
                mFanLevel != null ? mFanLevel : mFanMin,
                powerOn,
                powerOn && Boolean.TRUE.equals(mAirConditioningOn),
                Math.max(
                        0,
                        mSeatTemperatureLevel != null
                                ? mSeatTemperatureLevel
                                : 0));
    }

    @Override
    public void start(Listener listener) {
        mListener = listener;

        if (mStarted) {
            publishState();
            return;
        }

        mStarted = true;
        mWriteExecutor =
                Executors.newSingleThreadExecutor(
                        runnable -> new Thread(runnable, "FoldedEarthClimateWriter"));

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

        ExecutorService executor = mWriteExecutor;
        mWriteExecutor = null;
        if (executor != null) {
            executor.shutdownNow();
        }

        resetConfigurationAndValues();
        mListener = null;
    }

    @Override
    public void cycleFanLevel() {
        if (!hasUsableClimateService()) {
            return;
        }

        boolean powerWasOff = !Boolean.TRUE.equals(mClimatePowerOn);

        int current =
                mFanLevel != null
                        ? Math.max(mFanMin, Math.min(mFanLevel, mFanUiMax))
                        : mFanMin;

        int firstRunningLevel = Math.min(mFanUiMax, mFanMin + 1);

        int requested =
                powerWasOff
                        ? firstRunningLevel
                        : current >= mFanUiMax
                                ? mFanMin
                                : current + 1;

        mClimatePowerOn = true;
        mAutomaticModeOn = false;
        mFanLevel = requested;
        publishState();

        // The single-thread executor preserves this write order.
        if (powerWasOff) {
            writeProperty(
                    Boolean.class,
                    VehiclePropertyIds.HVAC_POWER_ON,
                    mClimatePowerAreaId,
                    true);
        }

        writeProperty(
                Boolean.class,
                VehiclePropertyIds.HVAC_AUTO_ON,
                mAutomaticModeAreaId,
                false);

        writeProperty(
                Integer.class,
                VehiclePropertyIds.HVAC_FAN_SPEED,
                mFanAreaId,
                requested);
    }

    @Override
    public void toggleAirConditioning() {
        if (!hasUsableClimateService()) {
            return;
        }

        boolean powerWasOff = !Boolean.TRUE.equals(mClimatePowerOn);
        boolean requested =
                powerWasOff || !Boolean.TRUE.equals(mAirConditioningOn);

        mClimatePowerOn = true;
        mAutomaticModeOn = false;
        mAirConditioningOn = requested;
        publishState();

        if (powerWasOff) {
            writeProperty(
                    Boolean.class,
                    VehiclePropertyIds.HVAC_POWER_ON,
                    mClimatePowerAreaId,
                    true);
        }

        writeProperty(
                Boolean.class,
                VehiclePropertyIds.HVAC_AUTO_ON,
                mAutomaticModeAreaId,
                false);

        writeProperty(
                Boolean.class,
                VehiclePropertyIds.HVAC_AC_ON,
                mAcAreaId,
                requested);
    }

    @Override
    public void cycleSeatHeating() {
        if (!hasUsableClimateService()) {
            return;
        }

        // Negative values represent cooling. Pressing the heating button
        // moves from cooling/off to heating level one.
        int currentHeatingLevel =
                Math.max(
                        0,
                        mSeatTemperatureLevel != null
                                ? mSeatTemperatureLevel
                                : 0);
        int requested =
                currentHeatingLevel >= mSeatHeatingMax
                        ? 0
                        : currentHeatingLevel + 1;

        mSeatTemperatureLevel = requested;
        publishState();

        writeProperty(
                Integer.class,
                VehiclePropertyIds.HVAC_SEAT_TEMPERATURE,
                mSeatTemperatureAreaId,
                requested);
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
            mPropertyManager = car.getCarManager(CarPropertyManager.class);
            if (mPropertyManager == null) {
                Log.w(TAG, "CarPropertyManager is unavailable");
                publishState();
                return;
            }

            configureProperties();
        } catch (RuntimeException exception) {
            Log.w(TAG, "Could not configure climate properties", exception);
            disconnectPropertyManager();
            resetConfigurationAndValues();
            publishState();
        }
    }

    private void configureProperties() {
        CarPropertyConfig<?> temperatureConfig =
                getConfig(VehiclePropertyIds.HVAC_TEMPERATURE_SET, Float.class);
        CarPropertyConfig<?> fanConfig =
                getConfig(VehiclePropertyIds.HVAC_FAN_SPEED, Integer.class);
        CarPropertyConfig<?> acConfig =
                getConfig(VehiclePropertyIds.HVAC_AC_ON, Boolean.class);
        CarPropertyConfig<?> seatConfig =
                getConfig(VehiclePropertyIds.HVAC_SEAT_TEMPERATURE, Integer.class);
        CarPropertyConfig<?> automaticModeConfig =
                getConfig(VehiclePropertyIds.HVAC_AUTO_ON, Boolean.class);
        CarPropertyConfig<?> climatePowerConfig =
                getConfig(VehiclePropertyIds.HVAC_POWER_ON, Boolean.class);

        if (temperatureConfig == null
                || fanConfig == null
                || acConfig == null
                || seatConfig == null
                || automaticModeConfig == null
                || climatePowerConfig == null) {
            Log.w(TAG, "One or more required climate properties are unsupported");
            publishState();
            return;
        }

        mTemperatureAreaId = findDriverArea(temperatureConfig);
        mFanAreaId = findDriverArea(fanConfig);
        mAcAreaId = findDriverArea(acConfig);
        mSeatTemperatureAreaId = findDriverArea(seatConfig);
        mAutomaticModeAreaId = findDriverArea(automaticModeConfig);
        mClimatePowerAreaId = findDriverArea(climatePowerConfig);

        if (mTemperatureAreaId == INVALID_AREA_ID
                || mFanAreaId == INVALID_AREA_ID
                || mAcAreaId == INVALID_AREA_ID
                || mSeatTemperatureAreaId == INVALID_AREA_ID
                || mAutomaticModeAreaId == INVALID_AREA_ID
                || mClimatePowerAreaId == INVALID_AREA_ID) {
            Log.w(TAG, "One or more climate properties do not support the driver seat");
            publishState();
            return;
        }

        if (!isReadable(temperatureConfig)
                || !isReadWrite(fanConfig)
                || !isReadWrite(acConfig)
                || !isReadWrite(seatConfig)
                || !isReadWrite(automaticModeConfig)
                || !isReadWrite(climatePowerConfig)) {
            Log.w(TAG, "Required climate property access is unavailable");
            publishState();
            return;
        }

        Integer fanMin = integerMin(fanConfig, mFanAreaId);
        Integer fanMax = integerMax(fanConfig, mFanAreaId);
        Integer seatMax = integerMax(seatConfig, mSeatTemperatureAreaId);

        if (fanMin == null
                || fanMax == null
                || fanMin > fanMax
                || seatMax == null
                || seatMax < 1) {
            Log.w(TAG, "Climate property limits are invalid");
            publishState();
            return;
        }

        mFanMin = fanMin;
        mFanMax = fanMax;
        // The stock CarSystemUI FanSpeedBar exposes six positions:
        // OFF, four intermediate levels, and MAX.
        mFanUiMax = Math.min(mFanMax, mFanMin + 5);
        mSeatHeatingMax = seatMax;
        mConfigured = true;

        boolean temperatureRegistered =
                registerProperty(VehiclePropertyIds.HVAC_TEMPERATURE_SET);
        boolean fanRegistered =
                registerProperty(VehiclePropertyIds.HVAC_FAN_SPEED);
        boolean acRegistered =
                registerProperty(VehiclePropertyIds.HVAC_AC_ON);
        boolean seatRegistered =
                registerProperty(VehiclePropertyIds.HVAC_SEAT_TEMPERATURE);
        boolean automaticModeRegistered =
                registerProperty(VehiclePropertyIds.HVAC_AUTO_ON);
        boolean climatePowerRegistered =
                registerProperty(VehiclePropertyIds.HVAC_POWER_ON);

        if (!(temperatureRegistered
            && fanRegistered
            && acRegistered
            && seatRegistered
            && automaticModeRegistered
            && climatePowerRegistered)) {
                Log.w(TAG, "Could not register every climate callback");
                mConfigured = false;
                unregisterPropertyCallbacks();
                clearValues();
        }

        // registerCallback supplies the initial value asynchronously.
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

    private boolean registerProperty(int propertyId) {
        return mPropertyManager.registerCallback(
                mPropertyCallback,
                propertyId,
                CarPropertyManager.SENSOR_RATE_ONCHANGE);
    }

    private static int findDriverArea(CarPropertyConfig<?> config) {
        for (int areaId : config.getAreaIds()) {
            // This also handles a physical vehicle that groups multiple
            // seats into one area ID containing the driver's seat.
            if ((areaId & DRIVER_SEAT) != 0) {
                return areaId;
            }
        }

        return INVALID_AREA_ID;
    }

    private static boolean isReadable(CarPropertyConfig<?> config) {
        int access = config.getAccess();
        return access == CarPropertyConfig.VEHICLE_PROPERTY_ACCESS_READ
                || access == CarPropertyConfig.VEHICLE_PROPERTY_ACCESS_READ_WRITE;
    }

    private static boolean isReadWrite(CarPropertyConfig<?> config) {
        return config.getAccess()
                == CarPropertyConfig.VEHICLE_PROPERTY_ACCESS_READ_WRITE;
    }

    @SuppressWarnings("deprecation")
    private static Integer integerMin(
            CarPropertyConfig<?> config,
            int areaId) {
        Object value = config.getMinValue(areaId);
        return value instanceof Integer ? (Integer) value : null;
    }

    @SuppressWarnings("deprecation")
    private static Integer integerMax(
            CarPropertyConfig<?> config,
            int areaId) {
        Object value = config.getMaxValue(areaId);
        return value instanceof Integer ? (Integer) value : null;
    }

    private final CarPropertyManager.CarPropertyEventCallback mPropertyCallback =
            new CarPropertyManager.CarPropertyEventCallback() {
                @Override
                @SuppressWarnings("rawtypes")
                public void onChangeEvent(CarPropertyValue value) {
                    if (!mStarted || !mConfigured || value == null) {
                        return;
                    }

                    int propertyId = value.getPropertyId();
                    if (value.getAreaId() != expectedArea(propertyId)) {
                        return;
                    }

                    if (value.getStatus() != CarPropertyValue.STATUS_AVAILABLE) {
                        clearValue(propertyId);
                        publishState();
                        return;
                    }

                    Object rawValue = value.getValue();

                    switch (propertyId) {
                        case VehiclePropertyIds.HVAC_TEMPERATURE_SET:
                            mTemperatureCelsius =
                                    rawValue instanceof Float
                                            ? (Float) rawValue
                                            : null;
                            break;

                        case VehiclePropertyIds.HVAC_FAN_SPEED:
                            mFanLevel =
                                    rawValue instanceof Integer
                                            ? (Integer) rawValue
                                            : null;
                            break;

                        case VehiclePropertyIds.HVAC_AC_ON:
                            mAirConditioningOn =
                                    rawValue instanceof Boolean
                                            ? (Boolean) rawValue
                                            : null;
                            break;

                        case VehiclePropertyIds.HVAC_SEAT_TEMPERATURE:
                            mSeatTemperatureLevel =
                                    rawValue instanceof Integer
                                            ? (Integer) rawValue
                                            : null;
                            break;

                        case VehiclePropertyIds.HVAC_AUTO_ON:
                            mAutomaticModeOn =
                                    rawValue instanceof Boolean
                                            ? (Boolean) rawValue
                                            : null;
                            break;

                        case VehiclePropertyIds.HVAC_POWER_ON:
                            mClimatePowerOn =
                                    rawValue instanceof Boolean
                                            ? (Boolean) rawValue
                                            : null;
                            break;

                        default:
                            return;
                    }

                    publishState();
                }

                @Override
                public void onErrorEvent(int propertyId, int areaId) {
                    if (!mStarted || areaId != expectedArea(propertyId)) {
                        return;
                    }

                    Log.w(TAG, "VHAL write failed for property " + propertyId);
                    clearValue(propertyId);
                    publishState();
                }
            };

    private int expectedArea(int propertyId) {
        switch (propertyId) {
            case VehiclePropertyIds.HVAC_TEMPERATURE_SET:
                return mTemperatureAreaId;

            case VehiclePropertyIds.HVAC_FAN_SPEED:
                return mFanAreaId;

            case VehiclePropertyIds.HVAC_AC_ON:
                return mAcAreaId;

            case VehiclePropertyIds.HVAC_SEAT_TEMPERATURE:
                return mSeatTemperatureAreaId;

            case VehiclePropertyIds.HVAC_AUTO_ON:
                return mAutomaticModeAreaId;

            case VehiclePropertyIds.HVAC_POWER_ON:
                return mClimatePowerAreaId;

            default:
                return INVALID_AREA_ID;
        }
    }

    private <T> void writeProperty(
            Class<T> propertyType,
            int propertyId,
            int areaId,
            T value) {
        CarPropertyManager manager = mPropertyManager;
        ExecutorService executor = mWriteExecutor;

        if (manager == null || executor == null) {
            clearValue(propertyId);
            publishState();
            return;
        }

        try {
            executor.execute(
                    () -> {
                        try {
                            manager.setProperty(
                                    propertyType,
                                    propertyId,
                                    areaId,
                                    value);
                        } catch (RuntimeException exception) {
                            Log.w(
                                    TAG,
                                    "Could not write climate property "
                                            + propertyId,
                                    exception);

                            mMainHandler.post(
                                    () -> {
                                        if (mStarted
                                                && manager == mPropertyManager) {
                                            clearValue(propertyId);
                                            publishState();
                                        }
                                    });
                        }
                    });
        } catch (RuntimeException exception) {
            Log.w(TAG, "Climate write executor rejected the operation", exception);
            clearValue(propertyId);
            publishState();
        }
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
            Log.w(TAG, "Could not unregister climate callbacks", exception);
        }
    }

    private boolean hasUsableClimateService() {
        return mConfigured && mClimatePowerOn != null;
    }

    private void clearValue(int propertyId) {
        switch (propertyId) {
            case VehiclePropertyIds.HVAC_TEMPERATURE_SET:
                mTemperatureCelsius = null;
                break;

            case VehiclePropertyIds.HVAC_FAN_SPEED:
                mFanLevel = null;
                break;

            case VehiclePropertyIds.HVAC_AC_ON:
                mAirConditioningOn = null;
                break;

            case VehiclePropertyIds.HVAC_SEAT_TEMPERATURE:
                mSeatTemperatureLevel = null;
                break;

            case VehiclePropertyIds.HVAC_AUTO_ON:
                mAutomaticModeOn = null;
                break;

            case VehiclePropertyIds.HVAC_POWER_ON:
                mClimatePowerOn = null;
                break;

            default:
                break;
        }
    }

    private void clearValues() {
        mTemperatureCelsius = null;
        mFanLevel = null;
        mAirConditioningOn = null;
        mSeatTemperatureLevel = null;
        mAutomaticModeOn = null;
        mClimatePowerOn = null;
    }

    private void resetConfigurationAndValues() {
        mConfigured = false;

        mTemperatureAreaId = INVALID_AREA_ID;
        mFanAreaId = INVALID_AREA_ID;
        mAcAreaId = INVALID_AREA_ID;
        mSeatTemperatureAreaId = INVALID_AREA_ID;
        mAutomaticModeAreaId = INVALID_AREA_ID;
        mClimatePowerAreaId = INVALID_AREA_ID;

        mFanMin = 0;
        mFanMax = 0;
        mFanUiMax = 0;
        mSeatHeatingMax = 0;

        clearValues();
    }

    private String formatTemperature(float temperatureCelsius) {
        float rounded = Math.round(temperatureCelsius);

        if (Math.abs(temperatureCelsius - rounded) < 0.01f) {
            return String.format(
                    Locale.getDefault(),
                    "%.0f",
                    temperatureCelsius);
        }

        return String.format(
                Locale.getDefault(),
                "%.1f",
                temperatureCelsius);
    }

    private void publishState() {
        Listener listener = mListener;
        if (listener != null) {
            listener.onClimateStateChanged(getState());
        }
    }
}
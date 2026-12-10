package com.github.lordzintick.api.lua.devices;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareDevice;

import java.util.HashMap;
import java.util.Objects;
import java.util.function.Function;

public final class LuaDevices {
    private static final HashMap<Class<? extends HardwareDevice>, Function<? extends HardwareDevice, ? extends LuaDevice<? extends HardwareDevice>>> MAP = new HashMap<>();

    public static final Function<DcMotor, LuaDcMotor> DCMOTOR = register(DcMotor.class, LuaDcMotor::new);

    private static <D extends HardwareDevice, LD extends LuaDevice<D>> Function<D, LD> register(Class<D> type, Function<D, LD> factory) {
        MAP.put(type, factory);
        return factory;
    }

    public static <D extends HardwareDevice, LD extends LuaDevice<D>> LD get(D device) {
        return ((Function<D, LD>) Objects.requireNonNull(MAP.get(device.getClass()))).apply(device);
    }
}

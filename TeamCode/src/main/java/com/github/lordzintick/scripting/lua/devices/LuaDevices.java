package com.github.lordzintick.scripting.lua.devices;

import com.qualcomm.hardware.lynx.LynxDcMotorController;
import com.qualcomm.hardware.lynx.LynxServoController;
import com.qualcomm.robotcore.hardware.*;

import java.util.*;
import java.util.function.Function;

/**
 * The registry of {@link LuaDevice LuaDevices} for the {@link com.github.lordzintick.scripting.lua.HardwareAPI}.
 */
public final class LuaDevices {
    private static final HashMap<String, Function<? extends HardwareDevice, ? extends LuaDevice<? extends HardwareDevice>>> MAP = new HashMap<>();


    public static final Function<DcMotor, LuaDcMotor> DCMOTOR = register(LuaDcMotor::new, "dcmotor");
    public static final Function<Servo, LuaServo> SERVO = register(LuaServo::new, "servo");


    private static <D extends HardwareDevice, LD extends LuaDevice<D>> Function<D, LD> register(Function<D, LD> factory, String name) {
        MAP.put(name, factory);
        return factory;
    }

    public static <D extends HardwareDevice, LD extends LuaDevice<D>> LD get(String typename, HardwareDevice device) {
        if (!MAP.containsKey(typename))
            throw new IllegalArgumentException("No hardware map defined for type '" + typename + "'");
        return ((Function<D, LD>) MAP.get(typename)).apply((D) device);
    }
}

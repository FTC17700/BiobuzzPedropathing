package com.github.lordzintick.scripting.lua.devices;

import com.github.lordzintick.scripting.lua.ILuaObject;

import java.util.Map;

public class LuaDeviceMapping<T extends LuaDevice<?>> implements ILuaObject {
    private final Map<String, T> mapping;
    private final Class<T> type;

    public LuaDeviceMapping(Map<String, T> mapping, Class<T> type) {
        this.mapping = mapping;
        this.type = type;
    }

    public T getDevice(String key) {
        return mapping.get(key);
    }

    public LuaDcMotor getDcMotor(String key) {
        if (type != LuaDcMotor.class) throw new UnsupportedOperationException();
        return (LuaDcMotor) getDevice(key);
    }

    public LuaServo getServo(String key) {
        if (type != LuaServo.class) throw new UnsupportedOperationException();
        return (LuaServo) getDevice(key);
    }
}

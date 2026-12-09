package com.github.lordzintick.api.lua.devices;

import java.util.Map;

public class LuaDeviceMapping<T extends LuaDevice> {
    private final Map<String, T> mapping;

    public LuaDeviceMapping(Map<String, T> mapping) {
        this.mapping = mapping;
    }

    public T getDevice(String key) {
        return mapping.get(key);
    }
}

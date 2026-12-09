package com.github.lordzintick.api.lua.devices;

import com.qualcomm.robotcore.hardware.HardwareDevice;

public abstract class LuaDevice<D extends HardwareDevice> {
    protected final D device;

    public LuaDevice(D device) {
        this.device = device;
    }
}

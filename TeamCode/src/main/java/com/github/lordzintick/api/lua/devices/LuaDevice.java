package com.github.lordzintick.api.lua.devices;

import com.github.lordzintick.api.lua.ILuaObject;
import com.qualcomm.robotcore.hardware.HardwareDevice;

public abstract class LuaDevice<D extends HardwareDevice> implements ILuaObject {
    protected final D device;

    public LuaDevice(D device) {
        this.device = device;
    }
}

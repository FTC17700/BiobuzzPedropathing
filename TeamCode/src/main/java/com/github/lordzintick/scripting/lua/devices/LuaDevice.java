package com.github.lordzintick.scripting.lua.devices;

import com.github.lordzintick.scripting.lua.ILuaObject;
import com.qualcomm.robotcore.hardware.HardwareDevice;

public abstract class LuaDevice<D extends HardwareDevice> implements ILuaObject {
    protected final D device;

    public LuaDevice(D device) {
        this.device = device;
    }
}

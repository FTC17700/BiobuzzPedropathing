package com.github.lordzintick.scripting.lua.devices;

import com.qualcomm.robotcore.hardware.Servo;

public class LuaServo extends LuaDevice<Servo> {
    public LuaServo(Servo device) {
        super(device);
    }

    public void setPosition(double pos) {
        device.setPosition(pos);
    }
}

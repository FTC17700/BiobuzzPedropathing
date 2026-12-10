package com.github.lordzintick.api.lua.wrapper;

import com.qualcomm.robotcore.hardware.Gamepad;

public class LuaGamepad extends LuaWrapper<Gamepad> {
    public LuaGamepad(Gamepad object) {
        super(object);
    }

    public boolean a() {return object.a;}
    public boolean b() {return object.b;}
    public boolean x() {return object.x;}
    public boolean y() {return object.y;}
    public boolean dpadLeft() {return object.dpad_left;}
    public boolean dpadRight() {return object.dpad_right;}
    public boolean dpadDown() {return object.dpad_down;}
    public boolean dpadUp() {return object.dpad_up;}
    public boolean lb() {return object.left_bumper;}
    public boolean rb() {return object.right_bumper;}
    public boolean lt() {return object.left_trigger_pressed;}
    public boolean rt() {return object.right_trigger_pressed;}
}

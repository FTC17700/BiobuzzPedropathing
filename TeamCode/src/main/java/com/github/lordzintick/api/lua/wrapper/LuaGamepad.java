package com.github.lordzintick.api.lua.wrapper;

import com.qualcomm.robotcore.hardware.Gamepad;

public class LuaGamepad {
    private final Gamepad gamepad;

    public LuaGamepad(Gamepad gamepad) {
        this.gamepad = gamepad;
    }

    public boolean a() {return gamepad.a;}
    public boolean b() {return gamepad.b;}
    public boolean x() {return gamepad.x;}
    public boolean y() {return gamepad.y;}
    public boolean dpadLeft() {return gamepad.dpad_left;}
    public boolean dpadRight() {return gamepad.dpad_right;}
    public boolean dpadDown() {return gamepad.dpad_down;}
    public boolean dpadUp() {return gamepad.dpad_up;}
    public boolean lb() {return gamepad.left_bumper;}
    public boolean rb() {return gamepad.right_bumper;}
    public boolean lt() {return gamepad.left_trigger_pressed;}
    public boolean rt() {return gamepad.right_trigger_pressed;}
}

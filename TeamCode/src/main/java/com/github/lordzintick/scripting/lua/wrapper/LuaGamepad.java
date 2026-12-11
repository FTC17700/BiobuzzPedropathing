package com.github.lordzintick.scripting.lua.wrapper;

import com.pedropathing.drivetrain.DrivePowers;
import com.qualcomm.robotcore.hardware.Gamepad;

public class LuaGamepad extends LuaWrapper<Gamepad> {
    public LuaGamepad(Gamepad object) {
        super(object);
    }

    public DrivePowers getDefaultDrivePowers() {
        return new DrivePowers(-leftStickY(), -leftStickX(), -rightStickX());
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
    public boolean start() {return object.start;}
    public boolean back() {return object.back;}

    public boolean aPressed() {return object.aWasPressed();}
    public boolean bPressed() {return object.bWasPressed();}
    public boolean xPressed() {return object.xWasPressed();}
    public boolean yPressed() {return object.yWasPressed();}
    public boolean dpadLeftPressed() {return object.dpadLeftWasPressed();}
    public boolean dpadRightPressed() {return object.dpadRightWasPressed();}
    public boolean dpadDownPressed() {return object.dpadDownWasPressed();}
    public boolean dpadUpPressed() {return object.dpadUpWasPressed();}
    public boolean lbPressed() {return object.leftBumperWasPressed();}
    public boolean rbPressed() {return object.rightBumperWasPressed();}
    public boolean ltPressed() {return object.leftTriggerWasPressed();}
    public boolean rtPressed() {return object.rightTriggerWasPressed();}
    public boolean startPressed() {return object.startWasPressed();}
    public boolean backPressed() {return object.backWasPressed();}

    public float leftStickX() {return object.left_stick_x;}
    public float leftStickY() {return object.left_stick_y;}
    public float rightStickX() {return object.right_stick_x;}
    public float rightStickY() {return object.right_stick_y;}

    public boolean leftStickButton() {return object.left_stick_button;}
    public boolean rightStickButton() {return object.right_stick_button;}
    public boolean leftStickButtonPressed() {return object.leftStickButtonWasPressed();}
    public boolean rightStickButtonPressed() {return object.rightStickButtonWasPressed();}
}

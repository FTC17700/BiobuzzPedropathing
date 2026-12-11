package com.github.lordzintick.scripting.lua.wrapper;


import org.firstinspires.ftc.robotcore.external.Telemetry;

public class LuaTelemetry extends LuaWrapper<Telemetry> {
    public LuaTelemetry(Telemetry object) {
        super(object);
    }

    public void addData(String caption, String data) {
        object.addData(caption, data);
    }

    public void update() {
        object.update();
    }
}

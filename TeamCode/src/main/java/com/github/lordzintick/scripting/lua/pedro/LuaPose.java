package com.github.lordzintick.scripting.lua.pedro;

import com.github.lordzintick.scripting.lua.wrapper.LuaWrapper;
import com.pedropathing.math.Pose;

public class LuaPose extends LuaWrapper<Pose> {
    public LuaPose(Pose object) {
        super(object);
    }

    public double x() {return object.x();}
    public double y() {return object.y();}
    public double heading() {return object.heading();}
}

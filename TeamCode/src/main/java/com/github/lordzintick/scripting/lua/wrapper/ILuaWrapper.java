package com.github.lordzintick.scripting.lua.wrapper;

import com.github.lordzintick.scripting.lua.ILuaObject;

@FunctionalInterface
public interface ILuaWrapper<T> extends ILuaObject {
    T object();
}

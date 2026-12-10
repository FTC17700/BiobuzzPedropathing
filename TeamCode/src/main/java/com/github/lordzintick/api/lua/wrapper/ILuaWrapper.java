package com.github.lordzintick.api.lua.wrapper;

import com.github.lordzintick.api.lua.ILuaObject;

@FunctionalInterface
public interface ILuaWrapper<T> extends ILuaObject {
    T object();
}

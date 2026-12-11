package com.github.lordzintick.scripting.lua.wrapper;

public abstract class LuaWrapper<T> implements ILuaWrapper<T> {
    protected final T object;

    public LuaWrapper(T object) {
        this.object = object;
    }

    @Override
    public T object() {
        return object;
    }
}

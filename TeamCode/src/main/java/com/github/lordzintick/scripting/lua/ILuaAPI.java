package com.github.lordzintick.scripting.lua;

/**
 * The base marker interface for all Lua APIs. It is better to augment an existing API then create a new one.
 */
public interface ILuaAPI extends ILuaObject {
    default void init() {}
    default void start() {}
    default void stop() {}
}

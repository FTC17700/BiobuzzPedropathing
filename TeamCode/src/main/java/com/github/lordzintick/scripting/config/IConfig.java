package com.github.lordzintick.scripting.config;

import com.github.lordzintick.scripting.lua.ILuaObject;
import com.mojang.serialization.Codec;

public interface IConfig<T extends IConfig<T>> extends ILuaObject {
}

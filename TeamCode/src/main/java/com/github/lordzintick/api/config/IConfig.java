package com.github.lordzintick.api.config;

import com.github.lordzintick.api.lua.ILuaObject;
import com.mojang.serialization.Codec;

public interface IConfig<T extends IConfig<T>> extends ILuaObject {
}

package com.github.lordzintick.api.config;

import com.mojang.serialization.Codec;

public interface IConfig<T extends IConfig> {
    Codec<T> getCodec();
}

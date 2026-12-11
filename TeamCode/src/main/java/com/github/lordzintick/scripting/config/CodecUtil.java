package com.github.lordzintick.scripting.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import java.util.Locale;

public final class CodecUtil {
    private CodecUtil() {}

    public static <E extends Enum<E>> Codec<E> enumCodec(Class<E> enumClass) {
        return Codec.STRING.comapFlatMap(
                name -> {
                    try {
                        return DataResult.success(Enum.valueOf(enumClass, name.toUpperCase(Locale.ROOT)));
                    } catch (IllegalArgumentException e) {
                        return DataResult.error("Unknown value '" + name + "' for enum " + enumClass.getSimpleName());
                    }
                },
                value -> value.name().toLowerCase(Locale.ROOT)
        );
    }
}

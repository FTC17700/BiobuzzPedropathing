package com.github.lordzintick.scripting.config;

import com.github.lordzintick.scripting.IFileManager;
import com.github.lordzintick.scripting.LuaScriptOpMode;
import com.github.lordzintick.scripting.lua.ILuaAPI;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

import java.io.InputStream;
import java.io.InputStreamReader;

public class ConfigAPI implements ILuaAPI {
    private final IFileManager fileManager;

    public ConfigAPI(LuaScriptOpMode opMode) {
        this.fileManager = opMode == null ? null : opMode.fileManager;
    }

    public <T extends IConfig<T>> T loadConfig(String path, String typeName) {
        try (InputStream in = fileManager.open(path)) {
            Codec<T> codec = Configs.get(typeName);

            JsonElement jsonElement = new JsonParser().parse(new InputStreamReader(in));
            DataResult<T> result = codec.parse(JsonOps.INSTANCE, jsonElement);

            return result.getOrThrow(false, (msg) -> {throw new IllegalArgumentException("Config parsing error: " + msg);});
        } catch (JsonParseException e) {
            throw new RuntimeException("Malformed JSON input:", e);
        } catch (Exception e) {
            throw new RuntimeException("Error loading config:", e);
        }
    }
}

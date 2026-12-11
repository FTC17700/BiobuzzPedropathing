package com.github.lordzintick.api.config;

import com.github.lordzintick.api.IFileManager;
import com.github.lordzintick.api.LuaScriptOpMode;
import com.github.lordzintick.api.lua.ILuaAPI;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.MalformedJsonException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import java.io.IOException;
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

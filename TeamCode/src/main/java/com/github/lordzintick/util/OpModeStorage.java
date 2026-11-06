package com.github.lordzintick.util;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import java.lang.annotation.Annotation;
import java.util.HashMap;
import java.util.Objects;

public class OpModeStorage {
    private static final HashMap<String, Object> properties = new HashMap<>();

    public static <T> T getProp(String key) {
        Object prop = properties.get(key);
        if (prop == null) return null;

        return (T) prop;
    }

    public static <T> T getProp(String key, T defaultVal) {
        Object prop = properties.get(key);
        if (prop == null) return defaultVal;

        return (T) prop;
    }

    public static <T> void setProp(String key, T value) {
        properties.put(key, value);
    }

    public static String keyOf(Class<?> clazz, String path) {
        Annotation[] annotations = clazz.getAnnotations();
        String group = "";

        for (Annotation annot : annotations) {
            if (annot instanceof TeleOp) {
                group = ((TeleOp) annot).group();
                break;
            } else if (annot instanceof Autonomous) {
                group = ((Autonomous) annot).group();
                break;
            }
        }

        return (Objects.equals(group, "") ? "" : group + ".") + path;
    }
}

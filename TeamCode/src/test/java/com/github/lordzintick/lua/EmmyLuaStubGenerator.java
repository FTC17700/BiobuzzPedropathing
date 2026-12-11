package com.github.lordzintick.lua;

import com.github.lordzintick.scripting.LuaScriptRegistrar;
import com.github.lordzintick.scripting.lua.ILuaObject;

import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class EmmyLuaStubGenerator {
    private static final Set<String> DEFAULT_GLOBALS = new HashSet<>(Arrays.asList(
            "_G", "_VERSION", "assert", "collectgarbage", "dofile", "error",
            "getmetatable", "ipairs", "load", "loadfile", "next", "pairs",
            "pcall", "print", "rawequal", "rawget", "rawlen", "rawset",
            "require", "select", "setmetatable", "tonumber", "tostring",
            "type", "xpcall", "coroutine", "package", "string", "utf8",
            "table", "math", "io", "os", "debug", "bit32", "luajava"
    ));

    private static final Set<String> EXCLUDED_METHODS = new HashSet<>(Arrays.asList(
            "object", "construct"
    ));

    private static final Set<String> LUA_KEYWORDS = new HashSet<>(Arrays.asList(
            "and", "break", "do", "else", "elseif", "end", "false", "for",
            "function", "goto", "if", "in", "local", "nil", "not", "or",
            "repeat", "return", "then", "true", "until", "while"
    ));

    private static final Set<Class<?>> generatedClasses = new HashSet<>();

    public static void main(String[] args) throws IOException {
        File outputFile = new File(args.length > 0 ? args[0] : ".emmylua/luaj_globals.lua");
        File parentDir = outputFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        Globals globals = LuaScriptRegistrar.getSyntaxGlobals();

        StringBuilder classDefs = new StringBuilder();
        StringBuilder globalDefs = new StringBuilder();

        dumpTable(globals, "", globalDefs, classDefs, new HashSet<>(), true);

        String fullOutput = "---@meta\n-- Auto-generated LuaJ globals for EmmyLua2\n\n"
                + classDefs + "\n" + globalDefs;

        try (Writer writer = new OutputStreamWriter(new FileOutputStream(outputFile), StandardCharsets.UTF_8)) {
            writer.write(fullOutput);
        }
        System.out.println("Generated EmmyLua2 stubs at: " + outputFile.getAbsolutePath());
    }

    private static void dumpTable(LuaTable table, String prefix, StringBuilder globalSb,
                                  StringBuilder classSb, Set<LuaValue> visited, boolean isRoot) {
        if (!visited.add(table)) return;

        LuaValue k = LuaValue.NIL;
        while (true) {
            Varargs n = table.next(k);
            if ((k = n.arg1()).isnil()) break;
            if (!k.isstring()) continue;

            String name = k.tojstring();
            if (isRoot && DEFAULT_GLOBALS.contains(name)) continue;

            LuaValue v = n.arg(2);
            String fullName = prefix.isEmpty() ? name : prefix + "." + name;

            if (v.istable()) {
                globalSb.append(fullName).append(" = {}\n");
                dumpTable(v.checktable(), fullName, globalSb, classSb, visited, false);
            } else if (v.isuserdata()) {
                Object javaObj = v.touserdata();
                if (javaObj != null) {
                    boolean isStaticClassBinding = (javaObj instanceof Class<?>);
                    Class<?> clazz = isStaticClassBinding ? (Class<?>) javaObj : javaObj.getClass();

                    generateJavaClassStub(clazz, isStaticClassBinding, classSb);
                    globalSb.append("---@type ").append(clazz.getName()).append("\n")
                            .append(fullName).append(" = nil\n");
                }
            } else if (v.isfunction()) {
                globalSb.append("function ").append(fullName).append("(...) end\n");
            } else if (v.isnumber()) {
                globalSb.append(fullName).append(" = 0\n");
            } else if (v.isstring()) {
                globalSb.append(fullName).append(" = \"\"\n");
            } else if (v.isboolean()) {
                globalSb.append(fullName).append(" = false\n");
            } else {
                globalSb.append("---@type any\n").append(fullName).append(" = nil\n");
            }
        }
    }

    private static void generateJavaClassStub(Class<?> clazz, boolean staticOnly, StringBuilder sb) {
        if (!generatedClasses.add(clazz)) return;

        StringBuilder currentClassSb = new StringBuilder();
        List<Class<?>> nestedLuaObjects = new ArrayList<>();

        String className = clazz.getName();
        String safeVarName = "_" + clazz.getName().replace('.', '_').replace('$', '_');

        currentClassSb.append("---@class ").append(className).append("\n");
        currentClassSb.append("---@alias ").append(clazz.getSimpleName()).append(" ").append(className).append("\n");

        for (Field field : clazz.getFields()) {
            int mods = field.getModifiers();
            if (!Modifier.isPublic(mods)) continue;
            if (staticOnly && !Modifier.isStatic(mods)) continue;

            String luaType = mapGenericTypeToLua(field.getGenericType(), nestedLuaObjects);
            currentClassSb.append("---@field ").append(field.getName()).append(" ")
                    .append(luaType).append("\n");
        }
        currentClassSb.append("local ").append(safeVarName).append(" = {}\n");

        Set<String> seenMethods = new HashSet<>();
        for (Method method : clazz.getMethods()) {
            if (method.getDeclaringClass() == Object.class) continue;
            int mods = method.getModifiers();
            if (!Modifier.isPublic(mods)) continue;

            boolean isStatic = Modifier.isStatic(mods);
            if (staticOnly && !isStatic) continue;
            if (EXCLUDED_METHODS.contains(method.getName())) continue;
            if (!seenMethods.add(method.getName())) continue;

            Parameter[] parameters = method.getParameters();
            List<String> paramNames = new ArrayList<>();
            for (int i = 0; i < parameters.length; i++) {
                Parameter param = parameters[i];
                String pName = param.isNamePresent() ? sanitizeLuaIdentifier(param.getName()) : ("arg" + (i + 1));
                paramNames.add(pName);

                String luaParamType = mapGenericTypeToLua(param.getParameterizedType(), nestedLuaObjects);
                currentClassSb.append("---@param ").append(pName).append(" ")
                        .append(luaParamType).append("\n");
            }

            Type genericRetType = method.getGenericReturnType();
            if (genericRetType != void.class) {
                String luaRetType = mapGenericTypeToLua(genericRetType, nestedLuaObjects);
                currentClassSb.append("---@return ").append(luaRetType).append("\n");
            }

            StringBuilder joinedParams = new StringBuilder();
            for (int i = 0; i < paramNames.size(); i++) {
                if (i > 0) joinedParams.append(", ");
                joinedParams.append(paramNames.get(i));
            }

            String separator = isStatic ? "." : ":";
            currentClassSb.append("function ").append(safeVarName).append(separator)
                    .append(method.getName()).append("(")
                    .append(joinedParams).append(") end\n");
        }
        currentClassSb.append("\n");

        sb.append(currentClassSb);

        for (Class<?> nested : nestedLuaObjects) {
            generateJavaClassStub(nested, false, sb);
        }
    }

    private static String mapGenericTypeToLua(Type type, List<Class<?>> nestedLuaObjects) {
        if (type instanceof ParameterizedType) {
            ParameterizedType pType = (ParameterizedType) type;
            Type rawType = pType.getRawType();

            if (rawType instanceof Class<?>) {
                Class<?> rawClass = (Class<?>) rawType;
                Type[] typeArgs = pType.getActualTypeArguments();

                if (Map.class.isAssignableFrom(rawClass) && typeArgs.length == 2) {
                    String keyType = mapGenericTypeToLua(typeArgs[0], nestedLuaObjects);
                    String valType = mapGenericTypeToLua(typeArgs[1], nestedLuaObjects);
                    return "table<" + keyType + ", " + valType + ">";
                }

                if (Collection.class.isAssignableFrom(rawClass) && typeArgs.length == 1) {
                    String elemType = mapGenericTypeToLua(typeArgs[0], nestedLuaObjects);
                    return elemType.equals("any") ? "table" : (elemType + "[]");
                }

                return mapRawClassToLua(rawClass, nestedLuaObjects);
            }
        } else if (type instanceof TypeVariable<?>) {
            Type[] bounds = ((TypeVariable<?>) type).getBounds();
            if (bounds.length > 0 && bounds[0] != Object.class) {
                return mapGenericTypeToLua(bounds[0], nestedLuaObjects);
            }
        } else if (type instanceof WildcardType) {
            Type[] upperBounds = ((WildcardType) type).getUpperBounds();
            if (upperBounds.length > 0 && upperBounds[0] != Object.class) {
                return mapGenericTypeToLua(upperBounds[0], nestedLuaObjects);
            }
        } else if (type instanceof Class<?>) {
            return mapRawClassToLua((Class<?>) type, nestedLuaObjects);
        }
        return "any";
    }

    private static String mapRawClassToLua(Class<?> type, List<Class<?>> nestedLuaObjects) {
        if (type == boolean.class || type == Boolean.class) return "boolean";
        if (type == String.class || type == CharSequence.class) return "string";
        if (type.isPrimitive() || Number.class.isAssignableFrom(type)) return "number";
        if (Map.class.isAssignableFrom(type) || Collection.class.isAssignableFrom(type)) return "table";
        if (type.isArray()) {
            String component = mapRawClassToLua(type.getComponentType(), nestedLuaObjects);
            return component.equals("any") ? "table" : (component + "[]");
        }
        if (ILuaObject.class.isAssignableFrom(type)) {
            nestedLuaObjects.add(type);
            return type.getName();
        }
        return "any";
    }

    private static String sanitizeLuaIdentifier(String name) {
        return LUA_KEYWORDS.contains(name) ? (name + "_") : name;
    }
}
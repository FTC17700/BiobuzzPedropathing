package com.github.lordzintick.scripting.config;

public abstract class WrapperConfig<T> implements IConfig<WrapperConfig<T>> {
    public abstract T construct();
}

package com.github.lordzintick.api.config;

public abstract class WrapperConfig<T> implements IConfig<WrapperConfig<T>> {
    public abstract T construct();
}

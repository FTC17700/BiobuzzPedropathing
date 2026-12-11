package com.github.lordzintick.scripting;

import java.util.function.Supplier;

public class CachedHolder<T> {
    private T value;

    public CachedHolder() {}
    public CachedHolder(T initialValue) {this.value = initialValue;}

    public T getOrCompute(Supplier<T> computer) {
        if (this.value == null) this.value = computer.get();
        return this.value;
    }
}

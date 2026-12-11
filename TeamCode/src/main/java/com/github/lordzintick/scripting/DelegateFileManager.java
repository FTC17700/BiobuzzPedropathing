package com.github.lordzintick.scripting;

import java.io.File;
import java.io.InputStream;

public class DelegateFileManager implements IFileManager {
    private final IFileManager main;
    private final IFileManager fallback;

    public DelegateFileManager(IFileManager main, IFileManager fallback) {
        this.main = main;
        this.fallback = fallback;
    }

    @Override
    public File getFileHandle(String path) {
        return main.exists(path) ? main.getFileHandle(path) : fallback.getFileHandle(path);
    }

    @Override
    public String readFile(String path) {
        return main.exists(path) ? main.readFile(path) : fallback.readFile(path);
    }

    @Override
    public String readFile(File file) {
        return file.exists() ? main.readFile(file) : fallback.readFile(file);
    }

    @Override
    public InputStream open(String path) throws Exception {
        return main.exists(path) ? main.open(path) : fallback.open(path);
    }

    @Override
    public String[] list(String path) throws Exception {
        return main.exists(path) ? main.list(path) : fallback.list(path);
    }

    @Override
    public boolean exists(String path) {
        return main.exists(path) || fallback.exists(path);
    }
}

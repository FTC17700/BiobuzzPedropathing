package com.github.lordzintick.api;

import android.content.Context;

import java.io.File;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;

public class AssetsFileManager implements IFileManager {
    private final Context context;

    public AssetsFileManager(Context context) {
        this.context = context;
    }

    @Override
    public File getFileHandle(String path) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String readFile(String path) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String readFile(File file) {
        throw new UnsupportedOperationException();
    }

    @Override
    public InputStream open(String path) throws Exception {
        return context.getAssets().open(path);
    }

    @Override
    public String[] list(String path) throws Exception {
        return context.getAssets().list(path);
    }

    @Override
    public boolean exists(String path) {
        try (InputStream test = open(path)) {
            test.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

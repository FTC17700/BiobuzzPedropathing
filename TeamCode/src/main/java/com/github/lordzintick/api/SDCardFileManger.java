package com.github.lordzintick.api;

import android.os.Environment;

import com.qualcomm.robotcore.util.ReadWriteFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;

public class SDCardFileManger implements IFileManager {
    @Override
    public File getFileHandle(String path) {
        return new File(Environment.getExternalStorageDirectory().getPath() + path);
    }

    @Override
    public String readFile(String path) {
        return readFile(getFileHandle(path));
    }

    @Override
    public String readFile(File file) {
        return ReadWriteFile.readFile(file);
    }

    @Override
    public InputStream open(String path) throws Exception {
        //noinspection IOStreamConstructor
        return new FileInputStream(getFileHandle(path));
    }

    @Override
    public String[] list(String path) throws Exception {
        return getFileHandle(path).list();
    }

    @Override
    public boolean exists(String path) {
        return getFileHandle(path).exists();
    }
}

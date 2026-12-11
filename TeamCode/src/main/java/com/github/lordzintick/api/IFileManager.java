package com.github.lordzintick.api;

import java.io.File;
import java.io.InputStream;
import java.util.List;

public interface IFileManager {
    File getFileHandle(String path);
    String readFile(String path);
    String readFile(File file);
    InputStream open(String path) throws Exception;
    String[] list(String path) throws Exception;
    boolean exists(String path);
}

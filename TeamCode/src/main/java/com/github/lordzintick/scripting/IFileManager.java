package com.github.lordzintick.scripting;

import java.io.File;
import java.io.InputStream;

public interface IFileManager {
    File getFileHandle(String path);
    String readFile(String path);
    String readFile(File file);
    InputStream open(String path) throws Exception;
    String[] list(String path) throws Exception;
    boolean exists(String path);
}

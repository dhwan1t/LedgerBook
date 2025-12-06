package com.udhaar.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;

/**
 * Utility class for file operations.
 */
public class FileUtils {

    private static final List<String> SUPPORTED_IMAGE_FORMATS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp");

    /**
     * Copy a file to a destination directory.
     */
    public static File copyFile(File source, File destDir) throws IOException {
        if (!source.exists()) {
            throw new IOException("Source file does not exist: " + source.getAbsolutePath());
        }

        if (!destDir.exists()) {
            destDir.mkdirs();
        }

        File destFile = new File(destDir, source.getName());
        Files.copy(source.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

        return destFile;
    }

    /**
     * Copy a file with a new name.
     */
    public static File copyFileWithName(File source, File destDir, String newName) throws IOException {
        if (!source.exists()) {
            throw new IOException("Source file does not exist: " + source.getAbsolutePath());
        }

        if (!destDir.exists()) {
            destDir.mkdirs();
        }

        File destFile = new File(destDir, newName);
        Files.copy(source.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

        return destFile;
    }

    /**
     * Create directory if it doesn't exist.
     */
    public static void ensureDirectoryExists(File directory) throws IOException {
        if (!directory.exists()) {
            if (!directory.mkdirs()) {
                throw new IOException("Failed to create directory: " + directory.getAbsolutePath());
            }
        }
    }

    /**
     * Validate if file is a supported image format.
     */
    public static boolean isValidImageFile(File file) {
        if (!file.exists() || !file.isFile()) {
            return false;
        }

        String fileName = file.getName().toLowerCase();
        return SUPPORTED_IMAGE_FORMATS.stream()
                .anyMatch(ext -> fileName.endsWith("." + ext));
    }

    /**
     * Get file extension.
     */
    public static String getFileExtension(File file) {
        String name = file.getName();
        int lastDot = name.lastIndexOf('.');
        if (lastDot > 0 && lastDot < name.length() - 1) {
            return name.substring(lastDot + 1).toLowerCase();
        }
        return "";
    }

    /**
     * Delete file safely.
     */
    public static boolean deleteFile(File file) {
        if (file != null && file.exists()) {
            return file.delete();
        }
        return false;
    }

    /**
     * Delete directory recursively.
     */
    public static boolean deleteDirectory(File directory) {
        if (directory == null || !directory.exists()) {
            return false;
        }

        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    deleteDirectory(file);
                } else {
                    file.delete();
                }
            }
        }

        return directory.delete();
    }
}

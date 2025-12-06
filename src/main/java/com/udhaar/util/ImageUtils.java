package com.udhaar.util;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * Utility class for image operations.
 */
public class ImageUtils {

    /**
     * Validate if file is a valid image.
     */
    public static boolean isValidImage(File imageFile) {
        if (!imageFile.exists() || !imageFile.isFile()) {
            return false;
        }

        try {
            BufferedImage image = ImageIO.read(imageFile);
            return image != null;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Get image dimensions.
     */
    public static int[] getImageDimensions(File imageFile) throws IOException {
        BufferedImage image = ImageIO.read(imageFile);
        if (image == null) {
            throw new IOException("Invalid image file");
        }
        return new int[] { image.getWidth(), image.getHeight() };
    }

    /**
     * Stub for future image resize functionality.
     * TODO: Implement image resizing for optimization
     */
    public static File resizeImage(File source, int maxWidth, int maxHeight) {
        // Stub implementation - returns original file
        // Real implementation would use Java 2D or external library
        return source;
    }

    /**
     * Stub for future image compression functionality.
     * TODO: Implement image compression for storage optimization
     */
    public static File compressImage(File source, float quality) {
        // Stub implementation - returns original file
        // Real implementation would compress JPEG with specified quality
        return source;
    }
}

package com.vsas.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;


public class AvatarUtils {

    private static final String AVATAR_DIR = "data/avatars";
    private static final long MAX_AVATAR_SIZE = 5 * 1024 * 1024; // 5MB
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif", "bmp");

    private AvatarUtils() {}


    public static void initAvatarDirectory() throws IOException {
        Path avatarPath = Paths.get(AVATAR_DIR);
        if (!Files.exists(avatarPath)) {
            Files.createDirectories(avatarPath);
        }
    }


    public static String uploadAvatar(String userId, String sourceImagePath) throws IOException {
        // 验证源文件
        Path sourcePath = Paths.get(sourceImagePath);
        if (!Files.exists(sourcePath)) {
            throw new IllegalArgumentException("Source image file does not exist: " + sourceImagePath);
        }

        // 检查文件大小
        long fileSize = Files.size(sourcePath);
        if (fileSize > MAX_AVATAR_SIZE) {
            throw new IllegalArgumentException(
                    String.format("Image file is too large: %.2f MB (max: 5 MB)",
                            fileSize / (1024.0 * 1024.0)));
        }

        // 验证文件扩展名
        String fileName = sourcePath.getFileName().toString();
        String extension = getFileExtension(fileName).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "Unsupported image format: " + extension +
                            ". Allowed formats: " + ALLOWED_EXTENSIONS);
        }

        // 初始化头像目录
        initAvatarDirectory();

        // 生成目标文件名: userId.extension
        String targetFileName = sanitizeUserId(userId) + "." + extension;
        Path targetPath = Paths.get(AVATAR_DIR, targetFileName);

        // 复制文件 (覆盖已存在的头像)
        Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);

        return targetPath.toString();
    }


    public static String getAvatarInfo(String avatarPath) {
        if (avatarPath == null || avatarPath.isBlank()) {
            return "No avatar set.";
        }

        Path path = Paths.get(avatarPath);
        if (!Files.exists(path)) {
            return "Avatar file not found: " + avatarPath;
        }

        StringBuilder info = new StringBuilder();
        info.append("=== Avatar Information ===\n");
        info.append("Path: ").append(avatarPath).append("\n");

        try {
            // 文件大小
            long size = Files.size(path);
            info.append("Size: ").append(formatFileSize(size)).append("\n");

            // 图片尺寸
            try {
                BufferedImage image = ImageIO.read(path.toFile());
                if (image != null) {
                    info.append("Dimensions: ").append(image.getWidth())
                            .append(" x ").append(image.getHeight()).append(" pixels\n");
                }
            } catch (Exception e) {
                info.append("Dimensions: Unable to read\n");
            }

            // 文件类型
            String contentType = Files.probeContentType(path);
            if (contentType != null) {
                info.append("Format: ").append(contentType).append("\n");
            }

        } catch (IOException e) {
            info.append("Error reading file info: ").append(e.getMessage()).append("\n");
        }

        return info.toString();
    }


    public static String generateAsciiArt(String avatarPath, int width, int height) {
        if (avatarPath == null || avatarPath.isBlank()) {
            return "No avatar to preview.";
        }

        Path path = Paths.get(avatarPath);
        if (!Files.exists(path)) {
            return "Avatar file not found.";
        }

        try {
            BufferedImage image = ImageIO.read(path.toFile());
            if (image == null) {
                return "Unable to read image file.";
            }

            return convertImageToAscii(image, width, height);

        } catch (IOException e) {
            return "Error generating ASCII art: " + e.getMessage();
        }
    }


    private static String convertImageToAscii(BufferedImage image, int width, int height) {
        // ASCII 字符集 (从暗到亮)
        final String ASCII_CHARS = " .:-=+*#%@";

        StringBuilder ascii = new StringBuilder();

        // 计算缩放比例
        int imgWidth = image.getWidth();
        int imgHeight = image.getHeight();
        double scaleX = (double) imgWidth / width;
        double scaleY = (double) imgHeight / height;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // 获取对应位置的像素
                int imgX = (int) (x * scaleX);
                int imgY = (int) (y * scaleY);

                // 确保不越界
                if (imgX >= imgWidth) imgX = imgWidth - 1;
                if (imgY >= imgHeight) imgY = imgHeight - 1;

                // 获取像素的 RGB 值
                int rgb = image.getRGB(imgX, imgY);
                int red = (rgb >> 16) & 0xFF;
                int green = (rgb >> 8) & 0xFF;
                int blue = rgb & 0xFF;

                // 计算亮度 (0-255)
                int brightness = (red + green + blue) / 3;

                // 映射到 ASCII 字符
                int charIndex = brightness * (ASCII_CHARS.length() - 1) / 255;
                ascii.append(ASCII_CHARS.charAt(charIndex));
                ascii.append(ASCII_CHARS.charAt(charIndex)); // 加倍字符,因为字符高度大于宽度
            }
            ascii.append('\n');
        }

        return ascii.toString();
    }


    public static boolean deleteAvatar(String avatarPath) {
        if (avatarPath == null || avatarPath.isBlank()) {
            return false;
        }

        try {
            Path path = Paths.get(avatarPath);
            return Files.deleteIfExists(path);
        } catch (IOException e) {
            return false;
        }
    }


    public static boolean isValidImage(String filePath) {
        try {
            Path path = Paths.get(filePath);
            if (!Files.exists(path)) {
                return false;
            }

            BufferedImage image = ImageIO.read(path.toFile());
            return image != null;

        } catch (IOException e) {
            return false;
        }
    }


    private static String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0 && lastDot < fileName.length() - 1) {
            return fileName.substring(lastDot + 1);
        }
        return "";
    }


    private static String sanitizeUserId(String userId) {
        return userId.replaceAll("[^a-zA-Z0-9_-]", "_");
    }


    private static String formatFileSize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        } else {
            return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
        }
    }
}
package com.vsas.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.io.TempDir;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.imageio.ImageIO;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AvatarUtils的测试类
 * 用来测试头像上传、验证、删除等功能
 */
class AvatarUtilsTest {

    @TempDir
    Path tempDir;

    // 测试头像目录初始化
    @Test
    void testInitAvatarDirectory() throws IOException {
        // 执行初始化 - 看看能不能成功创建目录
        assertDoesNotThrow(() -> AvatarUtils.initAvatarDirectory());
        
        // 验证目录已创建 - 检查data/avatars目录存在
        Path avatarDir = Paths.get("data/avatars");
        assertTrue(Files.exists(avatarDir), "头像目录应该被创建");
        assertTrue(Files.isDirectory(avatarDir), "应该是一个目录");
    }

    // 测试上传有效的头像图片
    @Test
    void testUploadAvatarWithValidImage() throws IOException {
        // 创建一个测试用的图片文件
        Path testImage = tempDir.resolve("test-avatar.png");
        createTestImage(testImage, "png");

        // 执行上传 - 把测试图片作为用户头像上传
        String result = AvatarUtils.uploadAvatar("testuser123", testImage.toString());

        // 验证结果 - 确保上传成功且文件存在
        assertNotNull(result, "上传应该返回文件路径");
        assertTrue(Files.exists(Paths.get(result)), "上传的文件应该存在");
        assertTrue(result.contains("testuser123"), "文件名应该包含用户ID");
    }

    // 测试上传不存在的文件 - 应该抛出异常
    @Test
    void testUploadAvatarWithNonExistentFile() {
        String nonExistentPath = tempDir.resolve("non-existent.png").toString();

        // 验证会抛出异常 - 因为文件不存在
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            AvatarUtils.uploadAvatar("testuser", nonExistentPath);
        });

        assertTrue(exception.getMessage().contains("does not exist"), 
                   "错误信息应该说明文件不存在");
    }

    // 测试上传超大文件 - 应该拒绝
    @Test
    void testUploadAvatarWithTooLargeFile() throws IOException {
        // 创建一个超过5MB的大文件
        Path largeFile = tempDir.resolve("large-avatar.png");
        byte[] data = new byte[6 * 1024 * 1024]; // 6MB - 超过限制
        Files.write(largeFile, data);

        // 验证会抛出异常 - 因为文件太大了
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            AvatarUtils.uploadAvatar("testuser", largeFile.toString());
        });

        assertTrue(exception.getMessage().contains("too large"), 
                   "错误信息应该说明文件太大");
    }

    // 测试上传不支持的文件格式 - 应该拒绝
    @Test
    void testUploadAvatarWithUnsupportedFormat() throws IOException {
        // 创建一个.txt文件假装是图片
        Path txtFile = tempDir.resolve("avatar.txt");
        Files.writeString(txtFile, "This is not an image");

        // 验证会抛出异常 - 因为格式不支持
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            AvatarUtils.uploadAvatar("testuser", txtFile.toString());
        });

        assertTrue(exception.getMessage().contains("Unsupported image format"), 
                   "错误信息应该说明格式不支持");
    }

    // 测试获取头像信息 - 正常情况
    @Test
    void testGetAvatarInfoWithValidAvatar() throws IOException {
        // 创建测试图片
        Path testImage = tempDir.resolve("avatar-info.jpg");
        createTestImage(testImage, "jpg");

        // 获取头像信息
        String info = AvatarUtils.getAvatarInfo(testImage.toString());

        // 验证返回的信息包含关键内容
        assertNotNull(info);
        assertTrue(info.contains("Avatar Information"), "应该包含标题");
        assertTrue(info.contains("Path:"), "应该包含路径信息");
        assertTrue(info.contains("Size:"), "应该包含大小信息");
    }

    // 测试获取不存在的头像信息
    @Test
    void testGetAvatarInfoWithNonExistentFile() {
        String nonExistent = tempDir.resolve("non-existent.png").toString();
        
        String info = AvatarUtils.getAvatarInfo(nonExistent);
        
        // 应该返回文件未找到的消息
        assertTrue(info.contains("not found"), "应该提示文件未找到");
    }

    // 测试空路径的头像信息
    @Test
    void testGetAvatarInfoWithNullPath() {
        String info = AvatarUtils.getAvatarInfo(null);
        assertTrue(info.contains("No avatar set"), "空路径应该返回未设置提示");
    }

    // 测试空字符串的头像信息
    @Test
    void testGetAvatarInfoWithBlankPath() {
        String info = AvatarUtils.getAvatarInfo("  ");
        assertTrue(info.contains("No avatar set"), "空白路径应该返回未设置提示");
    }

    // 测试生成ASCII艺术预览
    @Test
    void testGenerateAsciiArt() throws IOException {
        // 创建一个小图片用于测试
        Path testImage = tempDir.resolve("ascii-test.png");
        createTestImage(testImage, "png");

        // 生成ASCII艺术 - 宽度10，高度5
        String ascii = AvatarUtils.generateAsciiArt(testImage.toString(), 10, 5);

        // 验证生成的ASCII艺术
        assertNotNull(ascii, "应该生成ASCII艺术");
        assertTrue(ascii.length() > 0, "ASCII艺术不应该为空");
        assertTrue(ascii.contains("\n"), "应该包含换行符（多行）");
    }

    // 测试生成ASCII艺术 - 文件不存在
    @Test
    void testGenerateAsciiArtWithNonExistentFile() {
        String nonExistent = tempDir.resolve("non-existent.png").toString();
        
        String result = AvatarUtils.generateAsciiArt(nonExistent, 10, 5);
        
        assertTrue(result.contains("not found"), "应该提示文件未找到");
    }

    // 测试生成ASCII艺术 - 空路径
    @Test
    void testGenerateAsciiArtWithNullPath() {
        String result = AvatarUtils.generateAsciiArt(null, 10, 5);
        assertTrue(result.contains("No avatar"), "空路径应该返回提示");
    }

    // 测试删除头像
    @Test
    void testDeleteAvatarSuccess() throws IOException {
        // 创建一个测试文件
        Path testFile = tempDir.resolve("delete-test.png");
        Files.createFile(testFile);

        // 验证文件存在
        assertTrue(Files.exists(testFile));

        // 删除文件
        boolean result = AvatarUtils.deleteAvatar(testFile.toString());

        // 验证删除成功
        assertTrue(result, "删除应该成功");
        assertFalse(Files.exists(testFile), "文件应该被删除");
    }

    // 测试删除不存在的头像
    @Test
    void testDeleteAvatarNonExistent() {
        String nonExistent = tempDir.resolve("non-existent.png").toString();
        
        boolean result = AvatarUtils.deleteAvatar(nonExistent);
        
        // 删除不存在的文件应该返回false
        assertFalse(result, "删除不存在的文件应该返回false");
    }

    // 测试删除空路径
    @Test
    void testDeleteAvatarWithNullPath() {
        assertFalse(AvatarUtils.deleteAvatar(null), "空路径应该返回false");
    }

    // 测试删除空字符串路径
    @Test
    void testDeleteAvatarWithBlankPath() {
        assertFalse(AvatarUtils.deleteAvatar("  "), "空白路径应该返回false");
    }

    // 测试验证有效图片
    @Test
    void testIsValidImageWithValidImage() throws IOException {
        // 创建有效图片
        Path testImage = tempDir.resolve("valid.png");
        createTestImage(testImage, "png");

        // 验证应该返回true
        assertTrue(AvatarUtils.isValidImage(testImage.toString()), 
                   "有效图片应该返回true");
    }

    // 测试验证无效图片（文本文件）
    @Test
    void testIsValidImageWithInvalidImage() throws IOException {
        // 创建一个文本文件假装是图片
        Path txtFile = tempDir.resolve("invalid.png");
        Files.writeString(txtFile, "Not an image");

        // 验证应该返回false - 因为不是真正的图片
        assertFalse(AvatarUtils.isValidImage(txtFile.toString()), 
                    "无效图片应该返回false");
    }

    // 测试验证不存在的图片
    @Test
    void testIsValidImageWithNonExistentFile() {
        String nonExistent = tempDir.resolve("non-existent.png").toString();
        
        assertFalse(AvatarUtils.isValidImage(nonExistent), 
                    "不存在的文件应该返回false");
    }

    // 测试支持的多种图片格式
    @Test
    void testUploadAvatarWithDifferentFormats() throws IOException {
        // 测试JPG格式
        Path jpgImage = tempDir.resolve("test.jpg");
        createTestImage(jpgImage, "jpg");
        assertDoesNotThrow(() -> AvatarUtils.uploadAvatar("user1", jpgImage.toString()));

        // 测试JPEG格式
        Path jpegImage = tempDir.resolve("test.jpeg");
        createTestImage(jpegImage, "jpeg");
        assertDoesNotThrow(() -> AvatarUtils.uploadAvatar("user2", jpegImage.toString()));

        // 测试PNG格式
        Path pngImage = tempDir.resolve("test.png");
        createTestImage(pngImage, "png");
        assertDoesNotThrow(() -> AvatarUtils.uploadAvatar("user3", pngImage.toString()));

        // 测试GIF格式
        Path gifImage = tempDir.resolve("test.gif");
        createTestImage(gifImage, "gif");
        assertDoesNotThrow(() -> AvatarUtils.uploadAvatar("user4", gifImage.toString()));
    }

    // 测试用户ID净化功能（包含特殊字符的用户ID）
    @Test
    void testUploadAvatarWithSpecialCharactersInUserId() throws IOException {
        // 创建测试图片
        Path testImage = tempDir.resolve("test.png");
        createTestImage(testImage, "png");

        // 使用包含特殊字符的用户ID - 应该被净化
        String result = AvatarUtils.uploadAvatar("user@#$%123", testImage.toString());

        // 验证特殊字符被替换
        assertTrue(result.contains("user"), "应该包含用户名部分");
        assertFalse(result.contains("@"), "不应该包含@符号");
        assertFalse(result.contains("#"), "不应该包含#符号");
    }

    // 辅助方法：创建测试图片
    private void createTestImage(Path path, String format) throws IOException {
        // 创建一个简单的彩色图片（10x10像素）
        BufferedImage image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        
        // 填充一些颜色让它看起来像真实图片
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 10; x++) {
                // 设置不同的颜色
                int rgb = (x * 25) << 16 | (y * 25) << 8 | 128;
                image.setRGB(x, y, rgb);
            }
        }
        
        // 保存图片文件
        ImageIO.write(image, format, path.toFile());
    }

    // 清理测试后的头像目录
    @AfterEach
    void cleanup() throws IOException {
        // 清理测试创建的头像文件
        Path avatarDir = Paths.get("data/avatars");
        if (Files.exists(avatarDir)) {
            Files.list(avatarDir)
                .filter(path -> path.getFileName().toString().startsWith("user") ||
                               path.getFileName().toString().startsWith("testuser"))
                .forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException e) {
                        // 静默失败，不影响其他测试
                    }
                });
        }
    }
}


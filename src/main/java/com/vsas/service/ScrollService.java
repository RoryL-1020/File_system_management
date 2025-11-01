package com.vsas.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.nio.file.StandardCopyOption;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.vsas.model.Scroll;
import com.vsas.repository.ScrollRepository;

// Scroll业务逻辑层 - 处理所有跟scroll相关的操作
public class ScrollService {
    private static final Logger logger = LoggerFactory.getLogger(ScrollService.class);
    private final ScrollRepository scrollRepository;  // 数据访问层，负责存取数据
    private static final String BASE_DIR = "data/scrolls";  // scrolls文件存储的根目录
    private static final long MAX_BYTES = 10L * 1024 * 1024;  // 最大10MB，防止上传太大的文件

    // 构造函数 - 依赖注入repository，方便测试时mock
    public ScrollService(ScrollRepository scrollRepository) {
        this.scrollRepository = scrollRepository;
    }

    /**
     * 确保用户有自己的目录来存scroll
     * 每个用户的scrolls都放在单独的文件夹里，避免混乱
     */
    private static Path ensureUserDir(String uploaderId) throws IOException{
        Path dir = Path.of(BASE_DIR, sanitize(uploaderId));
        Files.createDirectories(dir);  // 如果目录不存在就创建
        return dir;
    }

    /**
     * 净化字符串 - 把特殊字符替换成下划线
     * 防止用户输入奇怪的字符导致文件系统问题
     */
    private  static String sanitize(String s) {
        return s.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    /**
     * 生成安全的文件名
     * 在原文件名基础上加UUID，这样就不会覆盖同名文件了
     */
    private static String safeFilename(String originalPath) {
        String name = Paths.get(originalPath).getFileName().toString();
        name = sanitize(name);  // 先净化文件名
        if (name.isBlank()) name = "file";  // 如果净化后是空的，给个默认名
        int dot = name.lastIndexOf('.');
        String base = (dot > 0) ? name.substring(0, dot) : name;  // 文件名部分
        String ext = (dot > 0) ? name.substring(dot) : "";  // 扩展名部分
        return base + "-" + UUID.randomUUID() + ext;  // 拼接成唯一的文件名
    }

    /**
     * 复制文件但限制大小
     * 边复制边检查，超过限制就停止，防止恶意上传超大文件
     */
    private static long copyWithLimit(InputStream in, Path dest, long maxBytes) throws IOException {
        Files.createDirectories(dest.getParent());  // 确保目标目录存在
        try (OutputStream out = Files.newOutputStream(dest, StandardOpenOption.CREATE_NEW)) {
            byte[] buf = new byte[8192];  // 8KB缓冲区，一次读写8KB
            long total = 0;  // 记录已复制的字节数
            int n;
            while ((n = in.read(buf)) != -1) {  // 一直读到文件末尾
                total += n;
                if (total > maxBytes) {  // 超过限制了，不能继续
                    throw new IOException("File is too large (> " + maxBytes + "bytes)");
                }
                out.write(buf, 0, n);  // 写入目标文件
            }
            return total;  // 返回实际复制的字节数
        }
    }

    /**
     * 上传scroll的核心功能
     * 步骤：验证输入 -> 复制文件 -> 创建Scroll对象 -> 保存到数据库
     */
    public Scroll uploadScroll(String scrollName, String uploaderId, String filePath, long ignoredFileSize) {
        logger.info("Upload scroll called for user: {}", uploaderId);
        // 先验证所有必填参数 - 防御性编程
        if (scrollName == null || scrollName.isBlank()) throw new IllegalArgumentException("Scroll name cannot be empty");
        if (uploaderId == null || uploaderId.isBlank()) throw new IllegalArgumentException("Uploader ID cannot be empty");
        if (filePath == null || filePath.isBlank()) throw new IllegalArgumentException("File path cannot be empty");

        Path source = Path.of(filePath);
        if (!Files.exists(source) || !Files.isReadable(source)) {
            throw new IllegalArgumentException("File does not exist or is not readable: " + filePath);
        }

        try (InputStream in = Files.newInputStream(source)) {
            Path userDir = ensureUserDir(uploaderId);
            String storedName = safeFilename(filePath); // 原名 + UUID，防覆盖
            Path dest = userDir.resolve(storedName);

            long size = copyWithLimit(in, dest, MAX_BYTES); // 真正拷贝文件并限制体积

            String scrollId = UUID.randomUUID().toString();
            Scroll scroll = new Scroll(scrollId, scrollName, uploaderId, dest.toString());
            scroll.setFileSize(size);

            try {
                String mime = Files.probeContentType(dest);
                if (mime != null) {
                    scroll.setMimeType(mime);
                }
            } catch (IOException ignore) {}
            scroll.setUploadedAt(LocalDateTime.now());

            return scrollRepository.save(scroll);
        } catch (IOException e) {
            logger.error("Upload failed", e);
            throw new IllegalStateException("Upload failed: " + e.getMessage(), e);
        }
    }


    // 显示所有可见的 scroll
    public List<Scroll> viewAllScrolls() {
        logger.info("Viewing all scrolls...");
        return scrollRepository.findAll();
    }


    // 获取所有scrolls - Rory会用这个来显示列表
    public List<Scroll> getAllScrolls() {
        logger.info("Get all scrolls called");
        return scrollRepository.findAll();
    }

    // 根据ID查找scroll - 用于显示详情
    public Optional<Scroll> getScrollById(String scrollId) {
        logger.info("Get scroll by ID called: {}", scrollId);
        return scrollRepository.findById(scrollId);
    }

    // 获取某个用户上传的所有scrolls - 用于"My Scrolls"页面
    public List<Scroll> getScrollsByUploader(String uploaderId) {
        logger.info("Get scrolls by uploader: {}", uploaderId);
        return scrollRepository.findByUploaderId(uploaderId);
    }

    // ==================== 我的部分 - Kaffa ====================
    // US-006: 编辑scroll功能
    // 重点：只能编辑自己的scroll！不能改别人的
    public Scroll updateScroll(String scrollId, String newScrollName, String currentUserId) {
        logger.info("Update scroll called: {} by user: {}", scrollId, currentUserId);

        // 先检查参数 - 这些都不能为空
        if (scrollId == null || scrollId.isBlank()) {
            throw new IllegalArgumentException("Scroll ID cannot be empty");
        }
        if (newScrollName == null || newScrollName.isBlank()) {
            throw new IllegalArgumentException("Scroll name cannot be empty");
        }
        if (currentUserId == null || currentUserId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }

        // 先找到这个scroll - 如果找不到就抛异常
        Scroll scroll = scrollRepository.findById(scrollId)
                .orElseThrow(() -> new IllegalArgumentException("Scroll not found with ID: " + scrollId));

        // 重要！检查权限 - 只有owner才能编辑
        // 这个是防止用户A编辑用户B的scroll
        if (!scroll.getUploaderId().equals(currentUserId)) {
            logger.warn("User {} attempted to edit scroll {} owned by {}",
                    currentUserId, scrollId, scroll.getUploaderId());
            throw new IllegalStateException("You can only edit your own scrolls");
        }

        // 更新名称和修改时间
        scroll.setScrollName(newScrollName);
        scroll.setLastModified(LocalDateTime.now());  // 记录修改时间

        // 保存更新
        Scroll updated = scrollRepository.save(scroll);
        logger.info("Scroll {} updated successfully by user {}", scrollId, currentUserId);
        return updated;
    }

    // 这个是更新scroll的重载版本 - 可以同时更新名称和文件
    // 暂时用不到，但以后可能有用（比如重新上传文件）
    public Scroll updateScroll(String scrollId, String newScrollName, String newFilePath,
                               long newFileSize, String currentUserId) {
        logger.info("Update scroll with file called: {} by user: {}", scrollId, currentUserId);

        // 先调用上面的方法更新名称（会自动检查权限）
        Scroll scroll = updateScroll(scrollId, newScrollName, currentUserId);

        // 如果有新文件路径，就更新文件相关的字段
        if (newFilePath != null && !newFilePath.isBlank()) {
            scroll.setFilePath(newFilePath);
            scroll.setFileSize(newFileSize);
            scroll.incrementUploadCount();  // 上传次数+1
        }

        Scroll updated = scrollRepository.save(scroll);
        logger.info("Scroll {} file updated successfully", scrollId);
        return updated;
    }

    // US-007: 删除scroll功能
    // 注意：删除操作不可逆！所以UI要有确认提示
    public void deleteScroll(String scrollId, String currentUserId) {
        logger.info("Delete scroll called: {} by user: {}", scrollId, currentUserId);

        // 参数检查
        if (scrollId == null || scrollId.isBlank()) {
            throw new IllegalArgumentException("Scroll ID cannot be empty");
        }
        if (currentUserId == null || currentUserId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }

        // 找到scroll - 找不到就报错
        Scroll scroll = scrollRepository.findById(scrollId)
                .orElseThrow(() -> new IllegalArgumentException("Scroll not found with ID: " + scrollId));

        // 重要！权限检查 - 只能删除自己的scroll
        // 和编辑一样，要防止用户删除别人的东西
        if (!scroll.getUploaderId().equals(currentUserId)) {
            logger.warn("User {} attempted to delete scroll {} owned by {}",
                    currentUserId, scrollId, scroll.getUploaderId());
            throw new IllegalStateException("You can only delete your own scrolls");
        }

        // 执行删除
        boolean deleted = scrollRepository.deleteById(scrollId);
        if (deleted) {
            logger.info("Scroll {} deleted successfully by user {}", scrollId, currentUserId);
        } else {
            // 理论上不应该走到这里，因为上面已经check过了
            logger.error("Failed to delete scroll {}", scrollId);
            throw new IllegalStateException("Failed to delete scroll");
        }
    }

    // ==================== US-009: Download Scroll - Leon ====================

    /**
     * Download scroll to specified target path
     * - Copy file from repository to user's specified location
     * - Increment download count
     * - Guest users should NOT be able to download (checked in ConsoleView)
     */
    public void downloadScroll(String scrollId, String userId, String targetPath) {
        logger.info("Download scroll called: {} by user: {} to: {}", scrollId, userId, targetPath);

        // 验证参数
        if (scrollId == null || scrollId.isBlank()) {
            throw new IllegalArgumentException("Scroll ID cannot be empty");
        }
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }
        if (targetPath == null || targetPath.isBlank()) {
            throw new IllegalArgumentException("Target path cannot be empty");
        }

        // 查找 scroll
        Scroll scroll = scrollRepository.findById(scrollId)
                .orElseThrow(() -> new IllegalArgumentException("Scroll not found with ID: " + scrollId));

        // 获取源文件路径
        Path sourcePath = Path.of(scroll.getFilePath());
        if (!Files.exists(sourcePath)) {
            throw new IllegalStateException("Source file does not exist: " + scroll.getFilePath());
        }

        try {
            // 创建目标路径
            Path targetFile = Path.of(targetPath);

            // 如果用户只输入了目录，自动添加文件名
            if (Files.isDirectory(targetFile)) {
                String fileName = sourcePath.getFileName().toString();
                targetFile = targetFile.resolve(fileName);
            }

            // 确保目标目录存在
            Files.createDirectories(targetFile.getParent());

            // 复制文件
            Files.copy(sourcePath, targetFile, StandardCopyOption.REPLACE_EXISTING);

            // 增加下载计数
            scroll.incrementDownloadCount();
            scrollRepository.save(scroll);

            logger.info("Scroll {} downloaded successfully to {}", scrollId, targetPath);

        } catch (IOException e) {
            logger.error("Download failed for scroll {}: {}", scrollId, e.getMessage());
            throw new IllegalStateException("Download failed: " + e.getMessage(), e);
        }
    }

    // ==================== US-011: Preview Scroll Metadata - Leon ====================

    /**
     * Get scroll metadata in formatted string
     * - Returns scroll information without reading file content
     * - Used for quick preview
     */
    public String getScrollMetadata(String scrollId) {
        logger.info("Get scroll metadata called: {}", scrollId);

        if (scrollId == null || scrollId.isBlank()) {
            throw new IllegalArgumentException("Scroll ID cannot be empty");
        }

        Scroll scroll = scrollRepository.findById(scrollId)
                .orElseThrow(() -> new IllegalArgumentException("Scroll not found with ID: " + scrollId));

        StringBuilder meta = new StringBuilder();
        meta.append("=== Scroll Metadata ===\n");
        meta.append("Scroll ID      : ").append(scroll.getScrollId()).append("\n");
        meta.append("Scroll Name    : ").append(scroll.getScrollName()).append("\n");
        meta.append("Uploader ID    : ").append(scroll.getUploaderId()).append("\n");
        meta.append("File Size      : ").append(formatFileSize(scroll.getFileSize())).append("\n");
        meta.append("Upload Date    : ").append(scroll.getUploadDate()).append("\n");
        meta.append("Last Modified  : ").append(scroll.getLastModified()).append("\n");
        meta.append("Download Count : ").append(scroll.getDownloadCount()).append("\n");
        meta.append("Upload Count   : ").append(scroll.getUploadCount()).append("\n");
        meta.append("File Path      : ").append(scroll.getFilePath()).append("\n");

        if (scroll.getMimeType() != null) {
            meta.append("MIME Type      : ").append(scroll.getMimeType()).append("\n");
        }

        return meta.toString();
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.2f MB", bytes / (1024.0 * 1024));
        return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
    }

    public String previewScroll(String scrollId, int maxLines, int maxBytes) {
        Scroll scroll = scrollRepository.findById(scrollId)
                .orElseThrow(() -> new IllegalArgumentException("Scroll not found with ID: " + scrollId));

        Path path = Path.of(scroll.getFilePath());
        StringBuilder preview = new StringBuilder();
        preview.append("=== Preview of Scroll: ").append(scroll.getScrollName()).append(" ===\n")
                .append("Path: ").append(path).append("\n")
                .append("Size: ").append(scroll.getFileSize()).append(" bytes\n");

        try {
            String mimeType = Files.probeContentType(path);
            if (mimeType == null) mimeType = "application/octet-stream";
            preview.append("Type: ").append(mimeType).append("\n")
                    .append("----------------------------------------\n");

            if (isLikelyText(mimeType)) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8))) {

                    String line;
                    int count = 0;
                    int totalBytes = 0;
                    while ((line = br.readLine()) != null && count < maxLines && totalBytes < maxBytes) {
                        String plus = line + System.lineSeparator();
                        int bytes = plus.getBytes(StandardCharsets.UTF_8).length;
                        if (totalBytes + bytes > maxBytes) break;
                        preview.append(line).append("\n");
                        totalBytes += bytes;
                        count++;
                    }
                    if (br.read() != -1) preview.append("...(preview truncated)...\n");
                }
            } else {
                byte[] bytes;
                try (InputStream in = Files.newInputStream(path)) {
                    bytes = in.readNBytes(Math.min(maxBytes, (int)Math.min(scroll.getFileSize(), maxBytes)));
                }
                preview.append(hexDump(bytes));
                if (scroll.getFileSize() > bytes.length) preview.append("\n...(truncated)...");
            }
        } catch (IOException e) {
            logger.error("Failed to preview scroll: {}", e.getMessage());
            return "Error previewing file: " + e.getMessage();
        }

        return preview.toString();
    }

    private static boolean isLikelyText(String mime) {
        return mime.startsWith("text/")
                || mime.equals("application/json")
                || mime.equals("application/xml")
                || mime.endsWith("+json")
                || mime.endsWith("+xml");
    }

    private static String hexDump(byte[] data) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < data.length; i += 16) {
            out.append(String.format("%04x: ", i));
            StringBuilder ascii = new StringBuilder();
            for (int j = 0; j < 16; j++) {
                int idx = i + j;
                if (idx < data.length) {
                    int b = data[idx] & 0xff;
                    out.append(String.format("%02x ", b));
                    ascii.append((b >= 32 && b <= 126) ? (char)b : '.');
                } else {
                    out.append("   ");
                    ascii.append(' ');
                }
            }
            out.append(" |").append(ascii).append("|\n");
        }
        return out.toString();
    }

    // ==================== US-010: Search Filters - Kaffa ====================

    /**
     * Search scrolls with multiple optional filters
     * @param scrollName Name to search (partial match, case-insensitive), null to skip
     * @param scrollId Exact scroll ID to search, null to skip
     * @param uploaderId Uploader ID to filter, null to skip
     * @param startDate Start of date range, null to skip
     * @param endDate End of date range, null to skip
     * @return List of scrolls matching ALL provided filters
     */
    public List<Scroll> searchScrolls(String scrollName, String scrollId, String uploaderId,
                                      LocalDateTime startDate, LocalDateTime endDate) {
        logger.info("Search scrolls called with filters - name: {}, id: {}, uploader: {}, dates: {}-{}",
                scrollName, scrollId, uploaderId, startDate, endDate);

        // 从所有scrolls开始
        List<Scroll> results = scrollRepository.findAll();

        // 按名称过滤（如果提供）
        if (scrollName != null && !scrollName.isBlank()) {
            List<Scroll> nameMatches = scrollRepository.findByScrollNameContaining(scrollName);
            results = results.stream()
                    .filter(nameMatches::contains)
                    .collect(java.util.stream.Collectors.toList());
        }

        // 按ID过滤（如果提供）
        if (scrollId != null && !scrollId.isBlank()) {
            List<Scroll> idMatches = scrollRepository.findByScrollIdExact(scrollId);
            results = results.stream()
                    .filter(idMatches::contains)
                    .collect(java.util.stream.Collectors.toList());
        }

        // 按上传者过滤（如果提供）
        if (uploaderId != null && !uploaderId.isBlank()) {
            results = results.stream()
                    .filter(scroll -> uploaderId.equals(scroll.getUploaderId()))
                    .collect(java.util.stream.Collectors.toList());
        }

        // 按日期范围过滤（如果提供）
        if (startDate != null && endDate != null) {
            List<Scroll> dateMatches = scrollRepository.findByUploadDateBetween(startDate, endDate);
            results = results.stream()
                    .filter(dateMatches::contains)
                    .collect(java.util.stream.Collectors.toList());
        }

        logger.info("Search found {} scrolls", results.size());
        return results;
    }

    // ==================== Admin Stats APIs - Rory ====================
    /**
     * Get statistics for a single scroll.
     */
    public java.util.Map<String, Object> getScrollStats(String scrollId) {
        logger.info("Get scroll stats called: {}", scrollId);
        Scroll scroll = scrollRepository.findById(scrollId)
                .orElseThrow(() -> new IllegalArgumentException("Scroll not found with ID: " + scrollId));
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("scrollId", scroll.getScrollId());
        stats.put("scrollName", scroll.getScrollName());
        stats.put("uploaderId", scroll.getUploaderId());
        stats.put("uploadCount", scroll.getUploadCount());
        stats.put("downloadCount", scroll.getDownloadCount());
        stats.put("fileSize", scroll.getFileSize());
        stats.put("uploadDate", scroll.getUploadDate());
        stats.put("lastModified", scroll.getLastModified());
        stats.put("filePath", scroll.getFilePath());
        return stats;
    }

    /**
     * Get statistics for all scrolls.
     */
    public java.util.List<java.util.Map<String, Object>> getAllScrollStats() {
        logger.info("Get all scroll stats called");
        java.util.List<Scroll> all = scrollRepository.findAll();
        java.util.List<java.util.Map<String, Object>> list = new java.util.ArrayList<>();
        for (Scroll s : all) {
            java.util.Map<String, Object> m = new java.util.HashMap<>();
            m.put("scrollId", s.getScrollId());
            m.put("scrollName", s.getScrollName());
            m.put("uploaderId", s.getUploaderId());
            m.put("uploadCount", s.getUploadCount());
            m.put("downloadCount", s.getDownloadCount());
            m.put("fileSize", s.getFileSize());
            m.put("uploadDate", s.getUploadDate());
            m.put("lastModified", s.getLastModified());
            list.add(m);
        }
        return list;
    }
}


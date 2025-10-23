package com.vsas.service;

import com.vsas.model.Scroll;
import com.vsas.repository.ScrollRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Scroll业务逻辑层 - 处理所有跟scroll相关的操作
public class ScrollService {
    private static final Logger logger = LoggerFactory.getLogger(ScrollService.class);
    private final ScrollRepository scrollRepository;  // 数据访问层
    
    // 构造函数 - 依赖注入repository
    public ScrollService(ScrollRepository scrollRepository) {
        this.scrollRepository = scrollRepository;
    }
    
    /**
     * Upload a new scroll (Leon's task - placeholder for now)
     */
    public Scroll uploadScroll(String scrollName, String uploaderId, String filePath, long fileSize) {
        logger.info("Upload scroll called for user: {}", uploaderId);
        
        // 检查输入 - 名字和用户ID都不能为空
        if (scrollName == null || scrollName.isBlank()) {
            throw new IllegalArgumentException("Scroll name cannot be empty");
        }
        if (uploaderId == null || uploaderId.isBlank()) {
            throw new IllegalArgumentException("Uploader ID cannot be empty");
        }
        
        // 生成随机ID - 用UUID确保唯一性
        String scrollId = UUID.randomUUID().toString();
        Scroll scroll = new Scroll(scrollId, scrollName, uploaderId, filePath);
        scroll.setFileSize(fileSize);
        
        // 保存到数据库（现在是内存）
        Scroll saved = scrollRepository.save(scroll);
        logger.info("Scroll {} uploaded successfully by user {}", scrollId, uploaderId);
        return saved;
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
}


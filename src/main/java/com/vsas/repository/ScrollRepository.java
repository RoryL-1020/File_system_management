package com.vsas.repository;

import com.vsas.model.Scroll;
import java.util.List;
import java.util.Optional;

// ScrollRepository接口 - 定义对scroll的数据操作
// 参考了UserRepository的设计，基本的CRUD操作都有
public interface ScrollRepository {
    
    // 保存scroll（新增或更新）
    Scroll save(Scroll scroll);
    
    // 根据ID查找scroll，返回Optional避免null
    Optional<Scroll> findById(String scrollId);
    
    // 获取所有scrolls - Rory会用这个
    List<Scroll> findAll();
    
    // 查找某个用户上传的所有scrolls - "My Scrolls"功能需要
    List<Scroll> findByUploaderId(String uploaderId);
    
    // 根据ID删除scroll，返回true表示删除成功
    boolean deleteById(String scrollId);
    
    // 检查某个ID的scroll是否存在
    boolean existsById(String scrollId);
    
    // ==================== US-010: Search Filters - Kaffa ====================
    
    /**
     * Find scrolls by name containing the search string (case-insensitive)
     */
    List<Scroll> findByScrollNameContaining(String name);
    
    /**
     * Find scrolls by exact scroll ID
     */
    List<Scroll> findByScrollIdExact(String scrollId);
    
    /**
     * Find scrolls uploaded between start and end dates
     */
    List<Scroll> findByUploadDateBetween(java.time.LocalDateTime start, java.time.LocalDateTime end);
}


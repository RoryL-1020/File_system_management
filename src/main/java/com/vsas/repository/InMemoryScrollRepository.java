package com.vsas.repository;

import com.vsas.model.Scroll;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

// 内存版的ScrollRepository实现
// 用ConcurrentHashMap存储，key是scrollId，value是Scroll对象
// 注意：数据只在内存里，重启就没了
public class InMemoryScrollRepository implements ScrollRepository {
    
    // 用ConcurrentHashMap是因为多线程安全，虽然现在用不到
    private final Map<String, Scroll> scrolls = new ConcurrentHashMap<>();
    
    @Override
    public Scroll save(Scroll scroll) {
        // 先检查参数，不能是null
        if (scroll == null || scroll.getScrollId() == null) {
            throw new IllegalArgumentException("Scroll and Scroll ID cannot be null");
        }
        // 保存到map里，如果ID已存在就是更新，不存在就是新增
        scrolls.put(scroll.getScrollId(), scroll);
        return scroll;
    }
    
    @Override
    public Optional<Scroll> findById(String scrollId) {
        // 用Optional包装，避免null pointer
        return Optional.ofNullable(scrolls.get(scrollId));
    }
    
    @Override
    public List<Scroll> findAll() {
        // 返回所有scroll，创建新的ArrayList避免外部修改
        return new ArrayList<>(scrolls.values());
    }
    
    @Override
    public List<Scroll> findByUploaderId(String uploaderId) {
        // 用Stream筛选出某个用户的所有scrolls
        return scrolls.values().stream()
                .filter(scroll -> scroll.getUploaderId().equals(uploaderId))
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean deleteById(String scrollId) {
        // remove返回被删除的值，如果不是null就说明删除成功了
        return scrolls.remove(scrollId) != null;
    }
    
    @Override
    public boolean existsById(String scrollId) {
        // 检查某个ID是否存在
        return scrolls.containsKey(scrollId);
    }
    
    // US-010: Search Filters - Kaffa 
    
    @Override
    public List<Scroll> findByScrollNameContaining(String name) {
        if (name == null || name.isBlank()) {
            return new ArrayList<>();
        }
        // 不区分大小写的模糊搜索
        String lowerCaseName = name.toLowerCase();
        return scrolls.values().stream()
                .filter(scroll -> scroll.getScrollName() != null 
                    && scroll.getScrollName().toLowerCase().contains(lowerCaseName))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Scroll> findByScrollIdExact(String scrollId) {
        if (scrollId == null || scrollId.isBlank()) {
            return new ArrayList<>();
        }
        // 精确ID搜索，返回List以保持接口一致性
        return scrolls.values().stream()
                .filter(scroll -> scrollId.equals(scroll.getScrollId()))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Scroll> findByUploadDateBetween(java.time.LocalDateTime start, java.time.LocalDateTime end) {
        if (start == null || end == null) {
            return new ArrayList<>();
        }
        return scrolls.values().stream()
                .filter(scroll -> {
                    java.time.LocalDateTime uploadDate = scroll.getUploadDate();
                    return uploadDate != null 
                        && !uploadDate.isBefore(start) 
                        && !uploadDate.isAfter(end);
                })
                .collect(Collectors.toList());
    }
}


package com.vsas.repository;

import com.vsas.model.Scroll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryScrollRepositoryTest {

    private InMemoryScrollRepository repository;
    private Scroll testScroll1;
    private Scroll testScroll2;
    
    @BeforeEach
    void setUp() {
        repository = new InMemoryScrollRepository();
        testScroll1 = new Scroll("scroll1", "Test Scroll 1", "user1", "/path/1");
        testScroll2 = new Scroll("scroll2", "Test Scroll 2", "user2", "/path/2");
    }
    
    @Test
    void testSaveScroll() {
        // Act
        Scroll saved = repository.save(testScroll1);
        
        // Assert
        assertNotNull(saved);
        assertEquals(testScroll1.getScrollId(), saved.getScrollId());
        assertEquals(testScroll1.getScrollName(), saved.getScrollName());
    }
    
    @Test
    void testSaveNullScroll() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            repository.save(null);
        });
    }
    
    @Test
    void testSaveScrollWithNullId() {
        // Arrange
        Scroll scrollWithoutId = new Scroll();
        scrollWithoutId.setScrollName("Test");
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            repository.save(scrollWithoutId);
        });
    }
    
    @Test
    void testFindById() {
        // Arrange
        repository.save(testScroll1);
        
        // Act
        Optional<Scroll> result = repository.findById("scroll1");
        
        // Assert
        assertTrue(result.isPresent());
        assertEquals("scroll1", result.get().getScrollId());
        assertEquals("Test Scroll 1", result.get().getScrollName());
    }
    
    @Test
    void testFindByIdNotFound() {
        // Act
        Optional<Scroll> result = repository.findById("nonexistent");
        
        // Assert
        assertFalse(result.isPresent());
    }
    
    @Test
    void testFindAll() {
        // Arrange
        repository.save(testScroll1);
        repository.save(testScroll2);
        
        // Act
        List<Scroll> result = repository.findAll();
        
        // Assert
        assertEquals(2, result.size());
    }
    
    @Test
    void testFindAllEmpty() {
        // Act
        List<Scroll> result = repository.findAll();
        
        // Assert
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testFindByUploaderId() {
        // Arrange
        repository.save(testScroll1);
        repository.save(testScroll2);
        Scroll scroll3 = new Scroll("scroll3", "Test Scroll 3", "user1", "/path/3");
        repository.save(scroll3);
        
        // Act
        List<Scroll> result = repository.findByUploaderId("user1");
        
        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(s -> s.getUploaderId().equals("user1")));
    }
    
    @Test
    void testFindByUploaderIdNoResults() {
        // Arrange
        repository.save(testScroll1);
        
        // Act
        List<Scroll> result = repository.findByUploaderId("nonexistent");
        
        // Assert
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testDeleteById() {
        // Arrange
        repository.save(testScroll1);
        
        // Act
        boolean result = repository.deleteById("scroll1");
        
        // Assert
        assertTrue(result);
        assertFalse(repository.existsById("scroll1"));
    }
    
    @Test
    void testDeleteByIdNotFound() {
        // Act
        boolean result = repository.deleteById("nonexistent");
        
        // Assert
        assertFalse(result);
    }
    
    @Test
    void testExistsById() {
        // Arrange
        repository.save(testScroll1);
        
        // Act & Assert
        assertTrue(repository.existsById("scroll1"));
        assertFalse(repository.existsById("nonexistent"));
    }
    
    @Test
    void testUpdateScroll() {
        // Arrange
        repository.save(testScroll1);
        testScroll1.setScrollName("Updated Name");
        
        // Act
        Scroll updated = repository.save(testScroll1);
        Optional<Scroll> result = repository.findById("scroll1");
        
        // Assert
        assertTrue(result.isPresent());
        assertEquals("Updated Name", result.get().getScrollName());
    }
    
    // ==================== US-010: Search Filters Tests - Kaffa ====================
    
    @Test
    void testFindByScrollNameContaining() {
        // Arrange
        repository.save(testScroll1); // "Test Scroll 1"
        repository.save(testScroll2); // "Test Scroll 2"
        Scroll scroll3 = new Scroll("scroll3", "Ancient Wisdom", "user1", "/path/3");
        repository.save(scroll3);
        
        // Act - search for "scroll" (case-insensitive)
        List<Scroll> results = repository.findByScrollNameContaining("scroll");
        
        // Assert
        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(s -> s.getScrollId().equals("scroll1")));
        assertTrue(results.stream().anyMatch(s -> s.getScrollId().equals("scroll2")));
    }
    
    @Test
    void testFindByScrollNameContainingCaseInsensitive() {
        // Arrange
        repository.save(testScroll1);
        
        // Act
        List<Scroll> results = repository.findByScrollNameContaining("TEST");
        
        // Assert
        assertEquals(1, results.size());
        assertEquals("scroll1", results.get(0).getScrollId());
    }
    
    @Test
    void testFindByScrollNameContainingNoMatch() {
        // Arrange
        repository.save(testScroll1);
        
        // Act
        List<Scroll> results = repository.findByScrollNameContaining("NonExistent");
        
        // Assert
        assertTrue(results.isEmpty());
    }
    
    @Test
    void testFindByScrollNameContainingNullOrBlank() {
        // Arrange
        repository.save(testScroll1);
        
        // Act
        List<Scroll> nullResults = repository.findByScrollNameContaining(null);
        List<Scroll> blankResults = repository.findByScrollNameContaining("");
        
        // Assert
        assertTrue(nullResults.isEmpty());
        assertTrue(blankResults.isEmpty());
    }
    
    @Test
    void testFindByScrollIdExact() {
        // Arrange
        repository.save(testScroll1);
        repository.save(testScroll2);
        
        // Act
        List<Scroll> results = repository.findByScrollIdExact("scroll1");
        
        // Assert
        assertEquals(1, results.size());
        assertEquals("scroll1", results.get(0).getScrollId());
    }
    
    @Test
    void testFindByScrollIdExactNoMatch() {
        // Arrange
        repository.save(testScroll1);
        
        // Act
        List<Scroll> results = repository.findByScrollIdExact("nonexistent");
        
        // Assert
        assertTrue(results.isEmpty());
    }
    
    @Test
    void testFindByUploadDateBetween() {
        // Arrange
        repository.save(testScroll1);
        repository.save(testScroll2);
        
        java.time.LocalDateTime start = java.time.LocalDateTime.now().minusDays(1);
        java.time.LocalDateTime end = java.time.LocalDateTime.now().plusDays(1);
        
        // Act
        List<Scroll> results = repository.findByUploadDateBetween(start, end);
        
        // Assert
        assertEquals(2, results.size());
    }
    
    @Test
    void testFindByUploadDateBetweenNoMatch() {
        // Arrange
        repository.save(testScroll1);
        
        java.time.LocalDateTime start = java.time.LocalDateTime.now().plusDays(1);
        java.time.LocalDateTime end = java.time.LocalDateTime.now().plusDays(2);
        
        // Act
        List<Scroll> results = repository.findByUploadDateBetween(start, end);
        
        // Assert
        assertTrue(results.isEmpty());
    }
    
    @Test
    void testFindByUploadDateBetweenNullDates() {
        // Arrange
        repository.save(testScroll1);
        
        // Act
        List<Scroll> results = repository.findByUploadDateBetween(null, null);
        
        // Assert
        assertTrue(results.isEmpty());
    }

    // ==================== 额外的边界测试 - 提升覆盖率 ====================
    
    @Test
    void testFindByScrollIdExactNullOrBlank() {
        // Arrange
        repository.save(testScroll1);
        
        // Act
        List<Scroll> nullResults = repository.findByScrollIdExact(null);
        List<Scroll> blankResults = repository.findByScrollIdExact("");
        
        // Assert - 空ID应该返回空列表
        assertTrue(nullResults.isEmpty(), "null ID应该返回空列表");
        assertTrue(blankResults.isEmpty(), "空ID应该返回空列表");
    }
    
    @Test
    void testFindByScrollIdExactPartialMatch() {
        // Arrange
        repository.save(testScroll1);  // scroll1
        repository.save(testScroll2);  // scroll2
        
        // Act - 精确匹配，不应该找到部分匹配
        List<Scroll> results = repository.findByScrollIdExact("scroll");
        
        // Assert
        assertTrue(results.isEmpty(), "部分匹配不应该找到结果");
    }
    
    @Test
    void testFindByUploadDateBetweenOnlyStartDate() {
        // Arrange
        repository.save(testScroll1);
        
        java.time.LocalDateTime start = java.time.LocalDateTime.now().minusDays(1);
        
        // Act - 只提供开始日期，结束日期为null
        List<Scroll> results = repository.findByUploadDateBetween(start, null);
        
        // Assert - 应该返回空列表（因为end为null）
        assertTrue(results.isEmpty());
    }
    
    @Test
    void testFindByUploadDateBetweenOnlyEndDate() {
        // Arrange
        repository.save(testScroll1);
        
        java.time.LocalDateTime end = java.time.LocalDateTime.now().plusDays(1);
        
        // Act - 只提供结束日期，开始日期为null
        List<Scroll> results = repository.findByUploadDateBetween(null, end);
        
        // Assert - 应该返回空列表（因为start为null）
        assertTrue(results.isEmpty());
    }
}


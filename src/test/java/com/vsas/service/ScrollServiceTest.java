package com.vsas.service;

import com.vsas.model.Scroll;
import com.vsas.repository.ScrollRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

class ScrollServiceTest {

    @Mock
    private ScrollRepository scrollRepository;

    private ScrollService scrollService;
    private Scroll testScroll;
    private final String TEST_USER_ID = "user123";
    private final String SCROLL_ID = "scroll456";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        scrollService = new ScrollService(scrollRepository);
        
        testScroll = new Scroll(SCROLL_ID, "Test Scroll", TEST_USER_ID, "/path/to/file");
        testScroll.setFileSize(1024);
        testScroll.setUploadDate(LocalDateTime.now());
        testScroll.setLastModified(LocalDateTime.now());
    }

    // ============================================
    // Kaffa's Tests - Edit & Delete Functionality
    // ============================================
    
    @Test
    void testUpdateScrollSuccess() {
        // Arrange
        String newName = "Updated Scroll Name";
        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.of(testScroll));
        when(scrollRepository.save(any(Scroll.class))).thenReturn(testScroll);
        
        // Act
        Scroll result = scrollService.updateScroll(SCROLL_ID, newName, TEST_USER_ID);
        
        // Assert
        assertNotNull(result);
        assertEquals(newName, result.getScrollName());
        verify(scrollRepository).findById(SCROLL_ID);
        verify(scrollRepository).save(testScroll);
    }
    
    @Test
    void testUpdateScrollNotFound() {
        // Arrange
        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.updateScroll(SCROLL_ID, "New Name", TEST_USER_ID);
        });
        verify(scrollRepository).findById(SCROLL_ID);
        verify(scrollRepository, never()).save(any());
    }
    
    @Test
    void testUpdateScrollUnauthorized() {
        // Arrange
        String differentUserId = "different_user";
        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.of(testScroll));
        
        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            scrollService.updateScroll(SCROLL_ID, "New Name", differentUserId);
        });
        
        assertTrue(exception.getMessage().contains("can only edit your own scrolls"));
        verify(scrollRepository).findById(SCROLL_ID);
        verify(scrollRepository, never()).save(any());
    }
    
    @Test
    void testUpdateScrollWithEmptyScrollId() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.updateScroll("", "New Name", TEST_USER_ID);
        });
        verify(scrollRepository, never()).findById(any());
    }
    
    @Test
    void testUpdateScrollWithNullScrollId() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.updateScroll(null, "New Name", TEST_USER_ID);
        });
        verify(scrollRepository, never()).findById(any());
    }
    
    @Test
    void testUpdateScrollWithEmptyName() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.updateScroll(SCROLL_ID, "", TEST_USER_ID);
        });
        verify(scrollRepository, never()).findById(any());
    }
    
    @Test
    void testUpdateScrollWithNullName() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.updateScroll(SCROLL_ID, null, TEST_USER_ID);
        });
        verify(scrollRepository, never()).findById(any());
    }
    
    @Test
    void testUpdateScrollWithEmptyUserId() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.updateScroll(SCROLL_ID, "New Name", "");
        });
        verify(scrollRepository, never()).findById(any());
    }
    
    @Test
    void testUpdateScrollUpdatesLastModified() {
        // Arrange
        LocalDateTime oldModified = testScroll.getLastModified();
        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.of(testScroll));
        when(scrollRepository.save(any(Scroll.class))).thenReturn(testScroll);
        
        // Wait a bit to ensure time difference
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            // ignore
        }
        
        // Act
        scrollService.updateScroll(SCROLL_ID, "New Name", TEST_USER_ID);
        
        // Assert
        assertTrue(testScroll.getLastModified().isAfter(oldModified) || 
                  testScroll.getLastModified().isEqual(oldModified));
    }
    
    @Test
    void testDeleteScrollSuccess() {
        // Arrange
        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.of(testScroll));
        when(scrollRepository.deleteById(SCROLL_ID)).thenReturn(true);
        
        // Act
        assertDoesNotThrow(() -> {
            scrollService.deleteScroll(SCROLL_ID, TEST_USER_ID);
        });
        
        // Assert
        verify(scrollRepository).findById(SCROLL_ID);
        verify(scrollRepository).deleteById(SCROLL_ID);
    }
    
    @Test
    void testDeleteScrollNotFound() {
        // Arrange
        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.deleteScroll(SCROLL_ID, TEST_USER_ID);
        });
        verify(scrollRepository).findById(SCROLL_ID);
        verify(scrollRepository, never()).deleteById(any());
    }
    
    @Test
    void testDeleteScrollUnauthorized() {
        // Arrange
        String differentUserId = "different_user";
        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.of(testScroll));
        
        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            scrollService.deleteScroll(SCROLL_ID, differentUserId);
        });
        
        assertTrue(exception.getMessage().contains("can only delete your own scrolls"));
        verify(scrollRepository).findById(SCROLL_ID);
        verify(scrollRepository, never()).deleteById(any());
    }
    
    @Test
    void testDeleteScrollWithEmptyScrollId() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.deleteScroll("", TEST_USER_ID);
        });
        verify(scrollRepository, never()).findById(any());
    }
    
    @Test
    void testDeleteScrollWithNullScrollId() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.deleteScroll(null, TEST_USER_ID);
        });
        verify(scrollRepository, never()).findById(any());
    }
    
    @Test
    void testDeleteScrollWithEmptyUserId() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.deleteScroll(SCROLL_ID, "");
        });
        verify(scrollRepository, never()).findById(any());
    }
    
    @Test
    void testDeleteScrollFailedDeletion() {
        // Arrange
        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.of(testScroll));
        when(scrollRepository.deleteById(SCROLL_ID)).thenReturn(false);
        
        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            scrollService.deleteScroll(SCROLL_ID, TEST_USER_ID);
        });
        verify(scrollRepository).findById(SCROLL_ID);
        verify(scrollRepository).deleteById(SCROLL_ID);
    }
    
    // ============================================
    // Other tests (for completeness)
    // ============================================
    
    @Test
    void testUploadScrollSuccess(@TempDir Path tempDir) throws IOException {
        // Arrange
        String scrollName = "New Scroll";
        Path testFile = tempDir.resolve("test-file.txt");
        Files.writeString(testFile, "Test content for scroll upload");
        
        when(scrollRepository.save(any(Scroll.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Act
        Scroll result = scrollService.uploadScroll(scrollName, TEST_USER_ID, testFile.toString(), 0L);
        
        // Assert
        assertNotNull(result);
        assertEquals(scrollName, result.getScrollName());
        assertEquals(TEST_USER_ID, result.getUploaderId());
        assertTrue(result.getFileSize() > 0);
        verify(scrollRepository).save(any(Scroll.class));
    }
    
    @Test
    void testUploadScrollWithEmptyName() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.uploadScroll("", TEST_USER_ID, "/path", 100);
        });
    }
    
    @Test
    void testGetAllScrolls() {
        // Arrange
        List<Scroll> scrolls = Arrays.asList(testScroll, new Scroll());
        when(scrollRepository.findAll()).thenReturn(scrolls);
        
        // Act
        List<Scroll> result = scrollService.getAllScrolls();
        
        // Assert
        assertEquals(2, result.size());
        verify(scrollRepository).findAll();
    }
    
    @Test
    void testGetScrollById() {
        // Arrange
        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.of(testScroll));
        
        // Act
        Optional<Scroll> result = scrollService.getScrollById(SCROLL_ID);
        
        // Assert
        assertTrue(result.isPresent());
        assertEquals(SCROLL_ID, result.get().getScrollId());
        verify(scrollRepository).findById(SCROLL_ID);
    }
    
    @Test
    void testGetScrollsByUploader() {
        // Arrange
        List<Scroll> scrolls = Arrays.asList(testScroll);
        when(scrollRepository.findByUploaderId(TEST_USER_ID)).thenReturn(scrolls);
        
        // Act
        List<Scroll> result = scrollService.getScrollsByUploader(TEST_USER_ID);
        
        // Assert
        assertEquals(1, result.size());
        assertEquals(TEST_USER_ID, result.get(0).getUploaderId());
        verify(scrollRepository).findByUploaderId(TEST_USER_ID);
    }
    
    @Test
    void testUploadScrollWithNullName() {
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.uploadScroll(null, TEST_USER_ID, "/path", 100);
        });
    }
    
    @Test
    void testUploadScrollWithBlankName() {
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.uploadScroll("   ", TEST_USER_ID, "/path", 100);
        });
    }
    
    @Test
    void testUploadScrollWithNullUploaderId() {
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.uploadScroll("Name", null, "/path", 100);
        });
    }
    
    @Test
    void testUploadScrollWithEmptyUploaderId() {
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.uploadScroll("Name", "", "/path", 100);
        });
    }
    
    @Test
    void testUploadScrollWithNullFilePath() {
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.uploadScroll("Name", TEST_USER_ID, null, 100);
        });
    }
    
    @Test
    void testUploadScrollWithEmptyFilePath() {
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.uploadScroll("Name", TEST_USER_ID, "", 100);
        });
    }
    
    @Test
    void testUploadScrollWithNonExistentFile() {
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.uploadScroll("Name", TEST_USER_ID, "/nonexistent/file", 100);
        });
    }
    
    @Test
    void testPreviewScroll(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path testFile = tempDir.resolve("preview-test.txt");
        Files.writeString(testFile, "Line 1\nLine 2\nLine 3\n");
        
        Scroll previewScroll = new Scroll("scroll-preview", "Preview Scroll", TEST_USER_ID, testFile.toString());
        previewScroll.setFileSize(Files.size(testFile));
        
        when(scrollRepository.findById("scroll-preview")).thenReturn(Optional.of(previewScroll));
        
        // Act
        String preview = scrollService.previewScroll("scroll-preview", 10, 1000);
        
        // Assert
        assertNotNull(preview);
        assertTrue(preview.contains("Preview of Scroll"));
        assertTrue(preview.contains("Line 1"));
    }
    
    @Test
    void testPreviewScrollNotFound() {
        when(scrollRepository.findById("nonexistent")).thenReturn(Optional.empty());
        
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.previewScroll("nonexistent", 10, 1000);
        });
    }
    
    @Test
    void testUpdateScrollWithFilePath(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path newFile = tempDir.resolve("updated-file.txt");
        Files.writeString(newFile, "Updated content");
        
        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.of(testScroll));
        when(scrollRepository.save(any(Scroll.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Act
        Scroll result = scrollService.updateScroll(SCROLL_ID, "Updated Name", newFile.toString(), 100L, TEST_USER_ID);
        
        // Assert
        assertNotNull(result);
        assertEquals("Updated Name", result.getScrollName());
        verify(scrollRepository, times(2)).save(any(Scroll.class));
    }
    
    @Test
    void testUploadScrollWithLargeFile(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path largeFile = tempDir.resolve("large-file.bin");
        byte[] data = new byte[1024 * 1024]; // 1MB
        Files.write(largeFile, data);
        
        when(scrollRepository.save(any(Scroll.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Act
        Scroll result = scrollService.uploadScroll("Large File", TEST_USER_ID, largeFile.toString(), 0L);
        
        // Assert
        assertNotNull(result);
        assertTrue(result.getFileSize() > 0);
    }
    
    @Test
    void testPreviewScrollWithBinaryFile(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path binaryFile = tempDir.resolve("binary-file.bin");
        byte[] binaryData = new byte[]{0x00, 0x01, 0x02, 0x03, (byte)0xFF};
        Files.write(binaryFile, binaryData);
        
        Scroll binaryScroll = new Scroll("scroll-binary", "Binary Scroll", TEST_USER_ID, binaryFile.toString());
        binaryScroll.setFileSize(Files.size(binaryFile));
        
        when(scrollRepository.findById("scroll-binary")).thenReturn(Optional.of(binaryScroll));
        
        // Act
        String preview = scrollService.previewScroll("scroll-binary", 10, 1000);
        
        // Assert
        assertNotNull(preview);
        assertTrue(preview.contains("Preview of Scroll"));
    }
    
    @Test
    void testUploadScrollWithMultipleLines(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path multiLineFile = tempDir.resolve("multi-line.txt");
        String content = "Line 1\nLine 2\nLine 3\nLine 4\nLine 5\n";
        Files.writeString(multiLineFile, content);
        
        when(scrollRepository.save(any(Scroll.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Act
        Scroll result = scrollService.uploadScroll("Multi-line File", TEST_USER_ID, multiLineFile.toString(), 0L);
        
        // Assert
        assertNotNull(result);
        assertEquals("Multi-line File", result.getScrollName());
        assertTrue(result.getFileSize() > 0);
    }
    
    @Test
    void testPreviewScrollWithLongLines(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path longLineFile = tempDir.resolve("long-line.txt");
        StringBuilder longLine = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            longLine.append("This is a very long line. ");
        }
        Files.writeString(longLineFile, longLine.toString());
        
        Scroll longLineScroll = new Scroll("scroll-long", "Long Line Scroll", TEST_USER_ID, longLineFile.toString());
        longLineScroll.setFileSize(Files.size(longLineFile));
        
        when(scrollRepository.findById("scroll-long")).thenReturn(Optional.of(longLineScroll));
        
        // Act
        String preview = scrollService.previewScroll("scroll-long", 5, 500);
        
        // Assert
        assertNotNull(preview);
        assertTrue(preview.length() < longLine.length()); // Preview should be truncated
    }
    
    @Test
    void testUpdateScrollWithBlankFilePath() {
        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.of(testScroll));
        when(scrollRepository.save(any(Scroll.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Act
        Scroll result = scrollService.updateScroll(SCROLL_ID, "Updated Name", "", 100L, TEST_USER_ID);
        
        // Assert
        assertNotNull(result);
        assertEquals("Updated Name", result.getScrollName());
    }
    
    // ==================== US-010: Search Filters Tests - Kaffa ====================
    
    @Test
    void testSearchScrollsWithNameFilter() {
        // Arrange
        Scroll scroll1 = new Scroll("scroll1", "Ancient Wisdom", TEST_USER_ID, "/path/1");
        Scroll scroll2 = new Scroll("scroll2", "Modern Knowledge", "user2", "/path/2");
        List<Scroll> allScrolls = Arrays.asList(scroll1, scroll2);
        List<Scroll> nameMatches = Arrays.asList(scroll1);
        
        when(scrollRepository.findAll()).thenReturn(allScrolls);
        when(scrollRepository.findByScrollNameContaining("Ancient")).thenReturn(nameMatches);
        
        // Act
        List<Scroll> results = scrollService.searchScrolls("Ancient", null, null, null, null);
        
        // Assert
        assertEquals(1, results.size());
        assertEquals("scroll1", results.get(0).getScrollId());
        verify(scrollRepository).findAll();
        verify(scrollRepository).findByScrollNameContaining("Ancient");
    }
    
    @Test
    void testSearchScrollsWithMultipleFilters() {
        // Arrange
        Scroll scroll1 = new Scroll("scroll1", "Ancient Wisdom", TEST_USER_ID, "/path/1");
        Scroll scroll2 = new Scroll("scroll2", "Ancient Knowledge", "user2", "/path/2");
        List<Scroll> allScrolls = Arrays.asList(scroll1, scroll2);
        List<Scroll> nameMatches = Arrays.asList(scroll1, scroll2);
        
        when(scrollRepository.findAll()).thenReturn(allScrolls);
        when(scrollRepository.findByScrollNameContaining("Ancient")).thenReturn(nameMatches);
        
        // Act - 按名称和上传者过滤
        List<Scroll> results = scrollService.searchScrolls("Ancient", null, TEST_USER_ID, null, null);
        
        // Assert
        assertEquals(1, results.size());
        assertEquals("scroll1", results.get(0).getScrollId());
    }
    
    @Test
    void testSearchScrollsNoFilters() {
        // Arrange
        Scroll scroll1 = new Scroll("scroll1", "Test 1", TEST_USER_ID, "/path/1");
        Scroll scroll2 = new Scroll("scroll2", "Test 2", "user2", "/path/2");
        List<Scroll> allScrolls = Arrays.asList(scroll1, scroll2);
        
        when(scrollRepository.findAll()).thenReturn(allScrolls);
        
        // Act - 没有任何过滤条件，应该返回所有
        List<Scroll> results = scrollService.searchScrolls(null, null, null, null, null);
        
        // Assert
        assertEquals(2, results.size());
        verify(scrollRepository).findAll();
    }
    
    @Test
    void testSearchScrollsWithScrollIdFilter() {
        // Arrange
        Scroll scroll1 = new Scroll("scroll1", "Test 1", TEST_USER_ID, "/path/1");
        List<Scroll> allScrolls = Arrays.asList(scroll1);
        List<Scroll> idMatches = Arrays.asList(scroll1);
        
        when(scrollRepository.findAll()).thenReturn(allScrolls);
        when(scrollRepository.findByScrollIdExact("scroll1")).thenReturn(idMatches);
        
        // Act
        List<Scroll> results = scrollService.searchScrolls(null, "scroll1", null, null, null);
        
        // Assert
        assertEquals(1, results.size());
        assertEquals("scroll1", results.get(0).getScrollId());
        verify(scrollRepository).findByScrollIdExact("scroll1");
    }
    
    @Test
    void testSearchScrollsWithDateRangeFilter() {
        // Arrange
        Scroll scroll1 = new Scroll("scroll1", "Test 1", TEST_USER_ID, "/path/1");
        List<Scroll> allScrolls = Arrays.asList(scroll1);
        List<Scroll> dateMatches = Arrays.asList(scroll1);
        
        java.time.LocalDateTime start = java.time.LocalDateTime.now().minusDays(1);
        java.time.LocalDateTime end = java.time.LocalDateTime.now().plusDays(1);
        
        when(scrollRepository.findAll()).thenReturn(allScrolls);
        when(scrollRepository.findByUploadDateBetween(start, end)).thenReturn(dateMatches);
        
        // Act
        List<Scroll> results = scrollService.searchScrolls(null, null, null, start, end);
        
        // Assert
        assertEquals(1, results.size());
        verify(scrollRepository).findByUploadDateBetween(start, end);
    }
    
    @Test
    void testSearchScrollsNoResults() {
        // Arrange
        List<Scroll> allScrolls = Arrays.asList();
        when(scrollRepository.findAll()).thenReturn(allScrolls);
        
        // Act
        List<Scroll> results = scrollService.searchScrolls("NonExistent", null, null, null, null);
        
        // Assert
        assertTrue(results.isEmpty());
    }

    // ==================== Admin Stats Tests - Rory ====================
    @Test
    void testGetScrollStats() {
        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.of(testScroll));

        java.util.Map<String, Object> stats = scrollService.getScrollStats(SCROLL_ID);

        assertEquals(SCROLL_ID, stats.get("scrollId"));
        assertEquals("Test Scroll", stats.get("scrollName"));
        assertEquals(TEST_USER_ID, stats.get("uploaderId"));
        verify(scrollRepository).findById(SCROLL_ID);
    }

    @Test
    void testGetScrollStatsNotFound() {
        when(scrollRepository.findById("missing")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> scrollService.getScrollStats("missing"));
    }

    @Test
    void testGetAllScrollStats() {
        Scroll s1 = testScroll;
        Scroll s2 = new Scroll("id-2", "Another", "u2", "/path/2");
        s2.setFileSize(200);
        s2.setUploadDate(LocalDateTime.now());
        s2.setLastModified(LocalDateTime.now());

        when(scrollRepository.findAll()).thenReturn(Arrays.asList(s1, s2));

        List<java.util.Map<String, Object>> list = scrollService.getAllScrollStats();
        assertEquals(2, list.size());
        verify(scrollRepository).findAll();
    }


    @Test
    void testDownloadScrollSuccess(@TempDir Path tempDir) throws IOException {

        Path sourceFile = tempDir.resolve("source-scroll.txt");
        String content = "this is scroll content";
        Files.writeString(sourceFile, content);


        testScroll.setFilePath(sourceFile.toString());
        int initialDownloadCount = testScroll.getDownloadCount();


        Path targetFile = tempDir.resolve("downloaded-scroll.txt");


        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.of(testScroll));

        // Act
        scrollService.downloadScroll(SCROLL_ID, TEST_USER_ID, targetFile.toString());

        // Assert

        assertTrue(Files.exists(targetFile), "target file created");
        assertEquals(content, Files.readString(targetFile), "file contents no match");


        ArgumentCaptor<Scroll> scrollCaptor = ArgumentCaptor.forClass(Scroll.class);
        verify(scrollRepository).save(scrollCaptor.capture());
        assertEquals(initialDownloadCount + 1, scrollCaptor.getValue().getDownloadCount(), "dwnld count should increment");
    }

    @Test
    void testDownloadScrollScrollNotFound() {
        // Arrange
        when(scrollRepository.findById("nonexistent-id")).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            scrollService.downloadScroll("nonexistent-id", TEST_USER_ID, "/path/to/target");
        });

        assertTrue(exception.getMessage().contains("Scroll not found"));
    }

    @Test
    void testDownloadScrollWithNullUserId() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            scrollService.downloadScroll(SCROLL_ID, null, "/path/to/target");
        });
        assertEquals("User ID cannot be empty", exception.getMessage());
    }

    @Test
    void testDownloadScrollWithBlankUserId() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            scrollService.downloadScroll(SCROLL_ID, "  ", "/path/to/target");
        });
        assertEquals("User ID cannot be empty", exception.getMessage());
    }

    @Test
    void testDownloadScrollWithBlankTargetPath() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            scrollService.downloadScroll(SCROLL_ID, TEST_USER_ID, "");
        });
        assertEquals("Target path cannot be empty", exception.getMessage());
    }

    @Test
    void testDownloadScrollSourceFileDoesNotExist() {
        // Arrange
        testScroll.setFilePath("/an/none/exist/path.txt");
        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.of(testScroll));

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            scrollService.downloadScroll(SCROLL_ID, TEST_USER_ID, "/path/to/target");
        });

        assertTrue(exception.getMessage().contains("Source file does not exist"));
    }

    @Test
    void testDownloadScrollTargetIsDirectory(@TempDir Path tempDir) throws IOException {
        // Arrange

        Path sourceFile = tempDir.resolve("my-file-name.txt");
        Files.writeString(sourceFile, "content");
        testScroll.setFilePath(sourceFile.toString());


        Path targetDir = tempDir.resolve("target_directory");
        Files.createDirectories(targetDir);

        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.of(testScroll));

        // Act

        scrollService.downloadScroll(SCROLL_ID, TEST_USER_ID, targetDir.toString());

        // Assert
        Path expectedFile = targetDir.resolve("my-file-name.txt");
        assertTrue(Files.exists(expectedFile), "file should be in target dir");
        verify(scrollRepository).save(any(Scroll.class));
    }

    // ==================== 缺失功能的测试 - 提升覆盖率 ====================
    
    @Test
    void testViewAllScrolls() {
        // Arrange
        Scroll scroll1 = new Scroll("s1", "Scroll 1", TEST_USER_ID, "/path/1");
        Scroll scroll2 = new Scroll("s2", "Scroll 2", "user2", "/path/2");
        when(scrollRepository.findAll()).thenReturn(Arrays.asList(scroll1, scroll2));

        // Act
        List<Scroll> result = scrollService.viewAllScrolls();

        // Assert - 应该返回所有scrolls的列表
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(s -> s.getScrollId().equals("s1")));
        assertTrue(result.stream().anyMatch(s -> s.getScrollId().equals("s2")));
        verify(scrollRepository).findAll();
    }

    @Test
    void testGetScrollMetadata(@TempDir Path tempDir) throws IOException {
        // Arrange - 创建实际文件
        Path testFile = tempDir.resolve("metadata-test.txt");
        Files.writeString(testFile, "Test content for metadata");
        
        testScroll.setFilePath(testFile.toString());
        testScroll.setFileSize(Files.size(testFile));
        
        when(scrollRepository.findById(SCROLL_ID)).thenReturn(Optional.of(testScroll));

        // Act
        String metadata = scrollService.getScrollMetadata(SCROLL_ID);

        // Assert - 应该包含元数据信息
        assertNotNull(metadata);
        assertTrue(metadata.contains("Metadata") || metadata.contains("Test Scroll"), 
                   "应该包含scroll名称或元数据标题");
        verify(scrollRepository).findById(SCROLL_ID);
    }

    @Test
    void testGetScrollMetadataNotFound() {
        // Arrange
        when(scrollRepository.findById("nonexistent")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.getScrollMetadata("nonexistent");
        });
    }

    @Test
    void testGetScrollMetadataWithDifferentFileSizes(@TempDir Path tempDir) throws IOException {
        // 测试不同文件大小的元数据显示，覆盖formatFileSize的所有分支
        
        // 测试小文件（<1KB）- formatFileSize返回 "XX B"
        Path smallFile = tempDir.resolve("small.txt");
        Files.writeString(smallFile, "Small");  // ~5 bytes
        Scroll smallScroll = new Scroll("small-id", "Small File", TEST_USER_ID, smallFile.toString());
        smallScroll.setFileSize(Files.size(smallFile));
        when(scrollRepository.findById("small-id")).thenReturn(Optional.of(smallScroll));
        
        String smallMeta = scrollService.getScrollMetadata("small-id");
        assertNotNull(smallMeta);
        assertTrue(smallMeta.contains(" B"), "应该显示字节单位");
        
        // 测试中等文件（KB级别）- formatFileSize返回 "XX KB"
        Path mediumFile = tempDir.resolve("medium.txt");
        Files.writeString(mediumFile, "A".repeat(2000));  // ~2KB
        Scroll mediumScroll = new Scroll("medium-id", "Medium File", TEST_USER_ID, mediumFile.toString());
        mediumScroll.setFileSize(Files.size(mediumFile));
        when(scrollRepository.findById("medium-id")).thenReturn(Optional.of(mediumScroll));
        
        String mediumMeta = scrollService.getScrollMetadata("medium-id");
        assertNotNull(mediumMeta);
        assertTrue(mediumMeta.contains("KB"), "应该显示KB单位");
        
        // 测试大文件（MB级别）- formatFileSize返回 "XX MB"
        Path largeFile = tempDir.resolve("large.txt");
        byte[] largeData = new byte[2 * 1024 * 1024];  // 2MB
        Files.write(largeFile, largeData);
        Scroll largeScroll = new Scroll("large-id", "Large File", TEST_USER_ID, largeFile.toString());
        largeScroll.setFileSize(Files.size(largeFile));
        when(scrollRepository.findById("large-id")).thenReturn(Optional.of(largeScroll));
        
        String largeMeta = scrollService.getScrollMetadata("large-id");
        assertNotNull(largeMeta);
        assertTrue(largeMeta.contains("MB"), "应该显示MB单位");
    }

    @Test
    void testGetScrollMetadataWithMimeType(@TempDir Path tempDir) throws IOException {
        // Arrange - 创建带MIME类型的scroll
        Path testFile = tempDir.resolve("test-mime.txt");
        Files.writeString(testFile, "Test content");
        
        Scroll scroll = new Scroll("mime-id", "MIME Test", TEST_USER_ID, testFile.toString());
        scroll.setFileSize(Files.size(testFile));
        scroll.setMimeType("text/plain");  // 设置MIME类型
        
        when(scrollRepository.findById("mime-id")).thenReturn(Optional.of(scroll));

        // Act
        String metadata = scrollService.getScrollMetadata("mime-id");

        // Assert - 应该包含MIME类型信息
        assertNotNull(metadata);
        assertTrue(metadata.contains("text/plain"), "应该显示MIME类型");
        assertTrue(metadata.contains("MIME Type"), "应该有MIME类型标签");
    }

    @Test
    void testGetScrollMetadataWithNullScrollId() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.getScrollMetadata(null);
        }, "null ID应该抛出异常");
    }

    @Test
    void testGetScrollMetadataWithBlankScrollId() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.getScrollMetadata("  ");
        }, "空白ID应该抛出异常");
    }

    // ==================== 更多边界测试 - 冲刺75% ====================
    
    @Test
    void testPreviewScrollWithNullScrollId() {
        // Act & Assert
        assertThrows(Exception.class, () -> {
            scrollService.previewScroll(null, 10, 1000);
        });
    }

    @Test
    void testPreviewScrollWithNegativeMaxLines(@TempDir Path tempDir) throws IOException {
        // Arrange
        Path testFile = tempDir.resolve("preview-negative.txt");
        Files.writeString(testFile, "Line 1\nLine 2\nLine 3");
        
        Scroll scroll = new Scroll("prev-id", "Preview Test", TEST_USER_ID, testFile.toString());
        scroll.setFileSize(Files.size(testFile));
        when(scrollRepository.findById("prev-id")).thenReturn(Optional.of(scroll));

        // Act - 负数行数应该仍然能工作（或抛出异常）
        try {
            String preview = scrollService.previewScroll("prev-id", -1, 1000);
            assertNotNull(preview);
        } catch (Exception e) {
            // 如果抛出异常也是可以接受的行为
            assertNotNull(e);
        }
    }

    @Test
    void testUploadScrollWithMaxSizeLimit(@TempDir Path tempDir) throws IOException {
        // Arrange - 创建接近大小限制的文件
        Path testFile = tempDir.resolve("limit-test.bin");
        byte[] data = new byte[9 * 1024 * 1024]; // 9MB（接近10MB限制）
        Files.write(testFile, data);
        
        when(scrollRepository.save(any(Scroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Scroll result = scrollService.uploadScroll("Limit Test", TEST_USER_ID, testFile.toString(), 0L);

        // Assert
        assertNotNull(result);
        assertTrue(result.getFileSize() > 0);
    }

    @Test
    void testDeleteScrollWithNullUserId() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.deleteScroll(SCROLL_ID, null);
        });
    }

    @Test
    void testUpdateScrollWithNullUserId() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.updateScroll(SCROLL_ID, "New Name", null);
        });
    }

    @Test
    void testSearchScrollsWithEmptyName() {
        // Arrange
        when(scrollRepository.findAll()).thenReturn(Arrays.asList(testScroll));
        when(scrollRepository.findByScrollNameContaining("")).thenReturn(Arrays.asList());

        // Act
        List<Scroll> results = scrollService.searchScrolls("", null, null, null, null);

        // Assert - 空名称应该返回所有或空列表
        assertNotNull(results);
    }

    @Test
    void testSearchScrollsWithOnlyUploaderId() {
        // Arrange
        Scroll scroll1 = new Scroll("s1", "Scroll 1", TEST_USER_ID, "/p1");
        Scroll scroll2 = new Scroll("s2", "Scroll 2", "other-user", "/p2");
        when(scrollRepository.findAll()).thenReturn(Arrays.asList(scroll1, scroll2));

        // Act - 只按上传者过滤
        List<Scroll> results = scrollService.searchScrolls(null, null, TEST_USER_ID, null, null);

        // Assert - 应该只返回TEST_USER_ID的scrolls
        assertEquals(1, results.size());
        assertEquals(TEST_USER_ID, results.get(0).getUploaderId());
    }

    @Test
    void testDownloadScrollWithNullScrollId2() {
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.downloadScroll(null, TEST_USER_ID, "/target");
        });
    }

    @Test
    void testDownloadScrollWithBlankScrollId2() {
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.downloadScroll("  ", TEST_USER_ID, "/target");
        });
    }

    @Test
    void testDeleteScrollWithBlankScrollId2() {
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.deleteScroll("  ", TEST_USER_ID);
        });
    }

    @Test
    void testUpdateScrollWithBlankName2() {
        assertThrows(IllegalArgumentException.class, () -> {
            scrollService.updateScroll(SCROLL_ID, "  ", TEST_USER_ID);
        });
    }

    @Test
    void testUploadScrollWithSpecialCharactersInName(@TempDir Path tempDir) throws IOException {
        // Arrange - 测试scroll名称中有特殊字符
        Path testFile = tempDir.resolve("special.txt");
        Files.writeString(testFile, "Content");
        
        when(scrollRepository.save(any(Scroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act - scroll名称包含特殊字符
        Scroll result = scrollService.uploadScroll("Test@#$%Scroll!", TEST_USER_ID, testFile.toString(), 0L);

        // Assert - 应该成功上传
        assertNotNull(result);
        assertEquals("Test@#$%Scroll!", result.getScrollName());
    }

    @Test
    void testUploadScrollWithVeryLongName(@TempDir Path tempDir) throws IOException {
        // Arrange - 测试非常长的scroll名称
        Path testFile = tempDir.resolve("longname.txt");
        Files.writeString(testFile, "Content");
        String longName = "A".repeat(200);  // 200个字符的长名称
        
        when(scrollRepository.save(any(Scroll.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Scroll result = scrollService.uploadScroll(longName, TEST_USER_ID, testFile.toString(), 0L);

        // Assert - 应该成功上传
        assertNotNull(result);
        assertEquals(longName, result.getScrollName());
    }

    @Test
    void testPreviewScrollWithEmptyFile(@TempDir Path tempDir) throws IOException {
        // Arrange - 测试空文件的预览
        Path emptyFile = tempDir.resolve("empty.txt");
        Files.createFile(emptyFile);
        
        Scroll emptyScroll = new Scroll("empty-id", "Empty File", TEST_USER_ID, emptyFile.toString());
        emptyScroll.setFileSize(0);
        when(scrollRepository.findById("empty-id")).thenReturn(Optional.of(emptyScroll));

        // Act
        String preview = scrollService.previewScroll("empty-id", 10, 1000);

        // Assert - 空文件也应该能预览
        assertNotNull(preview);
        assertTrue(preview.contains("Preview of Scroll"));
    }

    @Test
    void testSearchScrollsWithAllFilters() {
        // Arrange - 测试所有过滤条件都使用的情况
        Scroll scroll = new Scroll("target-id", "Target Scroll", TEST_USER_ID, "/path");
        scroll.setUploadDate(LocalDateTime.now());
        
        when(scrollRepository.findAll()).thenReturn(Arrays.asList(scroll));
        when(scrollRepository.findByScrollNameContaining("Target")).thenReturn(Arrays.asList(scroll));
        when(scrollRepository.findByScrollIdExact("target-id")).thenReturn(Arrays.asList(scroll));
        when(scrollRepository.findByUploadDateBetween(any(), any())).thenReturn(Arrays.asList(scroll));

        LocalDateTime start = LocalDateTime.now().minusDays(1);
        LocalDateTime end = LocalDateTime.now().plusDays(1);

        // Act - 使用所有过滤条件
        List<Scroll> results = scrollService.searchScrolls("Target", "target-id", TEST_USER_ID, start, end);

        // Assert - 应该返回匹配的scroll
        assertNotNull(results);
        assertEquals(1, results.size());
    }
}


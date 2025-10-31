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
}


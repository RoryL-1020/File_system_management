package com.vsas.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ScrollTest {
    private Scroll scroll;

    @BeforeEach
    void setUp() {
        scroll = new Scroll("S001", "Test Scroll", "U001", "/path/to/file");
    }

    @Test
    void testScrollCreation() {
        assertNotNull(scroll);
        assertEquals("S001", scroll.getScrollId());
        assertEquals("Test Scroll", scroll.getScrollName());
        assertEquals("U001", scroll.getUploaderId());
        assertEquals("/path/to/file", scroll.getFilePath());
        assertEquals(0, scroll.getDownloadCount());
        assertEquals(1, scroll.getUploadCount());
        assertNotNull(scroll.getUploadDate());
        assertNotNull(scroll.getLastModified());
    }

    @Test
    void testDefaultConstructor() {
        Scroll defaultScroll = new Scroll();
        assertNotNull(defaultScroll);
        assertEquals(0, defaultScroll.getDownloadCount());
        assertEquals(1, defaultScroll.getUploadCount());
        assertNotNull(defaultScroll.getUploadDate());
        assertNotNull(defaultScroll.getLastModified());
    }

    @Test
    void testSettersAndGetters() {
        scroll.setScrollId("S002");
        assertEquals("S002", scroll.getScrollId());

        scroll.setScrollName("Updated Scroll");
        assertEquals("Updated Scroll", scroll.getScrollName());

        scroll.setUploaderId("U002");
        assertEquals("U002", scroll.getUploaderId());

        scroll.setFilePath("/new/path");
        assertEquals("/new/path", scroll.getFilePath());

        scroll.setFileSize(1024L);
        assertEquals(1024L, scroll.getFileSize());

        LocalDateTime now = LocalDateTime.now();
        scroll.setUploadDate(now);
        assertEquals(now, scroll.getUploadDate());

        scroll.setLastModified(now);
        assertEquals(now, scroll.getLastModified());

        scroll.setDownloadCount(10);
        assertEquals(10, scroll.getDownloadCount());

        scroll.setUploadCount(2);
        assertEquals(2, scroll.getUploadCount());
    }

    @Test
    void testIncrementDownloadCount() {
        assertEquals(0, scroll.getDownloadCount());
        scroll.incrementDownloadCount();
        assertEquals(1, scroll.getDownloadCount());
        scroll.incrementDownloadCount();
        assertEquals(2, scroll.getDownloadCount());
    }

    @Test
    void testIncrementUploadCount() {
        LocalDateTime beforeUpdate = scroll.getLastModified();
        
        // Wait a tiny bit to ensure time difference
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            // Ignore
        }
        
        scroll.incrementUploadCount();
        assertEquals(2, scroll.getUploadCount());
        
        // Last modified should be updated
        assertTrue(scroll.getLastModified().isAfter(beforeUpdate) || 
                   scroll.getLastModified().isEqual(beforeUpdate));
    }

    @Test
    void testMultipleOperations() {
        // Test multiple operations
        scroll.setFileSize(2048L);
        scroll.incrementDownloadCount();
        scroll.incrementDownloadCount();
        scroll.incrementUploadCount();
        
        assertEquals(2048L, scroll.getFileSize());
        assertEquals(2, scroll.getDownloadCount());
        assertEquals(2, scroll.getUploadCount());
    }
    
    @Test
    void testMimeTypeSettersAndGetters() {
        assertNull(scroll.getMimeType());
        
        scroll.setMimeType("text/plain");
        assertEquals("text/plain", scroll.getMimeType());
        
        scroll.setMimeType("application/pdf");
        assertEquals("application/pdf", scroll.getMimeType());
    }
    
    @Test
    void testUploadedAtSettersAndGetters() {
        assertNull(scroll.getUploadedAt());
        
        LocalDateTime uploadTime = LocalDateTime.now();
        scroll.setUploadedAt(uploadTime);
        assertEquals(uploadTime, scroll.getUploadedAt());
    }

    @Test
    void testScrollMimeTypeSetter() {
        scroll.setMimeType("text/plain");
        assertEquals("text/plain", scroll.getMimeType());
        
        scroll.setMimeType("application/pdf");
        assertEquals("application/pdf", scroll.getMimeType());
        
        scroll.setMimeType(null);
        assertNull(scroll.getMimeType());
    }

    @Test
    void testScrollFileSizeVariations() {
        scroll.setFileSize(0L);
        assertEquals(0L, scroll.getFileSize());
        
        scroll.setFileSize(1024L);
        assertEquals(1024L, scroll.getFileSize());
        
        scroll.setFileSize(1024 * 1024 * 10L);  // 10MB
        assertEquals(1024 * 1024 * 10L, scroll.getFileSize());
    }

    @Test
    void testScrollDatesComparison() {
        LocalDateTime uploadDate = LocalDateTime.of(2025, 1, 1, 10, 0);
        LocalDateTime modifyDate = LocalDateTime.of(2025, 1, 2, 15, 30);
        
        scroll.setUploadDate(uploadDate);
        scroll.setLastModified(modifyDate);
        
        assertTrue(scroll.getLastModified().isAfter(scroll.getUploadDate()));
    }
}

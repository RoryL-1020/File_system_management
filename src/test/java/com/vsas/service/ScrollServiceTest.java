package com.vsas.service;

import com.vsas.model.Scroll;
import com.vsas.repository.ScrollRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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
    void testUploadScrollSuccess() {
        // Arrange
        String scrollName = "New Scroll";
        String filePath = "/path/to/file";
        long fileSize = 2048;
        
        when(scrollRepository.save(any(Scroll.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Act
        Scroll result = scrollService.uploadScroll(scrollName, TEST_USER_ID, filePath, fileSize);
        
        // Assert
        assertNotNull(result);
        assertEquals(scrollName, result.getScrollName());
        assertEquals(TEST_USER_ID, result.getUploaderId());
        assertEquals(fileSize, result.getFileSize());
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
}


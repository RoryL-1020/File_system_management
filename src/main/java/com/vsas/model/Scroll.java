package com.vsas.model;

import java.time.LocalDateTime;

public class Scroll {
    private String scrollId;
    private String scrollName;
    private String uploaderId;
    private String filePath;
    private long fileSize;
    private LocalDateTime uploadDate;
    private LocalDateTime lastModified;
    private int downloadCount;
    private int uploadCount;
    private String mimeType;
    private LocalDateTime uploadedAt;

    public Scroll() {
        this.uploadDate = LocalDateTime.now();
        this.lastModified = LocalDateTime.now();
        this.downloadCount = 0;
        this.uploadCount = 1;
    }

    public Scroll(String scrollId, String scrollName, String uploaderId, String filePath) {
        this();
        this.scrollId = scrollId;
        this.scrollName = scrollName;
        this.uploaderId = uploaderId;
        this.filePath = filePath;
    }

    // Getters and Setters
    public String getScrollId() {
        return scrollId;
    }

    public void setScrollId(String scrollId) {
        this.scrollId = scrollId;
    }

    public String getScrollName() {
        return scrollName;
    }

    public void setScrollName(String scrollName) {
        this.scrollName = scrollName;
    }

    public String getUploaderId() {
        return uploaderId;
    }

    public void setUploaderId(String uploaderId) {
        this.uploaderId = uploaderId;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public LocalDateTime getUploadDate() {
        return uploadDate;
    }

    public void setUploadDate(LocalDateTime uploadDate) {
        this.uploadDate = uploadDate;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    public void setLastModified(LocalDateTime lastModified) {
        this.lastModified = lastModified;
    }

    public int getDownloadCount() {
        return downloadCount;
    }

    public void setDownloadCount(int downloadCount) {
        this.downloadCount = downloadCount;
    }

    public void incrementDownloadCount() {
        this.downloadCount++;
    }

    public int getUploadCount() {
        return uploadCount;
    }

    public void setUploadCount(int uploadCount) {
        this.uploadCount = uploadCount;
    }

    public String getMimeType() { return mimeType; }

    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }

    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }


    public void incrementUploadCount() {
        this.uploadCount++;
        this.lastModified = LocalDateTime.now();
    }
}

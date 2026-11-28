package com.connectly.common.storage;

public class StoredFile {
    private final String fileName;
    private final String url;
    private final String contentType;
    private final long size;

    public StoredFile(String fileName, String url, String contentType, long size) {
        this.fileName = fileName;
        this.url = url;
        this.contentType = contentType;
        this.size = size;
    }
    public String getFileName() { return fileName; }
    public String getUrl() { return url; }
    public String getContentType() { return contentType; }
    public long getSize() { return size; }
}

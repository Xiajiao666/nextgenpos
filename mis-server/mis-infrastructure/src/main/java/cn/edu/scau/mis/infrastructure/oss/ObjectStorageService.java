package cn.edu.scau.mis.infrastructure.oss;

import java.io.InputStream;

public interface ObjectStorageService {
    StoredObject upload(String objectKey, InputStream input, String contentType, long size);
    void delete(String objectKey);
    String publicUrl(String objectKey);
    record StoredObject(String objectKey, String url) {}
}

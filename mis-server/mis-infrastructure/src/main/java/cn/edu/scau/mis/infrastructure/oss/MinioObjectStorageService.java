package cn.edu.scau.mis.infrastructure.oss;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;
import java.io.InputStream;

@ConfigurationProperties(prefix = "storage.minio")
record MinioStorageProperties(String endpoint, String accessKey, String secretKey, String bucket, String publicBaseUrl) {}

@Configuration
@ConditionalOnProperty(name = "storage.provider", havingValue = "minio")
class MinioConfiguration {
    @Bean MinioStorageProperties minioStorageProperties(org.springframework.core.env.Environment env) {
        return new MinioStorageProperties(env.getProperty("storage.minio.endpoint"), env.getProperty("storage.minio.access-key"), env.getProperty("storage.minio.secret-key"), env.getProperty("storage.minio.bucket"), env.getProperty("storage.minio.public-base-url"));
    }
    @Bean MinioClient minioClient(MinioStorageProperties p) {
        return MinioClient.builder().endpoint(p.endpoint()).credentials(p.accessKey(), p.secretKey()).build();
    }
}

@Service
@ConditionalOnProperty(name = "storage.provider", havingValue = "minio")
class MinioObjectStorageService implements ObjectStorageService {
    private final MinioClient client; private final MinioStorageProperties properties;
    MinioObjectStorageService(MinioClient client, MinioStorageProperties properties) { this.client = client; this.properties = properties; }
    @Override public StoredObject upload(String key, InputStream input, String type, long size) {
        try {
            client.putObject(PutObjectArgs.builder().bucket(properties.bucket()).object(key).stream(input, size, -1).contentType(type).build());
            return new StoredObject(key, publicUrl(key));
        } catch (Exception e) { throw new IllegalStateException("对象存储上传失败", e); }
    }
    @Override public void delete(String key) {
        try { client.removeObject(RemoveObjectArgs.builder().bucket(properties.bucket()).object(key).build()); }
        catch (Exception e) { throw new IllegalStateException("对象存储删除失败", e); }
    }
    @Override public String publicUrl(String key) { return properties.publicBaseUrl().replaceAll("/$", "") + "/" + properties.bucket() + "/" + key; }
}

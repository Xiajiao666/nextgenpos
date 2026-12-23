package cn.edu.scau.mis.infrastructure.oss;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
@Service
@ConditionalOnProperty(name="storage.provider", havingValue="local", matchIfMissing=true)
class LocalObjectStorageService implements ObjectStorageService {
    private final Path root;
    LocalObjectStorageService(@Value("${storage.local-root:./data/objects}") String configuredRoot){this.root=Path.of(configuredRoot).toAbsolutePath().normalize();}
    @Override public StoredObject upload(String key, InputStream input, String contentType, long size) {
        try { Path target=root.resolve(key).normalize(); if(!target.startsWith(root)) throw new IllegalArgumentException("invalid object key"); Files.createDirectories(target.getParent()); Files.copy(input,target,StandardCopyOption.REPLACE_EXISTING); return new StoredObject(key,"/objects/"+key); }
        catch(IOException e){throw new IllegalStateException("local object write failed",e);}
    }
    @Override public void delete(String key){try{Files.deleteIfExists(root.resolve(key).normalize());}catch(IOException e){throw new IllegalStateException(e);}}
    @Override public String publicUrl(String key){return "/objects/"+key;}
}

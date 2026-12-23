package cn.edu.scau.mis;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.nio.file.Path;
@Configuration public class LocalObjectWebConfiguration implements WebMvcConfigurer {
 private final Path root;
 public LocalObjectWebConfiguration(@Value("${storage.local-root:./data/objects}") String configuredRoot){root=Path.of(configuredRoot).toAbsolutePath().normalize();}
 @Override public void addResourceHandlers(ResourceHandlerRegistry registry){registry.addResourceHandler("/objects/**").addResourceLocations(root.toUri().toString());}
}

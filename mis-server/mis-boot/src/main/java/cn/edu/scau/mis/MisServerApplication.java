package cn.edu.scau.mis;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication(scanBasePackages="cn.edu.scau.mis")
@MapperScan(basePackages="cn.edu.scau.mis", annotationClass=org.apache.ibatis.annotations.Mapper.class)
public class MisServerApplication { public static void main(String[] args){SpringApplication.run(MisServerApplication.class,args);} }


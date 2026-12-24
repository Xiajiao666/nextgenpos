package com.nextgenpos.posflow.config;

import com.nextgenpos.posflow.domain.Product;
import com.nextgenpos.posflow.repo.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * H2 内存库种子商品（编号与 s02/s03 笔记截图中的 P1001-P1007 保持连续一致，
 * 另补几款饮料/速食以便收银演示）。
 */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedProducts(ProductRepository repo) {
        return args -> {
            if (repo.count() > 0) {
                return;
            }
            repo.save(new Product("P1001", "可口可乐 330ml", "饮料", new BigDecimal("2.50"), 120));
            repo.save(new Product("P1002", "乐事原味薯片", "零食", new BigDecimal("6.50"), 60));
            repo.save(new Product("P1003", "康师傅红烧牛肉面", "速食", new BigDecimal("4.50"), 48));
            repo.save(new Product("P1004", "伊利纯牛奶 250ml", "乳品", new BigDecimal("3.50"), 80));
            repo.save(new Product("P1005", "奥利奥夹心饼干", "零食", new BigDecimal("8.90"), 36));
            repo.save(new Product("P1006", "清风手帕纸", "日用品", new BigDecimal("5.90"), 40));
            repo.save(new Product("P1007", "蓝色圆珠笔", "文具", new BigDecimal("4.50"), 25));
            repo.save(new Product("P1008", "晨光 A5 笔记本", "文具", new BigDecimal("6.00"), 30));
            repo.save(new Product("P1009", "农夫山泉 550ml", "饮料", new BigDecimal("2.00"), 200));
            repo.save(new Product("P1010", "绿箭薄荷口香糖", "零食", new BigDecimal("9.90"), 22));
        };
    }
}

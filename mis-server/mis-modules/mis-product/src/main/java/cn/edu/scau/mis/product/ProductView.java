package cn.edu.scau.mis.product;
import java.math.BigDecimal;
public record ProductView(Long id, String itemId, String name, Long categoryId, BigDecimal price, Integer stock, String mainImageKey, String mainImageUrl) {
    static ProductView from(Product p) { return new ProductView(p.getId(),p.getItemId(),p.getName(),p.getCategoryId(),p.getPrice(),p.getStock(),p.getMainImageKey(),p.getMainImageUrl()); }
}

package cn.edu.scau.mis.product;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record ProductRequest(@NotBlank String itemId, @NotBlank String name, @NotNull Long categoryId, @NotNull @DecimalMin("0.00") BigDecimal price, @NotNull @Min(0) Integer stock, String mainImageKey, String mainImageUrl) {}

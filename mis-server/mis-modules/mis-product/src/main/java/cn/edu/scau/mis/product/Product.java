package cn.edu.scau.mis.product;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String itemId;
    private String name;
    private Long categoryId;
    private BigDecimal price;
    private Integer stock;
    private String mainImageKey;
    private String mainImageUrl;
    private LocalDateTime createdAt;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getItemId(){return itemId;} public void setItemId(String v){itemId=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public Long getCategoryId(){return categoryId;} public void setCategoryId(Long v){categoryId=v;}
    public BigDecimal getPrice(){return price;} public void setPrice(BigDecimal v){price=v;}
    public Integer getStock(){return stock;} public void setStock(Integer v){stock=v;}
    public String getMainImageKey(){return mainImageKey;} public void setMainImageKey(String v){mainImageKey=v;}
    public String getMainImageUrl(){return mainImageUrl;} public void setMainImageUrl(String v){mainImageUrl=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}

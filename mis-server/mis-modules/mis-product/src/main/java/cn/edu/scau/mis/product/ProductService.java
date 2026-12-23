package cn.edu.scau.mis.product;
import cn.edu.scau.mis.common.BusinessException;
import cn.edu.scau.mis.infrastructure.oss.ObjectStorageService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class ProductService {
    private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;
    private final ProductMapper mapper; private final ObjectStorageService storage;
    public ProductService(ProductMapper mapper, ObjectStorageService storage) { this.mapper=mapper; this.storage=storage; }
    public Page<ProductView> page(long current, long size, String keyword, Long categoryId) {
        if (current < 1 || size < 1 || size > 100) throw new BusinessException(400, "分页参数无效");
        LambdaQueryWrapper<Product> q=Wrappers.lambdaQuery();
        q.like(keyword != null && !keyword.isBlank(), Product::getName, keyword)
         .eq(categoryId != null, Product::getCategoryId, categoryId)
         .orderByDesc(Product::getCreatedAt);
        Page<Product> source=mapper.selectPage(new Page<>(current,size),q);
        Page<ProductView> result=new Page<>(source.getCurrent(),source.getSize(),source.getTotal());
        result.setRecords(source.getRecords().stream().map(ProductView::from).toList()); return result;
    }
    public ProductView save(ProductRequest r) {
        Product p=new Product(); p.setItemId(r.itemId());p.setName(r.name());p.setCategoryId(r.categoryId());p.setPrice(r.price());p.setStock(r.stock());p.setMainImageKey(r.mainImageKey());p.setMainImageUrl(r.mainImageUrl());
        if(r.mainImageKey()==null && r.mainImageUrl()!=null) throw new BusinessException(400,"图片URL与对象键必须同时管理");
        mapper.insert(p); return ProductView.from(p);
    }
    public ProductView update(long id, ProductRequest r) {
        Product p=mapper.selectById(id); if(p==null) throw new BusinessException(404,"商品不存在");
        p.setItemId(r.itemId());p.setName(r.name());p.setCategoryId(r.categoryId());p.setPrice(r.price());p.setStock(r.stock());p.setMainImageKey(r.mainImageKey());p.setMainImageUrl(r.mainImageUrl());mapper.updateById(p);return ProductView.from(p);
    }
    public void delete(long id) { if(mapper.deleteById(id)==0) throw new BusinessException(404,"商品不存在"); }
    @Transactional
    public ProductView uploadImage(long id, MultipartFile file) {
        Product p=mapper.selectById(id); if(p==null) throw new BusinessException(404,"商品不存在");
        if(file.isEmpty() || file.getSize()>MAX_IMAGE_BYTES) throw new BusinessException(400,"图片不能为空且不能超过5MB");
        String type=file.getContentType(); if(type==null || !type.matches("image/(jpeg|png|webp)")) throw new BusinessException(400,"仅支持JPEG、PNG或WEBP图片");
        String ext=type.substring("image/".length()); String key=LocalDate.now()+"/"+UUID.randomUUID()+"."+ext;
        try {
            var stored=storage.upload(key,file.getInputStream(),type,file.getSize());
            p.setMainImageKey(stored.objectKey());p.setMainImageUrl(stored.url());mapper.updateById(p);
            return ProductView.from(p);
        } catch(IOException e) { throw new BusinessException(500,"读取上传文件失败"); }
    }
}


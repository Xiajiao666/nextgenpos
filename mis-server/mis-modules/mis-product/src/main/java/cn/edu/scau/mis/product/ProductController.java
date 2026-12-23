package cn.edu.scau.mis.product;
import cn.edu.scau.mis.common.ApiResponse;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
@RestController @RequestMapping("/api/products")
public class ProductController {
 private final ProductService service; public ProductController(ProductService service){this.service=service;}
 @GetMapping public ApiResponse<Page<ProductView>> page(@RequestParam(name="page",defaultValue="1") long page, @RequestParam(name="size",defaultValue="10") long size, @RequestParam(name="keyword",required=false) String keyword, @RequestParam(name="categoryId",required=false) Long categoryId){return ApiResponse.ok(service.page(page,size,keyword,categoryId));}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public ApiResponse<ProductView> save(@Valid @RequestBody ProductRequest request){return ApiResponse.ok(service.save(request));}
 @PutMapping("/{id}") public ApiResponse<ProductView> update(@PathVariable("id") long id,@Valid @RequestBody ProductRequest request){return ApiResponse.ok(service.update(id,request));}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable("id") long id){service.delete(id);}
 @PostMapping("/{id}/image") public ApiResponse<ProductView> image(@PathVariable("id") long id,@RequestParam("file") MultipartFile file){return ApiResponse.ok(service.uploadImage(id,file));}
}


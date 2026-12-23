package cn.edu.scau.mis.system.category;
import cn.edu.scau.mis.common.ApiResponse;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/categories")
public class CategoryController {
 private final CategoryMapper mapper; public CategoryController(CategoryMapper mapper){this.mapper=mapper;}
 @GetMapping public ApiResponse<List<Category>> list(){return ApiResponse.ok(mapper.findAll());}
}

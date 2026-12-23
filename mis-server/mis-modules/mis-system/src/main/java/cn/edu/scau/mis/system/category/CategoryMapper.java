package cn.edu.scau.mis.system.category;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
@Mapper public interface CategoryMapper { List<Category> findAll(); }

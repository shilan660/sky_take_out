package com.sky.mapper;
import com.sky.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import com.sky.dto.CategoryPageQueryDTO;
import com.github.pagehelper.Page;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;
import java.util.List;

@Mapper
public interface CategoryMapper {
  // 新增分类
  @Insert("insert into category(type,name,sort,create_time,update_time,create_user,update_user)" +
          "values(#{type},#{name},#{sort},#{createTime},#{updateTime},#{createUser},#{updateUser})")
  void insert(Category category);

  // 分页查询分类
  Page<Category> pageQuery(CategoryPageQueryDTO categoryPageQueryDTO);

  // 更新分类
  void update(Category category);

  // 根据id查询分类
  @Select("select * from category where id = #{id}")
  Category getById(Long id);

  // 根据id删除分类
  @Delete("delete from category where id = #{id}")
  void delete(Long id);

  // 根据类型查询分类
  @Select("select * from category where type = #{type} order by sort")
  List<Category> list(Integer type);
}

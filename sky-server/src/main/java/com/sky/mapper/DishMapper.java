package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface DishMapper {
  // 新增菜品
  @AutoFill(value = OperationType.INSERT)
  public void insert(Dish dish);

  // 分页查询菜品
  public Page<DishVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);

  // 删除菜品
  public void delete(Long id);
  
  // 删除菜品口味
  public void deleteFlavors(Long id);

  // 根据id查询菜品
  public DishVO selectById(Long id);
  
  // 根据分类id查询菜品
  public List<DishVO> list(Dish dish);
  
  // 修改菜品
  @AutoFill(value = OperationType.UPDATE)
  public void update(Dish dish);

//    根据条件统计菜品数量
    Integer countByMap(Map<String,Object> map);
}

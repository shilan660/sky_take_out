package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishPageVO;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface DishMapper {
  // 新增菜品
  @AutoFill(value = OperationType.INSERT)
  void insert(Dish dish);

// 分页查询菜品
  Page<DishPageVO> pageQuery(DishPageQueryDTO dishPageQueryDTO);

// 删除菜品
  void delete(Long id);

// 根据id查询菜品
  DishVO selectById(Long id);

// 根据分类id查询菜品
  List<DishVO> list(Dish dish);

// 修改菜品
  @AutoFill(value = OperationType.UPDATE)
  void update(Dish dish);

//    根据条件统计菜品数量
  Integer countByMap(Map<String,Object> map);
}

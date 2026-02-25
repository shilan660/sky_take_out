package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;

import java.util.List;

public interface DishService {
  // 新增菜品
  void save(DishDTO dishDTO);

  // 分页查询菜品
  PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO);

  // 删除菜品
  void delete(List<Long> ids);

  // 根据id查询菜品
  DishVO getById(Long id);

  // 根据分类id查询菜品
  List<DishVO> list(Dish dish);

  // 修改菜品
  void update(DishDTO dishDTO);

  // 起售停售菜品
  void updateStatus(Integer status, String id);



}

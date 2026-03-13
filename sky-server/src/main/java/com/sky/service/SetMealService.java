package com.sky.service;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.result.PageResult;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;

import java.util.List;

public interface SetMealService {
// 新增套餐
  void save(SetmealDTO setMealDTO);

// 分页查询套餐
  PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);

// 删除套餐
  void delete(List<Long> ids);

// 套餐起售停售
  void updateStatus(Integer status, Long id);

// 根据id查询套餐
  SetmealVO getById(Long id);

// 根据套餐id查询包含的菜品
  List<DishItemVO> getDishItemById(Long id);

// 根据分类id查询套餐
  List<Setmeal> list(Long categoryId);

// 修改套餐
  void update(SetmealDTO setMealDTO);
}

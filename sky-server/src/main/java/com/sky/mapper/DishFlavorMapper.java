package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DishFlavorMapper {
// 新增菜品口味
    void insertBatch(List<DishFlavor> flavors);

// 获取菜品口味
    List<DishFlavor> selectByDishId(Long dishId);

// 删除菜品口味
    void deleteFlavors(Long id);
}

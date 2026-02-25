package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DishFlavorMapper {
    // 新增菜品口味
    public void insertBatch(List<DishFlavor> flavors);

    // 获取菜品口味
    public List<DishFlavor> selectByDishId(Long dishId);
}

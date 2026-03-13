package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.annotation.AutoFill;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetMealSeparateVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface SetMealMapper {
// 新增套餐
  @AutoFill(value = OperationType.INSERT)
  void insert(Setmeal setMeal);

// 新增套餐菜品
  void insertMealDish(List<SetmealDish> setmealDishList);

// 分页查询套餐
  Page<SetMealSeparateVO> pageQuery(SetmealPageQueryDTO setmealPageQueryDTO);

// 删除套餐
  void delete(Long id);

// 删除套餐菜品
  void deleteMealDish(Long id);

// 更新套餐
  @AutoFill(value = OperationType.UPDATE)
  void update(Setmeal setMeal);

// 根据id查询套餐
  Setmeal selectById(Long id);

// 根据id查询套餐菜品
  List<SetmealDish> selectMealDishById(Long id);

// 根据id查询套餐菜品(用DishItemVO返回)
  List<DishItemVO> selectMealDishByIdReturn(Long id);

//  根据分类id查询套餐
  @Select("select * from setmeal where category_id = #{categoryId}")
  List<Setmeal> selectByCategoryId(Long categoryId);


// 根据分类id查询分类名称
  @Select("select name from category where id = #{id}")
  String getNameById(Long id);

//  根据条件统计套餐数量
  Integer countByMap(Map map);
}

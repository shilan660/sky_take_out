package com.sky.service.impl;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.service.SetMealService;
import org.springframework.stereotype.Service;
import com.sky.mapper.SetMealMapper;
import org.springframework.beans.factory.annotation.Autowired;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.Page;
import com.sky.entity.Setmeal;
import com.sky.vo.SetMealSeparateVO;

import org.apache.ibatis.annotations.Select;
import org.springframework.beans.BeanUtils;
import com.sky.dto.SetmealDTO;
import com.sky.vo.SetmealVO;
import com.sky.entity.SetmealDish;
import java.util.List;
import java.util.ArrayList;

@Service
public class SetMealServicelmpl implements SetMealService {
  @Autowired
  private SetMealMapper setMealMapper;  
  
  // 新增套餐
  @Override
  public void save(SetmealDTO setMealDTO) {
    Setmeal setMeal = new Setmeal();
    List<SetmealDish> setmealDishList = setMealDTO.getSetmealDishes();
    BeanUtils.copyProperties(setMealDTO, setMeal);
    
    setMealMapper.insert(setMeal);
    // 遍历套餐菜品列表，设置套餐id
    setmealDishList.forEach(setmealDish -> setmealDish.setSetmealId((setMeal.getId())));
    setMealMapper.insertMealDish(setmealDishList);
    // setMealDTO.setId(setMeal.getId());
  }

  // 分页查询
  @Override
  public PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO) {
    PageHelper.startPage(setmealPageQueryDTO.getPage(), setmealPageQueryDTO.getPageSize());

    // 分页查询
    Page<SetMealSeparateVO> page = setMealMapper.pageQuery(setmealPageQueryDTO);

    return new PageResult(page.getTotal(), page.getResult());
  }

  // 删除套餐
  @Override
  public void delete(List<Long> ids) {
    ids.forEach(id -> {
      if (id == null) {
        throw new IllegalArgumentException("套餐id不能为空");
      }
      setMealMapper.delete(id);
      setMealMapper.deleteMealDish(id);
    });
  }

  // 套餐起售停售
  @Override
  public void updateStatus(Integer status, Long id) {
    Setmeal setMeal = new Setmeal();
    setMeal.setId(id);
    setMeal.setStatus(status);
    setMealMapper.update(setMeal);
  }

  // 根据id查询套餐
  @Override
  public SetmealVO getById(Long id) {
    Setmeal setMeal = setMealMapper.selectById(id);
    SetmealVO setMealVO = new SetmealVO();
    BeanUtils.copyProperties(setMeal, setMealVO);
    // 查询套餐菜品
    List<SetmealDish> setmealDishList = setMealMapper.selectMealDishById(id);
    setMealVO.setSetmealDishes(setmealDishList);

    // 套餐分类名称
    // 根据分类id查询分类名称
    String categoryName = setMealMapper.getNameById(setMeal.getCategoryId());
    setMealVO.setCategoryName(categoryName);
    return setMealVO;
  }
//  根据分类id查询套餐
  @Override
  public List<Setmeal> list(Long categoryId) {
    return setMealMapper.selectByCategoryId(categoryId);
  }

  // 修改套餐
  @Override
  public void update(SetmealDTO setMealDTO) {
    Setmeal setmeal = new Setmeal();
    BeanUtils.copyProperties(setMealDTO, setmeal);
    setMealMapper.update(setmeal);
    setMealMapper.deleteMealDish(setmeal.getId());
    List<SetmealDish> setmealDishList = setMealDTO.getSetmealDishes();
    setmealDishList.forEach(setmealDish -> setmealDish.setSetmealId(setmeal.getId()));
    setMealMapper.insertMealDish(setmealDishList);
  }
}

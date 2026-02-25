package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@Slf4j
public class DishServicelmpl implements DishService {
  // 新增菜品
  @Autowired
  private DishMapper dishMapper;

  @Autowired
  private DishFlavorMapper dishFlavorMapper;

  @Autowired
  private CategoryMapper categoryMapper;

  @Override
  public void save(DishDTO dishDTO) {
    Dish dish = new Dish();
    List<DishFlavor> flavors = dishDTO.getFlavors();
    BeanUtils.copyProperties(dishDTO, dish);
    // 新增菜品
    dishMapper.insert(dish);
    long dishId = dish.getId();

    // 新增菜品口味
    if (flavors != null && !flavors.isEmpty()) {
      flavors.forEach(flavor -> flavor.setDishId(dishId));
      dishFlavorMapper.insertBatch(flavors);
    }
  }
  // 分页查询菜品
  @Override
  public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
    PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
    Page<DishVO> page = dishMapper.pageQuery(dishPageQueryDTO);
    return new PageResult(page.getTotal(), page.getResult());
  }

  // 删除菜品
  @Override
  public void delete(List<Long> ids) {
    ids.forEach(id -> {
      // TODO 根据id查询菜品信息
      DishVO dishVO = dishMapper.selectById(id);
      if (dishVO == null) {
        throw new IllegalArgumentException("菜品不存在");
      }
      if (dishVO.getStatus() == 1) {
        throw new IllegalArgumentException("菜品已启用，不能删除");
      }
      if (dishVO.getCategoryName() != null) {
        throw new IllegalArgumentException("不能删除系统菜品");
      }
      dishMapper.delete(id);
      dishMapper.deleteFlavors(id);
    });
  }

  // 根据id查询菜品
  @Override
  public DishVO getById(Long id) {
    DishVO dishVO = new DishVO();
    BeanUtils.copyProperties(dishMapper.selectById(id), dishVO);
    // 查询菜品口味
    List<DishFlavor> flavors = dishFlavorMapper.selectByDishId(id);

    dishVO.setFlavors(flavors);
    return dishVO;
  }

  // 根据分类id查询菜品
  @Override
  public List<DishVO> list(Dish dish) {
    List<DishVO> dishVOList = dishMapper.list(dish);
    for (DishVO dishVO : dishVOList) {
      dishVO.setFlavors(dishFlavorMapper.selectByDishId(dishVO.getId()));
      dishVO.setCategoryName(categoryMapper.getNameById(dishVO.getCategoryId()));
    }
    return dishVOList;
  }

  // 修改菜品
  @Override
  public void update(DishDTO dishDTO) {
    Dish dish = new Dish();
    BeanUtils.copyProperties(dishDTO, dish);
    dishMapper.update(dish);
    // 删除原有的口味
    // TODO 修改菜品口味
    dishMapper.deleteFlavors(dishDTO.getId());
    // 新增新的口味
    List<DishFlavor> flavors = dishDTO.getFlavors();
    if (flavors != null && !flavors.isEmpty()) {
      flavors.forEach(flavor -> flavor.setDishId(dishDTO.getId()));
      dishFlavorMapper.insertBatch(flavors);
    }
  }
  
  // 起售停售菜品
  @Override
  public void updateStatus(Integer status, String id) {
    Dish dish = new Dish();
    dish.setStatus(status);
    dish.setId(Long.valueOf(id));
    dishMapper.update(dish);
  }
}

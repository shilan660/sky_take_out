package com.sky.controller.admin;

import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/admin/dish")
@Slf4j
public class DishController {
  @Autowired
  private DishService dishService;

  @Autowired
  private RedisTemplate<String, Object> redisTemplate;
  // 新增菜品
  @PostMapping
  public Result<String> save(@RequestBody DishDTO dishDTO) {
    log.info("新增菜品：{}", dishDTO);
    dishService.save(dishDTO);
    // 删除缓存
    deleteCache("dish_" + dishDTO.getCategoryId());
    return Result.success("新增菜品成功");
  }

  // 分页查询菜品
  @GetMapping("/page")
  public Result<PageResult> page(DishPageQueryDTO dishPageQueryDTO) {
    PageResult pageResult = dishService.pageQuery(dishPageQueryDTO);
    return Result.success(pageResult);
  }

  // 批量删除菜品
  @DeleteMapping
  public Result<Void> delete(@RequestParam("ids") List<Long> ids) {
    dishService.delete(ids);
    // 删除缓存
    deleteCache("dish_*");
    return Result.success();
  }

  // 根据id查询菜品
  @GetMapping("/{id}")
  public Result<DishVO> getById(@PathVariable("id") Long id) {
    DishVO dishVO = dishService.getById(id);
    return Result.success(dishVO);
  }

  // 根据分类id查询菜品
  @GetMapping("/list")
  public Result<List<DishVO>> list(@RequestParam("categoryId") String categoryId) {
    String key = "dish_" + categoryId;
    List<DishVO> dishVOList= (List<DishVO>) redisTemplate.opsForValue().get(key);
//    List<DishVO> dishVOList = dishService.list(Long.valueOf(categoryId));
    if (dishVOList != null) {
      return Result.success(dishVOList);
    }
    Dish dish = new Dish();
    dish.setCategoryId(Long.valueOf(categoryId));
    dish.setStatus(StatusConstant.ENABLE);
    // 从数据库中查询
    dishVOList = dishService.list(dish);
    // 缓存到redis中
    redisTemplate.opsForValue().set(key, dishVOList);
    return Result.success(dishVOList);
  }

  // 修改菜品
  @PutMapping()
  public Result<Void> update(@RequestBody DishDTO dishDTO) {
    redisTemplate.delete("dish_" + dishDTO.getCategoryId());
    dishService.update(dishDTO);
    // 删除缓存
    deleteCache("dish_" + dishDTO.getCategoryId());
    return Result.success();
  }

  // 起售停售菜品
  @PostMapping("/status/{status}")
  public Result<Void> updateStatus(@PathVariable("status") Integer status, @RequestParam String id) {
    dishService.updateStatus(status, id);
    deleteCache("dish_*");
    return Result.success();
  }

  private void deleteCache(String pattern) {
    Set<String> keys = redisTemplate.keys(pattern);
    redisTemplate.delete(keys);
  }
}

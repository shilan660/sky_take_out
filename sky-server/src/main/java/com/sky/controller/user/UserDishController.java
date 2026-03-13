package com.sky.controller.user;

import com.sky.constant.StatusConstant;
import com.sky.entity.Dish;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/user/dish")
public class UserDishController {
    private final DishService dishService;
    private final RedisTemplate<String, Object> redisTemplate;

//    根据分类id查询菜品
    @GetMapping("/list")
    public Result<List<DishVO>> getDishListByCategoryId(@RequestParam String categoryId) {
//        Dish dish = new Dish();
//        dish.setCategoryId(categoryId);
//        dish.setStatus(StatusConstant.ENABLE);
//        List<DishVO> dishList = dishService.list(dish);
//        return Result.success(dishList);

//        先看redis里有没有,没有就从数据库中查询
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
}

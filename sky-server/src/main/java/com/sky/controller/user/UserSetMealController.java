package com.sky.controller.user;


import com.sky.entity.Setmeal;
import com.sky.result.Result;
import com.sky.service.SetMealService;
import com.sky.vo.DishItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user/setmeal")
@RequiredArgsConstructor
public class UserSetMealController {
    private final SetMealService setMealService;

//    根据分类id查询套餐
    @GetMapping("/list")
    @Cacheable(cacheNames = "setMealCache", key = "#categoryId")
    public Result<List<Setmeal>> list(Long categoryId) {
        List<Setmeal> setmealList = setMealService.list(categoryId);
        return Result.success(setmealList);
    }

//    根据套餐id查询包含的菜品
    @GetMapping("/dish/{id}")
    @Cacheable(cacheNames = "setMealCache", key = "#id")
    public Result<List<DishItemVO>> getDishItem(@PathVariable String id) {
        List<DishItemVO> dishItemVOList = setMealService.getDishItemById(Long.valueOf(id));
        return Result.success(dishItemVOList);
    }
}

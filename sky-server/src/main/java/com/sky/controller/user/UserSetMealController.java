package com.sky.controller.user;


import com.sky.entity.Setmeal;
import com.sky.result.Result;
import com.sky.service.SetMealService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user/setmeal")
public class UserSetMealController {
    @Autowired
    private SetMealService setMealService;
//    根据分类id查询套餐
    @GetMapping("/list")
    @Cacheable(cacheNames = "setMealCache", key = "#categoryId")
    public Result<List<Setmeal>> list(Long categoryId){
        List<Setmeal> setmealList = setMealService.list(categoryId);
        return Result.success(setmealList);
    }

}

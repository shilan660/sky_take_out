package com.sky.controller.user;

import com.sky.entity.Category;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user/category")
public class UserCategoryController {
    @Autowired
    private CategoryService categoryService;
//    条件查询
//    @GetMapping("/list")
//    public Result<List<Category>> getAllCategories(@RequestParam String type) {
//        List<Category> categoryList = categoryService.list(Integer.parseInt(type));
//        return Result.success(categoryList);
//    }

    @GetMapping("/list")
    public Result<List<Category>> getAllCategories() {
        List<Category> categoryList = categoryService.selectAllCategory();
        return Result.success(categoryList);
    }

}

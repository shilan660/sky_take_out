package com.sky.controller.user;

import com.sky.entity.Category;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/user/category")
public class UserCategoryController {
    private final CategoryService categoryService;
//    条件查询
    @GetMapping("/list")
    public Result<List<Category>> getAllCategories() {
        List<Category> categoryList = categoryService.selectAllCategory();
        return Result.success(categoryList);
    }
//    如果需要条件查询,可以参考以下代码
//    @GetMapping("/list")
//    public Result<List<Category>> getAllCategories(@RequestParam Integer type) {
//        List<Category> categoryList = categoryService.selectAllCategory(type);
//        return Result.success(categoryList);
//    }

}

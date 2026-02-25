package com.sky.controller.admin;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.entity.Category;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 地址簿管理
 */
@RestController
@RequestMapping("/admin/category")
@Slf4j
public class CategoryController {
  @Autowired
  private CategoryService categoryService;

  @Autowired
  private JwtProperties jwtProperties;

  // 添加分类内容
  @PostMapping
  public Result<Void> Save(@RequestBody CategoryDTO categoryDTO) {
    categoryService.Save(categoryDTO);
    return Result.success();
  }

  // 分类分页查询
  @GetMapping("/page")
  public Result<PageResult> page(CategoryPageQueryDTO categoryPageQueryDTO) {
    PageResult pageResult = categoryService.page(categoryPageQueryDTO);
    return Result.success(pageResult);
  }

  // 启用禁用分类
  @PostMapping("/status/{status}")
  public Result<Category> updateStatus(@PathVariable Integer status, Long id) {
    categoryService.updateStatus(status, id);
    return Result.success();
  }

  // 根据id删除分类
  @DeleteMapping()
  public Result<Void> delete(Long id) {
    categoryService.delete(id);
    return Result.success();
  }

  // 修改分类
  @PutMapping()
  public Result<Void> update(@RequestBody CategoryDTO categoryDTO) {
    categoryService.update(categoryDTO);
    return Result.success();
  }

  // 根据类型查询分类
  @GetMapping("/list")
  public Result<List<Category>> list(Integer type) {
    List<Category> list = categoryService.list(type);
    return Result.success(list);
  }


}

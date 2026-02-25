package com.sky.service;

import com.sky.dto.CategoryDTO;
import com.sky.dto.CategoryPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.entity.Category;

import java.util.List;

public interface CategoryService {
    
    // 新增分类
    void Save(CategoryDTO categoryDTO);

    // 分页查询分类
    PageResult page(CategoryPageQueryDTO categoryPageQueryDTO);

    // 启用禁用分类
    void updateStatus(Integer status, Long id);

    // 根据id删除分类
    void delete(Long id);

    // 修改分类
    void update(CategoryDTO categoryDTO);

    // 根据类型查询分类
    List<Category> list(Integer type);

//    获取分类名称
    String getNameById(Long id);

//    查询全部分类
     List<Category> selectAllCategory();


}

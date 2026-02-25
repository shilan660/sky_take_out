package com.sky.controller.admin;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import com.sky.result.PageResult;
import com.sky.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.service.SetMealService;
import com.sky.dto.SetmealDTO;
import java.util.List;
import com.sky.vo.SetmealVO;

@RestController
@RequestMapping("/admin/setmeal")
@Slf4j
public class SetMealController {
  // TODO 调试接口
  // 分页查询
  @Autowired
  private SetMealService setMealService;

  @GetMapping("/page")
  public Result<PageResult> pageQuery(SetmealPageQueryDTO setmealPageQueryDTO) {
    PageResult pageResult = setMealService.pageQuery(setmealPageQueryDTO);
    return Result.success(pageResult);
  }

  // 新增套餐
  @PostMapping
  public Result<Void> save(@RequestBody SetmealDTO setMealDTO) {
    setMealService.save(setMealDTO);
    return Result.success();
  }

  // 删除套餐
  @DeleteMapping
  public Result<Void> delete(@RequestParam List<Long> ids) {
    setMealService.delete(ids);
    return Result.success();
  }

  // 套餐起售停售
  @PostMapping("/status/{status}")
  public Result<Void> updateStatus(@PathVariable String status, @RequestParam String id) {
    setMealService.updateStatus(Integer.parseInt(status), Long.parseLong(id));
    return Result.success();
  }

  // 根据id查询套餐
  @GetMapping("/{id}")
  public Result<SetmealVO> getById(@PathVariable Long id) {
    SetmealVO setMealVO = setMealService.getById(id);
    return Result.success(setMealVO);
  }

  // 修改套餐
  @PutMapping
  public Result<Void> update(@RequestBody SetmealDTO setMealDTO) {
    setMealService.update(setMealDTO);
    return Result.success();
  }
}

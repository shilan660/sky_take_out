package com.sky.controller.admin;

import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Employee;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.EmployeeService;
import com.sky.vo.EmployeeLoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
/**
 * 员工管理
 */
@RestController
@RequestMapping("/admin/employee")
@RequiredArgsConstructor
@Slf4j
public class EmployeeController {

    private final EmployeeService employeeService;
    private final JwtProperties jwtProperties;

//    员工登录
    @PostMapping("/login")
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) {
        log.info("员工登录：{}", employeeLoginDTO);
        EmployeeLoginVO employeeLoginVO = employeeService.login(employeeLoginDTO);
        return Result.success(employeeLoginVO);
    }

//    退出登录
    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success();
    }

//    修改密码
    @PutMapping("editPassword")
    public Result<Void> editPassword(@RequestBody PasswordEditDTO passwordEditDTO) {
        employeeService.editPassword(passwordEditDTO);
        return Result.success();
    }

//    新增员工
    @PostMapping
    public Result<Employee> save(@RequestBody EmployeeDTO employeeDTO) {
        Employee employee = employeeService.save(employeeDTO);
        return Result.success(employee);
    }
    
//    分页查询员工
    @GetMapping("/page")
    public Result<PageResult> page(EmployeePageQueryDTO employeePageQueryDTO) {
        log.info("分页查询员工：{}", employeePageQueryDTO);
        PageResult pageResult = employeeService.page(employeePageQueryDTO);
        return Result.success(pageResult);
        
    }

//    更新员工状态(启用/禁用)
    @PostMapping("/status/{status}")
    public Result<Employee> updateStatus(@PathVariable Integer status, Long id) {
        log.info("更新员工状态：{}，{}", status, id);
        employeeService.updateStatus(status, id);
        return Result.success();
    }

//    根据id查询员工
    @GetMapping("/{id}")
    public Result<Employee> getById(@PathVariable Long id) {
        log.info("根据id查询员工：{}", id);
        Employee employee = employeeService.getUserMessage(Employee.builder().id(id).build());
        if (employee == null) {
            return Result.error("员工不存在");
        }
        employee.setPassword("123456");
        return Result.success(employee);
    }
    
//    编辑员工信息
    @PutMapping
    public Result<Void> updateUserMessage(@RequestBody EmployeeDTO employeeDTO) {
        employeeService.updateUserMessage(employeeDTO);
        return Result.success();
    }
}

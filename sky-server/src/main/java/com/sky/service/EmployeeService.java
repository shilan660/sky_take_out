package com.sky.service;

import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Employee;
import com.sky.result.PageResult;
import com.sky.vo.EmployeeLoginVO;


public interface EmployeeService {

//    员工登录
    EmployeeLoginVO login(EmployeeLoginDTO employeeLoginDTO);

//    新增员工
    Employee save(EmployeeDTO employeeDTO);

//    分页查询员工
    PageResult page(EmployeePageQueryDTO employeePageQueryDTO);

//    修改密码
    void editPassword(PasswordEditDTO passwordEditDTO);

//    更新员工状态
    void updateStatus(Integer status, Long id);

//    更新员工信息
    void updateUserMessage(EmployeeDTO employeeDTO);

//    查询员工信息
    Employee getUserMessage(Employee employee);
}

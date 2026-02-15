package com.sky.service;

import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.entity.Employee;
import com.sky.result.PageResult;
import com.sky.dto.EmployeePageQueryDTO;
import org.apache.ibatis.annotations.Select;
import com.github.pagehelper.PageHelper;



public interface EmployeeService {

    /**
     * 员工登录
     * @param employeeLoginDTO
     * @return
     */
    Employee login(EmployeeLoginDTO employeeLoginDTO);

    /**
     * 新增员工
     * @param employee
     */
    void save(EmployeeDTO employeeDTO);

    /**
     * 分页查询员工
     * @param employeePageQueryDTO
     * @return
     */
    // @Select("select * from employee limit {page} 10")


    public PageResult page(EmployeePageQueryDTO employeePageQueryDTO);

    // 更新员工状态
    void updateStatus(Integer status, Long id);

    // 根据id查询员工
    Employee getById(Long id);

    // 更新员工信息
    void update_usermessage(EmployeeDTO employeeDTO);
}

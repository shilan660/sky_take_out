package com.sky.service.impl;

import com.github.pagehelper.PageHelper;
import com.sky.constant.JwtClaimsConstant;
import com.sky.constant.MessageConstant;
import com.sky.constant.PasswordConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.BaseException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.service.EmployeeService;
import com.sky.utils.JwtUtil;
import com.sky.vo.EmployeeLoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeMapper employeeMapper;
    private final JwtProperties jwtProperties;

//    员工登录
    @Override
    public EmployeeLoginVO login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();
        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getUserMessage(Employee.builder().username(username).build());
        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        //密码比对
        // 对前端传递的密码进行md5加密
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!password.equals(employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);
        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .token(token)
                .build();
        //3、返回实体对象
        return employeeLoginVO;
    }

//    修改密码
    @Override
    public void editPassword(PasswordEditDTO passwordEditDTO) {
        Long EmpId = BaseContext.getCurrentId();
        Employee employee = employeeMapper.getUserMessage(Employee.builder().id(EmpId).build());
//        校验账号
        if (employee == null) {
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        if (employee.getStatus().equals(StatusConstant.DISABLE)) {
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

//        密码对比
        if (passwordEditDTO.getNewPassword() == null || passwordEditDTO.getNewPassword().trim().isEmpty()) {
            throw new BaseException("新密码不能为空");
        }

        if (passwordEditDTO.getNewPassword().equals(employee.getPassword())) {
            throw new BaseException("新密码不能与旧密码相同");
        }

        String password = DigestUtils.md5DigestAsHex(passwordEditDTO.getOldPassword().getBytes());

        if (!password.equals(employee.getPassword())) {
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        Employee employeeTest = Employee.builder()
                .id(EmpId)
                .password(DigestUtils.md5DigestAsHex(passwordEditDTO.getNewPassword().getBytes()))
                .build();
        employeeMapper.update(employeeTest);

    }

//    新增员工
    @Override
    public Employee save(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);
        // 设置账号状态为启用
        employee.setStatus(StatusConstant.ENABLE);
        // 设置默认密码
        employee.setPassword(DigestUtils.md5DigestAsHex(PasswordConstant.DEFAULT_PASSWORD.getBytes()));
        // 设置记录创建时间和修改时间
        // 新增员工
        employeeMapper.insert(employee);
        return employee;
    }


//    分页查询员工
    @Override
    public PageResult page(EmployeePageQueryDTO employeePageQueryDTO) {
        // 开始分页查询        
        PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize());
        com.github.pagehelper.Page<Employee> page = employeeMapper.pageQuery(employeePageQueryDTO);
        // 转换为PageResult对象
        return new PageResult(page.getTotal(), page.getResult());

    }
//    更新员工状态
    @Override
    public void updateStatus(Integer status, Long id) {
        employeeMapper.update(Employee.builder().id(id).status(status).build());
    }

//    更新员工信息
    @Override
    public void updateUserMessage(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);
        employeeMapper.update(employee);
    }

//    查询员工信息
    @Override
    public Employee getUserMessage(Employee employee) {
        return employeeMapper.getUserMessage(employee);
    }
}

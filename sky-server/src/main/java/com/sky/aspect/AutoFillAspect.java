package com.sky.aspect;

import com.sky.annotation.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.entity.Employee;
import com.sky.enumeration.OperationType;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import java.lang.reflect.Method;

import java.time.LocalDateTime;

// 切面类，用于自动填充实体类的创建时间、更新时间、创建人、更新人字段
@Aspect
@Component
@Slf4j
public class AutoFillAspect {
  @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")
  public void autoFillPointcut(){}
  
  // 前置通知，在方法执行前自动填充实体类的创建时间、更新时间、创建人、更新人字段
  @Before("autoFillPointcut()")
  public void autoFill(JoinPoint joinPoint) throws Exception{
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);
    OperationType operationType = autoFill.value();
    Object[] args = joinPoint.getArgs();
    LocalDateTime now = LocalDateTime.now();
    Long currentUserId = BaseContext.getCurrentId();    
    log.info("自动填充操作类型: {}, 当前用户ID: {}", operationType, currentUserId);
    if (joinPoint.getSignature().getName().equals("insert")) {
      if (args == null || args.length == 0) return;
      Object entity = args[0];
      Method setCreateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class);
      Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
      Method setCreateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_USER, Long.class);
      Method setUpdateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);

      setCreateTime.invoke(entity, now);
      setUpdateTime.invoke(entity, now);
      setCreateUser.invoke(entity, currentUserId);
      setUpdateUser.invoke(entity, currentUserId); 
    } else if (joinPoint.getSignature().getName().equals("update")) {
      if (args == null || args.length == 0) return;
      Object entity = args[0];
      Method setUpdateTime = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
      Method setUpdateUser = entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);

      setUpdateTime.invoke(entity, now);
      setUpdateUser.invoke(entity, currentUserId); 
    }
  
  }

}

package com.sky.mapper;

import com.sky.vo.OrderCheckVO;
import com.sky.vo.SalesCheckVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@Mapper
public interface ReportMapper {

     List<Double> getTurnover(List<LocalDate> dateList);
// TODO 这里可以把这个动态sql拆开,语义更清晰
//    获取当天新增用户
    List<Integer> getUserNum(List<LocalDate> dateList);

//    获取总用户数
    Integer getTotalUser(LocalDate begin);

//    获取当天订单表
    List<OrderCheckVO> getOrderNumList(@Param("dateList") List<LocalDate> dateList);

//    获取销量排名Top10
    List<SalesCheckVO> getSales(@Param("begin") LocalDateTime begin , @Param("end") LocalDateTime end , @Param("nameList") List<String> salesTop10Name);

//    获取销量排名Top10
    List<String> getSalesName(@Param("begin") LocalDate begin, @Param("end") LocalDate end);

    void exportBusinessData();
}

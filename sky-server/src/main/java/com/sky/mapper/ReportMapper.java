package com.sky.mapper;

import com.sky.vo.ReportTurnoverVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;


@Mapper
public interface ReportMapper {
    Double getNowTurnover(ReportTurnoverVO turnover);

//    获取当天新增用户
    Integer getNewUser(Map<String, Object> map);

//    获取当天订单表
    Integer getTodayValidOrder(Map<String, Object> map);
    Integer getTodayAllOrder(Map<String, Object> map);

//    获取销量排名Top10
    List<Map<String, Object>> getSales(Map<String, Object> map);


    void exportBusinessData();
}

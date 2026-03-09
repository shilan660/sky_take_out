package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.vo.OrderDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {
//    插入商品
    void mainOrderInsert(Orders orders);

//    插入商品详情
    void detailOrderInsert(OrderDetail orderDetail);

//    TODO 有时间可以优化为传入Orders对象,然后根据对象内传入条件查询订单,这里先不做修改
//    根据订单号查询订单
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

//    根据订单id查询订单
    @Select("select * from orders where id = #{id}")
    Orders getById(Long id);

//    修改订单信息
    void update(Orders orders);

//    查询用户历史订单数据
    Page<OrderDetailVO> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

//    根据订单号获取订单详细信息
    @Select("select * from order_detail where order_id = #{orderNumber}")
    List<OrderDetail> getOrderDetailList(Long orderNumber);

//    更新订单状态
    @Update("update orders set status = #{status} where id = #{id}")
    void updateStatus(Long id , String status);

//    管理员端订单搜索(订单分页查询)
    Page<Orders> conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO);

//    各个状态的订单数量统计(改为用map)
    Integer statistics(Map<String,Object> map);

//    查找超时订单
    @Select("select * from orders where status = #{status} and order_time <= #{timeoutTime}")
    List<Orders> getTimeoutOrders(Integer status, LocalDateTime timeoutTime);

//    查找未完成订单
    @Select("select * from orders where status = #{status}")
    List<Orders> getDeliveryOrders(Integer status);

//    计算各种东西
    Integer countByMap(Map<String,Object> map);
    Double sumByMap(Map<String,Object> map);
}

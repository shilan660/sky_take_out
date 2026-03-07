package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.vo.OrderDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface OrderMapper {
//    插入商品
    void mainOrderInsert(Orders orders);

//    插入商品详情
    void detailOrderInsert(OrderDetail orderDetail);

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

////    取消订单
//    @Delete("delete from orders where id = #{id}")
//    void delete(Long id);

////    删除订单详情
//    @Delete("delete from order_detail where order_id = #{id}")
//    void deleteDetail(Long id);
//

//    更新订单状态
    @Update("update orders set status = #{status} where id = #{id}")
    void updateStatus(Long id , String status);

//    管理员端订单搜索(订单分页查询)
    Page<Orders> conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO);

//    各个状态的订单数量统计
    @Select("select count(*) from orders where status = #{status}")
    Integer statistics(Integer status);

}

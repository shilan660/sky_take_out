package com.sky.mapper;

import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface OrderMapper {
//    插入商品
    void mainOrderInsert(Orders orders);

//    插入商品详情
    void detailOrderInsert(OrderDetail orderDetail);

//    根据订单号查询订单
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

//    修改订单信息
    void update(Orders orders);


}

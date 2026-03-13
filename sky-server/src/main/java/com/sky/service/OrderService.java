package com.sky.service;

import com.sky.dto.*;
import com.sky.result.PageResult;
import com.sky.vo.OrderDetailVO;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;

public interface OrderService {
//    用户下单
     OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO);

//   订单支付
     OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception;

//   支付成功,修改订单状态
     void paySuccess(String outTradeNo);

//     用户查询订单历史记录
     PageResult pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

//     获取订单详情
     OrderDetailVO getOrderDetail(Long id);

//     用户端取消订单
     void cancel(Long id);

//     再来一单
     void repetition(Long id);

//     管理员端订单搜索(订单分页查询)
     PageResult conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO);

//     各个状态的订单数量统计
     OrderStatisticsVO statistics();

//     接单
     void confirm(OrdersConfirmDTO ordersConfirmDTO);

//     拒单
     void rejection(OrdersRejectionDTO ordersRejectionDTO);

//     管理端取消订单
     void adminCancel(OrdersCancelDTO ordersCancelDTO);

//     派送订单
     void delivery(Long id);

//     完成订单
     void complete(Long id);

//     客户催单
     void reminder(Long id);
}

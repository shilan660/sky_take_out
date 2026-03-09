package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class MyTask {
    private final OrderMapper orderMapper;
    @Scheduled(cron = "0 * * * * ?")
    public void cleanTimeoutOrder() {
        log.info("定时处理超时订单:{}", LocalDateTime.now());
//        找超时订单
//        先设置超时时间判定
        LocalDateTime timeoutTime = LocalDateTime.now().minusMinutes(15);
        List<Orders> orders = orderMapper.getTimeoutOrders(Orders.PENDING_PAYMENT, timeoutTime);

        for (Orders order : orders) {
            Orders orderTest = new Orders();
            orderTest.setId(order.getId());
            orderTest.setStatus(Orders.CANCELLED);
            orderTest.setCancelTime(LocalDateTime.now());
            orderTest.setCancelReason("超时未支付");
            orderMapper.update(orderTest);
        }

    }
//    处理派送中订单
    @Scheduled(cron = "0 0 1 * * ?")
//    @Scheduled(cron = "0/5 * * * * ?")
    public void finshTimeoutOrder() {
        log.info("定时处理派送中订单:{}", LocalDateTime.now());
        List<Orders> orders = orderMapper.getDeliveryOrders(Orders.DELIVERY_IN_PROGRESS);
        for (Orders order : orders) {
            Orders orderTest = new Orders();
            orderTest.setId(order.getId());
            orderTest.setStatus(Orders.COMPLETED);
            orderTest.setDeliveryTime(LocalDateTime.now());
            orderMapper.update(orderTest);
        }
    }
}

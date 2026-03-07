package com.sky.controller.admin;

import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderDetailVO;
import com.sky.vo.OrderStatisticsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/order")
@RequiredArgsConstructor
@Slf4j
public class OrderController {
    private final OrderService orderService;
//    订单搜索(订单分页查询)
    @GetMapping("/conditionSearch")
    public Result<PageResult> conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO){
        PageResult pageResult = orderService.conditionSearch(ordersPageQueryDTO);
        return Result.success(pageResult);
    }

//    各个状态的订单数量统计
    @GetMapping("/statistics")
    public Result<OrderStatisticsVO> statistics(){
        OrderStatisticsVO orderStatisticsVO = orderService.statistics();
        return Result.success(orderStatisticsVO);
    }

//    查询订单详情
    @GetMapping("/details/{id}")
    public Result<OrderDetailVO> details(@PathVariable Long id){
        OrderDetailVO orderDetailVO = orderService.getOrderDetail(id);
        return Result.success(orderDetailVO);
    }

//    接单
    @PutMapping("/confirm")
    public Result<Void> confirm(@RequestBody OrdersConfirmDTO ordersConfirmDTO){
        orderService.confirm(ordersConfirmDTO);
        return Result.success();
    }

//    拒单(先放到order表里)
    @PutMapping("/rejection")
    public Result<Void> rejection(@RequestBody OrdersRejectionDTO ordersRejectionDTO){
        orderService.rejection(ordersRejectionDTO);
        return Result.success();
    }

//    取消订单
    @PutMapping("/cancel")
    public Result<Void> cancel(@RequestBody OrdersCancelDTO ordersCancelDTO){
        orderService.adminCancel(ordersCancelDTO);
        return Result.success();
    }
//    派送订单
    @PutMapping("/delivery/{id}")
    public Result<Void> delivery(@PathVariable Long id){
        orderService.delivery(id);
        return Result.success();
    }
//    完成订单
    @PutMapping("/complete/{id}")
    public Result<Void> complete(@PathVariable Long id){
        orderService.complete(id);
        return Result.success();
    }
}

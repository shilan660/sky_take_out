package com.sky.controller.user;

import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderDetailVO;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RestController("userOrderController")
@RequiredArgsConstructor
@RequestMapping("/user/order")

public class OrderController {
    private final OrderService orderService;


    //    用户下单
    @PostMapping("/submit")
    public Result<OrderSubmitVO> submit(@RequestBody OrdersSubmitDTO orderSubmitDTO) {
        try {
            OrderSubmitVO orderSubmitVO = orderService.submit(orderSubmitDTO);
            return Result.success(orderSubmitVO);
        }
//        TODO 完善报错信息,现在这里会把所有的报错都返回前端,而且前端没有任何错误提示(这里找不到前端调用的方法! 给的是编译后的结果!!!)
        catch (Exception e) {
            return Result.error(e.getMessage());
        }


    }

    //    微信支付
    @PutMapping("/payment")
    @ApiOperation("订单支付")
    public Result<OrderPaymentVO> payment(@RequestBody OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        OrderPaymentVO orderPaymentVO = orderService.payment(ordersPaymentDTO);
        orderService.paySuccess(ordersPaymentDTO.getOrderNumber());
        return Result.success(orderPaymentVO);
    }

    //    历史订单查询
    @GetMapping("/historyOrders")
    public Result<PageResult> historyOrders(OrdersPageQueryDTO ordersPageQueryDTO) {;
        PageResult pageResult = orderService.pageQuery(ordersPageQueryDTO);
        return Result.success(pageResult);
    }

    //    查询订单详情
//    TODO 完善接口返回信息
    @GetMapping("/orderDetail/{id}")
    public Result<OrderDetailVO> getOrderDetailList(@PathVariable Long id) {
        OrderDetailVO orderDetailVO = orderService.getOrderDetail(id);
        return Result.success(orderDetailVO);
    }

//    取消订单
    @PutMapping("cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id);
        return Result.success();
    }

//    再来一单
    @PostMapping("/repetition/{id}")
    public Result<Void> repetition(@PathVariable Long id) {
        orderService.repetition(id);
        return Result.success();
    }

//    客户催单
    @GetMapping("/reminder/{id}")
    public Result<Void> reminder(@PathVariable Long id) {
        orderService.reminder(id);
        return Result.success();
    }
}
package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.*;
import com.sky.entity.*;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.mapper.UserMapper;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.vo.*;
import com.sky.websocket.WebSocketServer;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServicelmpl implements OrderService {
    private final OrderMapper orderMapper;
    private final AddressBookMapper addressBookMapper;
    private final ShoppingCartMapper shoppingCartMapper;
    private final UserMapper userMapper;
    private final WebSocketServer webSocketServer;
    @Value("${sky.shop.address}")
    private String shopAddress;
    private static final double EARTH_RADIUS = 6378137.0; // 米

    @Value("${sky.baidu.ak}")
    private String baiduAk;


//    用户端
//    获取经纬度

    private Point_distance getPointByAddress(String address) {
        String url = "https://api.map.baidu.com/geocoding/v3/?address={address}&output=json&ak={ak}";
        RestTemplate restTemplate = new RestTemplate();

        Map<String, String> params = new HashMap<>();
        params.put("address", address);
        params.put("ak", baiduAk);

        String json = restTemplate.getForObject(url, String.class, params);

        JSONObject obj = JSON.parseObject(json);
        Integer status = obj.getInteger("status");
        if (status == null || status != 0) {
            throw new OrderBusinessException("地址解析失败: " + address);
        }

        JSONObject location = obj.getJSONObject("result").getJSONObject("location");
        double lng = location.getDoubleValue("lng");
        double lat = location.getDoubleValue("lat");
        return new Point_distance((int) (lng * 1E6), (int) (lat * 1E6));
    }

//计算距离
    private double getDistance(Point_distance p1, Point_distance p2) {
        double lat1 = Math.toRadians(p1.getLat());
        double lat2 = Math.toRadians(p2.getLat());
        double a = lat1 - lat2;
        double b = Math.toRadians(p1.getLng() - p2.getLng());
        double s = 2 * Math.asin(Math.sqrt(
                Math.pow(Math.sin(a / 2), 2) +
                        Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(b / 2), 2)
        ));
        return s * EARTH_RADIUS;
    }


//    用户下单
    @Override
    public OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO) {
        Long userId = BaseContext.getCurrentId();
//        向订单表插入一条数据
        Orders orders = new Orders();
        AddressBook addressBook = addressBookMapper.getById(ordersSubmitDTO.getAddressBookId());
        String stress = addressBook.getProvinceName() + addressBook.getCityName() + addressBook.getDistrictName();
        String userAddress =
                addressBook.getProvinceName()
                        + addressBook.getCityName()
                        + addressBook.getDistrictName()
                        + addressBook.getDetail();

        Point_distance shopPoint = getPointByAddress(shopAddress);
        Point_distance userPoint = getPointByAddress(userAddress);

        double distance = getDistance(shopPoint, userPoint);

        // 例如 5000 米内可配送
        if (distance > 5000) {
            throw new OrderBusinessException("超出配送范围");

        }

        BeanUtils.copyProperties(ordersSubmitDTO, orders);
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setUserId(userId);
        orders.setUserName(userMapper.selectById(String.valueOf(userId)).getName());
        orders.setOrderTime(LocalDateTime.now());
        orders.setPayStatus(Orders.UN_PAID);
        orders.setPhone(addressBook.getPhone());
        orders.setConsignee(addressBook.getConsignee());
        orders.setAddress(stress);
//        TODO username

        orderMapper.mainOrderInsert(orders);
        OrderSubmitVO orderSubmitVO = new OrderSubmitVO();
        orderSubmitVO.setId(orders.getId());
        orderSubmitVO.setOrderNumber(orders.getNumber());
        orderSubmitVO.setOrderTime(orders.getOrderTime());
        orderSubmitVO.setOrderAmount(orders.getAmount());
//        向订单详情表中插入数据
        OrderDetail orderDetail = new OrderDetail();
        ShoppingCart shoppingCartSend = new ShoppingCart();
        shoppingCartSend.setUserId(userId);
        List<ShoppingCart> shoppingCart = shoppingCartMapper.getShoppingCart(shoppingCartSend);
//       这里可以升级一下代码,改成xml文件里面遍历,外面用批量插入,现在先不做修改,有需求时可以自行修改
//        这里为什么要用shoppingcart
        orderMapper.insertForBatch(shoppingCart);

//        for (ShoppingCart cart : shoppingCart) {
//            BeanUtils.copyProperties(cart, orderDetail);
//            orderDetail.setOrderId(orders.getId());
//            orderMapper.detailOrderInsert(orderDetail);
//        }
        return orderSubmitVO;
    }

//    微信支付
    @Override
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception {
// 当前登录用户id
        Long userId = BaseContext.getCurrentId();
        User user = userMapper.selectByOpenid(String.valueOf(userId));

        //调用微信支付接口，生成预支付交易单
//        JSONObject jsonObject = weChatPayUtil.pay(
//                ordersPaymentDTO.getOrderNumber(), //商户订单号
//                new BigDecimal(0.01), //支付金额，单位 元
//                "苍穹外卖订单", //商品描述
//                user.getOpenid() //微信用户的openid
//        );
        JSONObject jsonObject = new JSONObject();
        if (jsonObject.getString("code") != null && jsonObject.getString("code").equals("ORDERPAID")) {
            throw new OrderBusinessException("该订单已支付");
        }

        OrderPaymentVO vo = jsonObject.toJavaObject(OrderPaymentVO.class);
        vo.setPackageStr(jsonObject.getString("package"));

        return vo;
    }

//    支付成功，修改订单状态
    @Override
    public void paySuccess(String outTradeNo) {

        // 根据订单号查询订单
        Orders ordersDB = orderMapper.getByNumber(outTradeNo);

        // 根据订单id更新订单的状态、支付方式、支付状态、结账时间
        Orders orders = Orders.builder()
                .id(ordersDB.getId())
                .status(Orders.TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .checkoutTime(LocalDateTime.now())
                .build();

//      支付成功清空购物车
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(BaseContext.getCurrentId());
        shoppingCartMapper.cleanAllGoods(shoppingCart);

//        向管理端发送消息
        Map map = new HashMap();
        map.put("type", 1); // 1表示有新订单,2表示客户催单
        map.put("orderId", outTradeNo);
        map.put("content", "订单号" + outTradeNo);
        webSocketServer.sendToAllClient(JSONObject.toJSONString(map));
        orderMapper.update(orders);
    }

//    用户查询历史订单信息
//    TODO 这里很奇怪,我的方法返回的status是完全正确的,但是前端无论status是1,还是6,都显示已取消,初步怀疑是前端问题
    @Override
    public PageResult pageQuery(OrdersPageQueryDTO ordersPageQueryDTO) {
        ordersPageQueryDTO.setUserId(BaseContext.getCurrentId());
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        Page<OrderDetailVO> page = orderMapper.pageQuery(ordersPageQueryDTO);

        for (OrderDetailVO orderDetailVO : page) {
            orderDetailVO.setOrderDetailList(orderMapper.getOrderDetailList(orderDetailVO.getId()));
            orderDetailVO.setCheckoutTime(LocalDateTime.now());
            AddressBook addressBook = addressBookMapper.getById(Long.valueOf(orderDetailVO.getAddressBookId()));
            orderDetailVO.setAddress(addressBook.getProvinceName() + addressBook.getCityName() + addressBook.getDistrictName());
        }
        return new PageResult(page.getTotal(), page.getResult());
    }

//    查询订单详情
    @Override
    public OrderDetailVO getOrderDetail(Long id) {
        Orders orders = orderMapper.getById(id);
        OrderDetailVO orderDetailVO = new OrderDetailVO();
        BeanUtils.copyProperties(orders, orderDetailVO);
        orderDetailVO.setOrderDetailList(orderMapper.getOrderDetailList(orderDetailVO.getId()));
        orderDetailVO.setCheckoutTime(LocalDateTime.now());
        AddressBook addressBook = addressBookMapper.getById(Long.valueOf(orderDetailVO.getAddressBookId()));
        orderDetailVO.setAddress(addressBook.getProvinceName() + addressBook.getCityName() + addressBook.getDistrictName());
        return orderDetailVO;
    }

//    用户取消订单
    @Override
    public void cancel(Long id) {
        Integer status = Orders.CANCELLED;
        orderMapper.update(Orders.builder().id(id).status(status).build());
    }

//    再来一单
    @Override
    public void repetition(Long id) {
//        购物车中查询订单详情,把订单内物品放回购物车
        List<OrderDetail> orderDetailList = orderMapper.getOrderDetailList(id);
        List<ShoppingCart> shoppingCartList = new ArrayList<>();
        for (OrderDetail orderDetail : orderDetailList) {
            ShoppingCart shoppingCart = new ShoppingCart();
            BeanUtils.copyProperties(orderDetail, shoppingCart);
            shoppingCart.setUserId(BaseContext.getCurrentId());
            shoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCartList.add(shoppingCart);
        }
        shoppingCartMapper.insertBatch(shoppingCartList);
    }

//    用户催单
    @Override
    public void reminder(Long id) {
//        获取订单号
        Orders orders = orderMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        Map map = new HashMap();
        map.put("type",2); // 1表示有新订单,2表示客户催单
        map.put("orderId",orders.getNumber());
        map.put("content","客户催单:"+orders.getNumber());
        webSocketServer.sendToAllClient(JSONObject.toJSONString(map));
    }

//    管理端
//     管理员端订单搜索(订单分页查询)
    @Override
    public PageResult conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO) {
//        这里有的地方返回null是正常现象
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        ordersPageQueryDTO.setUserId(BaseContext.getCurrentId());
        Page<OrderPageQueryVO> page = orderMapper.conditionSearch(ordersPageQueryDTO);
        for  (OrderPageQueryVO orderPageQueryVO : page) {
            orderPageQueryVO.setOrderDishes(orderMapper.getOrderDishList(orderPageQueryVO.getId())
                    .stream()
                    .collect(Collectors.joining(","))
            );
        }
        return new PageResult(page.getTotal(), page.getResult());
    }

//     各个状态的订单数量统计
    @Override
    public OrderStatisticsVO statistics() {
        OrderStatisticsVO orderStatisticsVO = new OrderStatisticsVO();
//        待接单数量
        Map map = new HashMap();
        map.put("status", Orders.TO_BE_CONFIRMED);
        orderStatisticsVO.setToBeConfirmed(orderMapper.statistics(map));
//        待派送数量
        map.put("status", Orders.CONFIRMED);
        orderStatisticsVO.setConfirmed(orderMapper.statistics(map));
//        派送中数量
        map.put("status", Orders.DELIVERY_IN_PROGRESS);
        orderStatisticsVO.setDeliveryInProgress(orderMapper.statistics(map));
        return orderStatisticsVO;
    }

//    接单
    @Override
    public void confirm(OrdersConfirmDTO ordersConfirmDTO) {
        orderMapper.update(Orders.builder()
                .id(ordersConfirmDTO.getId())
                .status(Orders.CONFIRMED)
                .build());
    }

//    拒单
    @Override
    public void rejection(OrdersRejectionDTO ordersRejectionDTO) {
        orderMapper.update(Orders.builder()
                .id(ordersRejectionDTO.getId())
                .rejectionReason(ordersRejectionDTO.getRejectionReason())
                .status(Orders.CANCELLED)
                .build());
    }

//    管理端取消订单
    @Override
    public void adminCancel(OrdersCancelDTO ordersCancelDTO) {
        orderMapper.update(Orders.builder()
                .id(Long.valueOf(ordersCancelDTO.getId()))
                .status(Orders.CANCELLED)
                .cancelReason(ordersCancelDTO.getCancelReason())
                .cancelTime(LocalDateTime.now())
                .build()
        );
    }

//    派送订单
    @Override
    public void delivery(Long id) {
        orderMapper.update(Orders.builder()
                .id(id)
                .status(Orders.DELIVERY_IN_PROGRESS)
                .deliveryTime(LocalDateTime.now())
                .build());
    }

//    完成订单
    @Override
    public void complete(Long id) {
        orderMapper.update(Orders.builder()
                .id(id)
                .status(Orders.COMPLETED)
                .deliveryTime(LocalDateTime.now())
                .build());
    }


}

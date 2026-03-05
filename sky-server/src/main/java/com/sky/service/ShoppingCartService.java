package com.sky.service;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;

import java.util.List;

public interface ShoppingCartService {
//     加入购物车
    void addShoppingCart(ShoppingCartDTO shoppingCartDTO);

//     查询购物车内物品
    List<ShoppingCart> getShoppingCartList();

//    删除购物车中的一个商品
    void subShoppingCart(ShoppingCartDTO shoppingCartDTO);

//    清空购物车
    void cleanShoppingCart();
}

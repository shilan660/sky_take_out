package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ShoppingCartMapper {
    //    加入购物车
    @Insert("insert into shopping_cart (name,image,user_id, dish_id, setmeal_id,dish_flavor,number, amount, create_time) " +
            "values (#{name}, #{image}, #{userId}, #{dishId}, #{setmealId}, #{dishFlavor}, #{number}, #{amount}, #{createTime})")
    void insert(ShoppingCart shoppingCart);

//       查询购物车内物品(动态条件查询)
    List<ShoppingCart> getShoppingCart(ShoppingCart shoppingCart);

//    更新购物车内商品数量
    @Update("update shopping_cart set number = #{number} where id = #{id}")
    void update(ShoppingCart shoppingCart);

//    删除购物车中的一个商品
    void sub(ShoppingCart shoppingCart);

//    清空购物车
    @Delete("delete from shopping_cart where user_id = #{userId}")
    void cleanAllGoods(ShoppingCart shoppingCart);

//    批量插入购物车
    void insertBatch(List<ShoppingCart> shoppingCartList);
}

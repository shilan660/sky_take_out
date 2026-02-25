package com.sky.controller.admin;

import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController("adminShopController")
@RequestMapping("/admin/shop")
@Slf4j
public class ShopController {
    public static final String key = "SHOP_STATUS";
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
//   设置店铺营业状态
    @PutMapping("/{status}")
    public Result<Void> setstatus(@PathVariable Integer status) {
        // 店铺状态设置到redis中
        redisTemplate.opsForValue().set(key, status);
        return Result.success();
    }
//   获取店铺营业状态
    @GetMapping("/status")
    public Result<Integer> getStatus() {
        // 从redis中获取店铺状态
        Integer status = (Integer) redisTemplate.opsForValue().get(key);
        log.info("获取店铺状态:{}", status);
        return Result.success(status);
    }
}



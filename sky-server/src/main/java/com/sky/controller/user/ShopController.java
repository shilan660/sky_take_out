package com.sky.controller.user;

import com.sky.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("userShopController")
@RequestMapping("/user/shop")
@RequiredArgsConstructor
@Slf4j
public class ShopController {
    public static final String key = "SHOP_STATUS";
    private final RedisTemplate<String, Object> redisTemplate;

//   获取店铺营业状态
    @GetMapping("/status")
    public Result<Integer> getStatus() {
        // 从redis中获取店铺状态
        Integer status = (Integer) redisTemplate.opsForValue().get(key);
        log.info("获取店铺状态:{}", status);
        return Result.success(status);
    }
}



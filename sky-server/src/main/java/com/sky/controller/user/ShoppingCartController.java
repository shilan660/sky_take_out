package com.sky.controller.user;

import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user/shopingCart")
@Slf4j
public class ShopingCartController {
    @PostMapping("/add")
    public Result<Void> add(@RequestParam String dishFlavor, @RequestParam Long dishId @RequestParam Integer) {
        return Result.success();
    }
}

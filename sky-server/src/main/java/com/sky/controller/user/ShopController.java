package com.sky.controller.user;

import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 店铺相关接口
 * @module 用户
 */
@Slf4j
@RestController("userShopController")
@RequestMapping("/user/shop")
public class ShopController {

    public static final String KEY = "SHOP_STATUS";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    /**
     * 获取营业状态
     * @return
     */
    @GetMapping("/status")
    public Result<Integer> status() {
        Integer status = (Integer) redisTemplate.opsForValue().get(KEY);
        if (status == null) {
            log.info("店铺状态为空");
            return Result.error("店铺状态为空");
        }
        log.info("获取店铺营业状态为:{}", status == 1 ? "营业中": "打烊了");
        return Result.success(status);
    }
}

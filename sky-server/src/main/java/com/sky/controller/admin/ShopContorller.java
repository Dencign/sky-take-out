package com.sky.controller.admin;

import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺相关接口
 * @module 管理
 */
@RestController("adminShopController")
@Slf4j
@RequestMapping("/admin/shop")
public class ShopContorller {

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

    /**
     * 设置店铺营业状态
     * @param status
     * @return
     */
    @PutMapping("{status}")
    public Result<Integer> setStatus(@PathVariable Integer status) {
        log.info("设置店铺营业状态为:{}", status == 1 ? "营业中": "打烊了");
        redisTemplate.opsForValue().set(KEY, status);
        return Result.success();
    }
}

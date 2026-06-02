package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * 菜品管理
 * @module 管理
 */
@RestController
@RequestMapping("/admin/dish")
@Slf4j
public class DishController {

    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private void cleanCache(String patten) {
        //清理缓存
        Set<String> keys = redisTemplate.keys(patten);
        redisTemplate.delete(keys);
    }

    /**
     * 新增菜品
     * @param dishDto 菜品
     * @return
     */
    @PostMapping
    public Result<String> save(@RequestBody DishDTO dishDto) {
        log.info("新增菜品:{}", dishDto);
        dishService.saveWithFlavor(dishDto);

        //清理缓存
        String key = "dish_" + dishDto.getCategoryId();
        cleanCache(key);

        return Result.success();
    }

    /**
     * 根据id查询菜品
     */
    @GetMapping("/{id}")
    public Result<DishVO> findById(@PathVariable Long id) {
        log.info("查找id为{}的菜品", id);
        DishVO dishVo = dishService.findByIdWithFlavors(id);
        return Result.success(dishVo);
    }

    /**
     * 菜品分页查询
     */
    @GetMapping("/page")
    public Result<PageResult> findAll(DishPageQueryDTO dishPageQueryDTO) {
        log.info("菜品分页查询");
        PageResult dishes = dishService.findAll(dishPageQueryDTO);
        return Result.success(dishes);
    }

    /**
     * 菜品批量删除
     */
    @DeleteMapping
    public Result<String> deleteBatch(@RequestParam List<Long> ids) {
        log.info("菜品批量删除");
        dishService.deleteBatch(ids);

        //清理缓存
        cleanCache("dish_*");

        return Result.success();
    }

    /**
     * 修改菜品
     */
    @PutMapping
    public Result<String> update(@RequestBody DishDTO dishDto) {
        log.info("修改菜品");
        dishService.update(dishDto);

        //清理缓存
        cleanCache("dish_*");

        return Result.success();
    }

    /**
     * 菜品起售和停售
     */
    @PostMapping("status/{status}")
    public Result<String> updateStatus(@RequestParam Long id, @PathVariable Integer status) {
        log.info("修改菜单状态");
        dishService.updateStatus(id, status);

        //修改缓存
        cleanCache("dish_*");

        return Result.success();
    }

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
    */
    @GetMapping("/list")
    public Result<List<Dish>> list(Long categoryId){
        List<Dish> list = dishService.list(categoryId);
        return Result.success(list);
    }
}

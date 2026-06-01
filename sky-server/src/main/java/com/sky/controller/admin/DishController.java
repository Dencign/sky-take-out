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
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 菜品管理
 */
@RestController
@RequestMapping("/admin/dish")
@Slf4j
public class DishController {

    @Autowired
    private DishService dishService;

    /**
     * 新增菜品
     * @param dishDto 菜品
     * @return
     */
    @PostMapping
    public Result<String> save(@RequestBody DishDTO dishDto) {
        log.info("新增菜品:{}", dishDto);
        dishService.saveWithFlavor(dishDto);
        return Result.success();
    }

    /**
     * 根据id查询菜品
     */
    @GetMapping("/{id}")
    public Result<DishVO> findById(@PathVariable Long id) {
        log.info("查找id为{}的菜品", id);
        DishVO dishVo = dishService.findById(id);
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
        dishService.deleteBatch(ids);
        return Result.success();
    }
}

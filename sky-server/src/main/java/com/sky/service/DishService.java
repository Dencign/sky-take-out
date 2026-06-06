package com.sky.service;


import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;

import java.util.List;

public interface DishService {

    /**
     * 新增菜品和对应口味
     */
    void saveWithFlavor(DishDTO dishDto);

    /**
     * 根据id查询菜品
     * @param id 菜品id
     * @return
     */
    DishVO findByIdWithFlavors(Long id);

    /**
     * 菜品分页查询
     * @return
     */
    PageResult findAll(DishPageQueryDTO dishPageQueryDTO);

    /**
     * 菜品批量删除
     * @param ids
     */
    void deleteBatch(List<Long> ids);

    /**
     * 修改菜品
     */
    void update(DishDTO dishDto);

    /**
     * 修改菜品状态
     * @param id
     * @param status
     */
    void updateStatus(Long id, Integer status);

    /**
     * 条件查询菜品和口味
     * @param dish
     * @return
     */
    List<DishVO> listWithFlavor(Dish dish);

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
    */
    List<Dish> list(Long categoryId);


}

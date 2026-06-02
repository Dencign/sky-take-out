package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.entity.Setmeal;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Slf4j
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 新增菜品和对应口味
     * @param dishDto
     */
    @Transactional
    @Override
    public void saveWithFlavor(DishDTO dishDto) {
        //菜品表插入
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDto, dish);

        dishMapper.insert(dish);

        //使用返回的主键值插入dishId
        Long dishId =  dish.getId();

        //口味表插入
        List<DishFlavor> flavors = dishDto.getFlavors();
        flavors.forEach(flavor -> {
            flavor.setDishId(dishId);}
        );

        if (flavors != null && flavors.size() > 0) {
            dishFlavorMapper.insertBatch(flavors);
        }
    }

    /**
     * 根据id查询菜品
     * @param id 菜品id
     * @return
     */
    @Override
    public DishVO findByIdWithFlavors(Long id) {
        //菜品与菜品种类联查
        DishVO dishVO = dishMapper.findById(id);
        //根据菜品查风味
        Long dishId =  dishVO.getId();
        List<DishFlavor> flavors = dishFlavorMapper.findById(dishId);
        //设置风味
        dishVO.setFlavors(flavors);
        return dishVO;
    }

    /**
     * 菜品分页查询
     * @return
     */
    @Override
    public PageResult findAll(DishPageQueryDTO dishPageQueryDTO) {
        //1.设置分页
        PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
        //2.执行查询
        List<DishVO> dishes = dishMapper.listAll(dishPageQueryDTO);
        //3.解析结果
        Page<DishVO> p = (Page<DishVO>) dishes;
        return new PageResult(p.getTotal(), p.getResult());
    }

    /**
     * 菜品批量删除
     * @param ids
     */
    @Transactional
    @Override
    public void deleteBatch(List<Long> ids) {
        //判断是否起售
        for (Long id : ids) {
            Dish dish = dishMapper.getById(id);
            if (dish.getStatus() == StatusConstant.DISABLE)
                throw new DeletionNotAllowedException(dish.getName() + MessageConstant.DISH_ON_SALE);
        }
        //判断是否在某个套餐中不能删除
        List<Long> getIds = setmealDishMapper.getByIds(ids);
        if (getIds != null && getIds.size() > 0) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }
        //删除菜品和对应的风味
        dishMapper.deleteBatch(ids);
        dishFlavorMapper.deleteBatch(ids);
    }

    /**
     * 修改菜品
     * @param dishDto
     */
    @Override
    @Transactional
    public void update(DishDTO dishDto) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDto, dish);
        //更新菜品表
        dishMapper.update(dish);
        //重建口味表
        Long dishId =  dish.getId();
        List<Long> dishIds = new ArrayList<>();
        dishIds.add(dishId);
        dishFlavorMapper.deleteBatch(dishIds);

        List<DishFlavor> flavors = dishDto.getFlavors();
        flavors.forEach(flavor -> {flavor.setDishId(dishId);});
        if (flavors != null && flavors.size() > 0) {
            dishFlavorMapper.insertBatch(flavors);
        }

    }

    /**
     * 修改菜品状态
     * @param id
     * @param status
     */
    @Override
    public void updateStatus(Long id, Integer status) {
        Dish dish = Dish.builder().status(status).id(id).build();
        dishMapper.update(dish);

        if (status == StatusConstant.DISABLE) {
            // 如果是停售操作，还需要将包含当前菜品的套餐也停售
            List<Long> dishIds = new ArrayList<>();
            dishIds.add(id);
            // 获得菜品所在的套餐id
            List<Long> setmealIds = setmealDishMapper.getByIds(dishIds);
            if (setmealIds != null && setmealIds.size() > 0) {
                for (Long setmealId : setmealIds) {
                    Setmeal setmeal = Setmeal.builder()
                        .id(setmealId)
                        .status(StatusConstant.DISABLE)
                        .build();
                    setmealMapper.update(setmeal);
                }
            }
        }
    }

    /**
     * 条件查询菜品和口味
     * @param dish
     * @return
     */
    public List<DishVO> listWithFlavor(Dish dish) {
        List<Dish> dishList = dishMapper.list(dish);

        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish d : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(d,dishVO);

            //根据菜品id查询对应的口味
            List<DishFlavor> flavors = dishFlavorMapper.findById(d.getId());

            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);
        }

        return dishVOList;
    }

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
    */
    public List<Dish> list(Long categoryId) {
        Dish dish = Dish.builder()
            .categoryId(categoryId)
            .status(StatusConstant.ENABLE)
            .build();
        return dishMapper.list(dish);
}
}

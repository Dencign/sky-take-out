package com.sky.mapper;

import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SetmealDishMapper {

    /**
     * 根据id查询套餐信息
     * @param dishIds
     */
    public List<Long> getByIds(List<Long> dishIds);

    /**
     * 批量新增套餐相关菜品
     * @param setmealDishes
     */
    void insertBatch(List<SetmealDish> setmealDishes);

    /**
     * 批量删除套餐中相关菜品的信息
     * @param setmealIds
     */
    void deleteBatch(List<Long> setmealIds);

    /**
     * 根据单独id查询
     * @param id
     */
    @Select("SELECT * from setmeal_dish where setmeal_id = #{id}")
    List<SetmealDish> getBySetmealId(Long id);

    /**
     * 根据id删除
     * @param setmealId
     */
    @Delete("DELETE from setmeal_dish where setmeal_id = #{setmealID}")
    void deleteBySetmealId(Long setmealId);
}

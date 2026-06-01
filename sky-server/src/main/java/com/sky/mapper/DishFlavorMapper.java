package com.sky.mapper;

import com.sky.annotaion.AutoFill;
import com.sky.entity.DishFlavor;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishFlavorMapper {

    /**
     * 批量新增口味
     * @param flavors
     */
    void insertBatch(List<DishFlavor> flavors);

    /**
     * 根据id查询口味
     * @param dishId
     * @return
     */
    @Select("SELECT * from dish_flavor where dish_id = #{dishId}")
    List<DishFlavor> findById(Long dishId);

    /**
     * 根据ids批量删除口味
     * @param dishIds
     */
    void deleteBatch(List<Long> dishIds);
}

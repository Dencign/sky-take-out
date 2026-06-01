package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface SetmealDishMapper {

    /**
     * 根据id查询套餐信息
     * @param dishIds
     */
    public List<Long> getByIds(List<Long> dishIds);
}

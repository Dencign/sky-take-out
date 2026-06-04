package com.sky.mapper;

import com.sky.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderDetailMapper {

    /**
     * 插入订单表相关菜品套餐
     * @param orderDetail
     */
    void insert(OrderDetail orderDetail);
}

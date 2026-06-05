package com.sky.mapper;

import com.sky.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderDetailMapper {

    /**
     * 插入订单表相关菜品套餐
     * @param orderDetail
     */
    void insert(OrderDetail orderDetail);

    /**
     * 根据订单id查询
     * @param orderId
     * @return
     */
    @Select("SELECT * from order_detail where order_id = #{orderId}")
    List<OrderDetail> getByOrderId(Long orderId);
}

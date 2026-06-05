package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface OrderMapper {

    /**
     * 插入用户订单
     * @param order
     */
    void insert(Orders order);

    /**
     * 根据订单号查询订单
     * @param orderNumber
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 修改订单信息
     * @param orders
     */
    void update(Orders orders);

    /**
     * 通过用户id查找
     * @param orders
     * @return
     */
    Page<Orders> findByUserId(Orders orders);

    /**
     * 通过id查询
     * @param id
     * @return
     */
    @Select("SELECT * from orders where id = #{id}")
    Orders getById(Long id);
}

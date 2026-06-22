package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import com.sky.vo.OrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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
    Page<Orders> findByUserIdOrStatus(Orders orders);

    /**
     * 通过id查询
     * @param id
     * @return
     */
    @Select("SELECT * from orders where id = #{id}")
    Orders getById(Long id);

    /**
     * 条件分页查询
     * @param ordersPageQueryDTO
     * @return
     */
    Page<OrderVO> select(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 接单
     * @param orders
     */
    @Update("update orders set status = #{status} where id = #{id}")
    void updateStatus(Orders orders);

    /**
     * 判断是否用户超时
     * @param orders
     * @return
     */
    @Select("SELECT * from orders where status = #{status} and order_time < #{orderTime}")
    List<Orders> getByStatusAndOrderTime(Orders orders);

    /**
     * 根据日期查询当日营业额
     * @param
     */
    Double getAmountByDay(LocalDateTime beginTime, LocalDateTime endTime);
}

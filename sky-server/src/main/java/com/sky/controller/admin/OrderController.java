package com.sky.controller.admin;

import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户订单接口
 * @module 管理
 */
@RestController("AdminOrderController")
@RequestMapping("/admin/order")
@Slf4j
public class OrderController {

    @Autowired
    private OrderService orderService;


    /**
     * 订单搜索
     */
    @GetMapping("/conditionSearch")
    public Result<PageResult> orderConditionSearch(OrdersPageQueryDTO ordersPageQueryDTO) {
        log.info("搜索订单{}", ordersPageQueryDTO);
        PageResult pageResult = orderService.OrderConditionSaerch(ordersPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 各个状态的订单数量统计
     */
    @GetMapping("/statistics")
    public Result<OrderStatisticsVO> getOrderStatistics() {
        log.info("统计各个订单数量");
        return Result.success(orderService.GetOrderStatistics());
    }

    /**
     * 查询订单详情
     */
    @GetMapping("/details/{id}")
    public Result<OrderVO> getOrderDetail(@PathVariable Long id) {
        log.info("查询id为{}的订单详情", id);
        return Result.success(orderService.getOrderDetail(id));
    }

    /**
     * 接单
     */
    @PutMapping("/confirm")
    public Result<String> confirmOrder(@RequestBody Map<String, Long> params) {
        Long id = params.get("id");
        log.info("接受订单{}", id);
        orderService.confirmOrder(id);
        return Result.success();
    }

    /**
     * 拒单
     */
    @PutMapping("/rejection")
    public Result<String> rejectOrder(@RequestBody OrdersCancelDTO ordersCancelDTO) {
        log.info("拒绝订单{}", ordersCancelDTO);
        orderService.rejectOrder(ordersCancelDTO);
        return Result.success();
    }

    /**
     * 取消订单
     */
    @PutMapping("/cancel")
    public Result<String> cancelOrder(@RequestBody OrdersCancelDTO ordersCancelDTO) {
        log.info("拒绝订单{}", ordersCancelDTO);
        orderService.cancelOrders(ordersCancelDTO);
        return Result.success();
    }
    /**
     * 派送订单
     */
    @PutMapping("/delivery/{id}")
    public Result<String> deliveryOrder(@PathVariable Long id) {
        log.info("派送订单{}", id);
        orderService.deliberyOrder(id);
        return Result.success();
    }

    /**
     * 完成订单
     */
    @PutMapping("/complete/{id}")
    public Result<String> completeOrder(@PathVariable Long id) {
        log.info("订单{}完成", id);
        orderService.completeOrder(id);
        return Result.success();
    }

}

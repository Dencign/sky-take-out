package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class OrderTask {

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 订单超时
     */
    @Scheduled(cron = "0 * * * * *")
    public void processTimeoutOrder() {
        log.info("处理超时订单{}", LocalDateTime.now());
        //查询所有待支付订单
        List<Orders> ordersList = orderMapper.getByStatusAndOrderTime(Orders.builder()
                .status(Orders.PENDING_PAYMENT).orderTime(LocalDateTime.now().minusMinutes(15))
                .build());
        if (ordersList == null || ordersList.isEmpty()) {
            log.info("当前无待支付且超时订单订单");
            return;
        }
        for (Orders orders : ordersList) {
            orders.setStatus(Orders.CANCELLED);
            orders.setCancelTime(LocalDateTime.now());
            orders.setCancelReason("订单支付超时,自动取消");
            orderMapper.update(orders);
        }
    }

    /**
     * 异常派送订单
     */
    @Scheduled(cron = "0 0 1 * * *")
    public void processDeliveryOrder() {
        log.info("定时处理处于派送中的订单:{}", LocalDateTime.now());

        LocalDateTime time = LocalDateTime.now().minusHours(1);

        List<Orders> ordersList = orderMapper.getByStatusAndOrderTime(Orders.builder()
                .status(Orders.DELIVERY_IN_PROGRESS).orderTime(time)
                .build());
        if (ordersList == null || ordersList.isEmpty()) {
            log.info("当前无异常派送订单");
            return;
        }
        for (Orders orders : ordersList) {
            orders.setStatus(Orders.COMPLETED);
            orderMapper.update(orders);
        }
    }
}

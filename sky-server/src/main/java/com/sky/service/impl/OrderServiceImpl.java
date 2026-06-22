package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.*;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.*;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.utils.WeChatPayUtil;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import com.sky.websocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {

    @Autowired
    OrderMapper orderMapper;
    @Autowired
    OrderDetailMapper orderDetailMapper;
    @Autowired
    AddressBookMapper addressBookMapper;
    @Autowired
    ShoppingCartMapper shoppingCartMapper;
    @Autowired
    UserMapper userMapper;
    @Autowired
    private WeChatPayUtil weChatPayUtil;
    @Autowired
    private WebSocketServer webSocketServer;
    /**
     * 用户下单
     * @param ordersSubmitDTO
     * @return
     */
    @Override
    @Transactional
    public OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO) {
        //获取地址铺信息
        AddressBook address = addressBookMapper.getById(ordersSubmitDTO.getAddressBookId());
        if (address == null){
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        //获取购物车信息
        Long userId = BaseContext.getCurrentId();
        List<ShoppingCart> cartList = shoppingCartMapper.listAllByUserId(userId);
        if (cartList == null || cartList.isEmpty()) {
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }
        //订单表插入1条信息
        Orders order = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO, order);
        order.setOrderTime(LocalDateTime.now());
        order.setPayStatus(Orders.UN_PAID);
        order.setStatus(Orders.PENDING_PAYMENT);
        order.setNumber(String.valueOf(System.currentTimeMillis()));
        order.setPhone(address.getPhone());
        order.setConsignee(address.getConsignee());
        order.setAddress(address.getCityName() + address.getDistrictName() + address.getDetail());
        order.setUserId(userId);

        orderMapper.insert(order);

        //订单细节表插入相关菜品的n条信息
        for (ShoppingCart cart : cartList) {
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(cart, orderDetail);
            orderDetail.setOrderId(order.getId());
            orderDetailMapper.insert(orderDetail);
        }
        shoppingCartMapper.clean(userId);

        return OrderSubmitVO.builder()
                .id(order.getId())
                .orderNumber(order.getNumber())
                .orderAmount(order.getAmount())
                .orderTime(order.getOrderTime())
                .build();
    }

    /**
     * 订单支付
     *
     * @param ordersPaymentDTO
     * @return
     */
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        // 当前登录用户id
        Long userId = BaseContext.getCurrentId();
        User user = userMapper.getById(userId);

//        //调用微信支付接口，生成预支付交易单
//        JSONObject jsonObject = weChatPayUtil.pay(
//                ordersPaymentDTO.getOrderNumber(), //商户订单号
//                new BigDecimal(0.01), //支付金额，单位 元
//                "苍穹外卖订单", //商品描述
//                user.getOpenid() //微信用户的openid
//        );
        //生成空json跳过支付流程
        JSONObject jsonObject = new JSONObject();
        if (jsonObject.getString("code") != null && jsonObject.getString("code").equals("ORDERPAID")) {
            throw new OrderBusinessException("该订单已支付");
        }

        OrderPaymentVO vo = jsonObject.toJavaObject(OrderPaymentVO.class);
        vo.setPackageStr(jsonObject.getString("package"));

        return vo;
    }

    /**
     * 支付成功，修改订单状态
     *
     * @param outTradeNo
     */
    public void paySuccess(String outTradeNo) {

        // 根据订单号查询订单
        Orders ordersDB = orderMapper.getByNumber(outTradeNo);

        // 根据订单id更新订单的状态、支付方式、支付状态、结账时间
        Orders orders = Orders.builder()
                .id(ordersDB.getId())
                .status(Orders.TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .checkoutTime(LocalDateTime.now())
                .build();

        orderMapper.update(orders);

        //支付成功，提醒有用户来单
        Map<String, Object> map = new HashMap<>();
        map.put("type", 1);
        map.put("orderId", orders.getId());
        map.put("content", "订单号:" + outTradeNo);
        //转换成JSON格式
        String jsonString = JSON.toJSONString(map);
        webSocketServer.sendToAllClient(jsonString);
    }

    /**
     * 查询历史订单
     * @param ordersPageQueryDTO
     */
    @Override
    public PageResult gethistoryOrders(OrdersPageQueryDTO ordersPageQueryDTO) {
        //设置分页
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        //执行查询
        Orders orders = Orders.builder().userId(BaseContext.getCurrentId()).status(ordersPageQueryDTO.getStatus()).build();
        Page<Orders> ordersList = orderMapper.findByUserIdOrStatus(orders);
        //拼接菜品信息
        List<OrderVO> list = new ArrayList();
        for (Orders order: ordersList.getResult()) {
            List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(order.getId());
            OrderVO orderVO = new OrderVO();
            BeanUtils.copyProperties(order, orderVO);
            orderVO.setOrderDetailList(orderDetailList);
            orderVO.setOrderDishes(orderDetailList.toString());
            list.add(orderVO);
        }
        //筛选结果
        return new PageResult(ordersList.getTotal(), list);
    }

    @Override
    public OrderVO getById(Long id) {
        OrderVO orderVO = new OrderVO();
        Orders order = orderMapper.getById(id);
        List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(id);

        BeanUtils.copyProperties(order, orderVO);
        orderVO.setOrderDetailList(orderDetailList);
        orderVO.setOrderDishes(orderDetailList.toString());
        return orderVO;
    }

    @Override
    public void cancel(Long id) {
        //先见检查订单
        Orders order = orderMapper.getById(id);
        //根据当前状态判断
        Integer status = order.getStatus();
        if (status > 2) {
            throw new OrderBusinessException("订单无法取消");
        }

        Orders orders = new Orders();
        orders.setId(id);

        // 订单处于待接单状态下取消，需要进行退款
        if (order.getStatus().equals(Orders.TO_BE_CONFIRMED)) {
            //调用微信支付退款接口
            //  weChatPayUtil.refund(
            //          ordersDB.getNumber(), //商户订单号
            //          ordersDB.getNumber(), //商户退款单号
            //          new BigDecimal(0.01),//退款金额，单位 元
            //          new BigDecimal(0.01));//原订单金额

            //支付状态修改为 退款
            orders.setPayStatus(Orders.REFUND);
        }

        orders.setStatus(Orders.CANCELLED);
        orders.setCancelReason("用户取消");
        orders.setCancelTime(LocalDateTime.now());
        orderMapper.update(orders);

    }

    /**
     * 再来一单
     * @param id
     */
    @Transactional
    @Override
    public void repetition(Long id) {
        Long userId = BaseContext.getCurrentId();
        //获得当前订单详细信息插回购物车
        List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(id);
        for (OrderDetail orderDetail : orderDetailList) {
            ShoppingCart cart = new ShoppingCart();
            cart.setUserId(userId);
            BeanUtils.copyProperties(orderDetail, cart);
            shoppingCartMapper.insert(cart);
        }
    }


    /**
     * 订单搜索
     * @param ordersPageQueryDTO 查询参数
     * @return
     */
    @Override
    public PageResult OrderConditionSaerch(OrdersPageQueryDTO ordersPageQueryDTO) {
        // 查询订单信息
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        ordersPageQueryDTO.setUserId(BaseContext.getCurrentId());
        Page<OrderVO> orderVOS = orderMapper.select(ordersPageQueryDTO);
        // 根据订单id查询订单细节
        orderVOS.forEach(orderVO -> {
            // 创建列表将所有菜品名加入
            List<String> orderDishesList = new ArrayList<>();
            List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(orderVO.getId());
            // 通过每一个订单的id查询关联的菜品信息并放入队列
            orderDetailList.forEach(orderDetail -> {
                String s = orderDetail.getName() +":" +orderDetail.getNumber();
                orderDishesList.add(s);
            });
            // 直接使用队列转字符串放入VO
            String orderDishes = orderDishesList.toString().strip().replace("[", "").replace("]", "");
            orderVO.setOrderDishes(orderDishes);
        });
        return new PageResult(orderVOS.getTotal(), orderVOS.getResult());
    }

    /**
     * 获得订单各状态的数量
     * @return
     */
    @Override
    public OrderStatisticsVO GetOrderStatistics() {
        // 查询对应状态的数量
        Integer toBeConfirmed = orderDetailMapper.getByStatus(Orders.TO_BE_CONFIRMED);
        Integer confirmed = orderDetailMapper.getByStatus(Orders.CONFIRMED);
        Integer deliveryInProgress = orderDetailMapper.getByStatus(Orders.DELIVERY_IN_PROGRESS);
        return OrderStatisticsVO.builder()
                .toBeConfirmed(toBeConfirmed)
                .confirmed(confirmed)
                .deliveryInProgress(deliveryInProgress)
                .build();
    }

    /**
     * 查询订单详情
     * @param id
     * @return
     */
    @Override
    public OrderVO getOrderDetail(Long id) {
        OrderVO orderVO = new OrderVO();
        //根据id查询订单
        Orders order = orderMapper.getById(id);
        //根据订单查询订单细节
        List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(order.getId());

        BeanUtils.copyProperties(order, orderVO);
        orderVO.setOrderDetailList(orderDetailList);
        orderVO.setOrderDishes(orderDetailList.toString());

        return orderVO;
    }

    /**
     * 接单
     * @param id 订单id
     */
    @Override
    public void confirmOrder(Long id) {
        //判断是否可以接单
        Orders byId = orderMapper.getById(id);
        if (Objects.equals(byId.getStatus(), Orders.TO_BE_CONFIRMED)) {
            Orders orders = Orders.builder().status(Orders.CONFIRMED).id(id).build();
            orderMapper.updateStatus(orders);
        }else {
            throw new OrderBusinessException("订单不可接单");
        }
    }

    /**
     * 拒单
     * @param ordersCancelDTO
     */
    @Override
    public void rejectOrder(OrdersCancelDTO ordersCancelDTO) {
        //判断是否可以拒单
        Orders byId = orderMapper.getById(ordersCancelDTO.getId());
        if (Objects.equals(byId.getStatus(), Orders.TO_BE_CONFIRMED)) {
            Integer patStatus = byId.getPayStatus();
            //根据订单支付状态看是否需要退款
            if (Objects.equals(patStatus, Orders.PAID)) {
                //退款
                //调用微信支付退款接口
            //  weChatPayUtil.refund(
            //          ordersDB.getNumber(), //商户订单号
            //          ordersDB.getNumber(), //商户退款单号
            //          new BigDecimal(0.01),//退款金额，单位 元
            //          new BigDecimal(0.01));//原订单金额
                patStatus = Orders.REFUND;
            }
            Orders orders = Orders.builder()
                    .status(Orders.CANCELLED)
                    .id(ordersCancelDTO.getId())
                    .rejectionReason(ordersCancelDTO.getCancelReason())
                    .cancelTime(LocalDateTime.now())
                    .payStatus(patStatus)
                    .build();
            orderMapper.update(orders);
        }else {
            throw new OrderBusinessException("订单不可拒");
        }
    }

    /**
     * 派送订单
     * @param id
     */
    @Override
    public void deliberyOrder(Long id) {
        Orders byId = orderMapper.getById(id);
        if (Objects.equals(byId.getStatus(), Orders.CONFIRMED)) {
            Orders orders = Orders.builder().status(Orders.DELIVERY_IN_PROGRESS).id(id).build();
            orderMapper.updateStatus(orders);
        }else {
            throw new OrderBusinessException("订单不可派送");
        }
    }

    @Override
    public void cancelOrders(OrdersCancelDTO ordersCancelDTO) {
        // 根据id查询订单
        Orders ordersDB = orderMapper.getById(ordersCancelDTO.getId());

        // 管理端取消订单需要退款，根据订单id更新订单状态、取消原因、取消时间
        Orders orders = new Orders();
        orders.setId(ordersCancelDTO.getId());
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelReason(ordersCancelDTO.getCancelReason());
        orders.setCancelTime(LocalDateTime.now());
        orderMapper.update(orders);
    }

    @Override
    public void completeOrder(Long id) {
        // 根据id查询订单
        Orders ordersDB = orderMapper.getById(id);

        // 校验订单是否存在，并且状态为4
        if (ordersDB == null || !ordersDB.getStatus().equals(Orders.DELIVERY_IN_PROGRESS)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        Orders orders = new Orders();
        orders.setId(ordersDB.getId());
        // 更新订单状态,状态转为完成
        orders.setStatus(Orders.COMPLETED);
        orders.setDeliveryTime(LocalDateTime.now());

        orderMapper.update(orders);
    }

}

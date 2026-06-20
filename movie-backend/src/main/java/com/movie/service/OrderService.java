package com.movie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.movie.dto.CreateOrderRequest;
import com.movie.entity.Order;

public interface OrderService extends IService<Order> {
    
    /**
     * 创建订单
     */
    Long createOrder(Long userId, CreateOrderRequest request);
    
    /**
     * 支付订单
     */
    void payOrder(Long orderId, Long userId);
    
    /**
     * 取消订单
     */
    void cancelOrder(Long orderId, Long userId);
    
    /**
     * 查询用户订单列表（keyword 可选：订单号、电影名、影院名、座位、手机号模糊匹配）
     */
    Page<Order> getUserOrders(Long userId, Integer status, Integer page, Integer pageSize, String keyword);
    
    /**
     * 查询订单详情
     */
    Order getOrderDetail(Long orderId, Long userId);
    
    /**
     * 获取场次已售座位
     */
    String getSoldSeats(Long scheduleId);
}

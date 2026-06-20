package com.movie.schedule;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.movie.entity.Order;
import com.movie.entity.Schedule;
import com.movie.mapper.OrderMapper;
import com.movie.mapper.ScheduleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderTimeoutCancelJob {

    private static final int SCAN_LIMIT = 200;

    private final OrderMapper orderMapper;
    private final ScheduleMapper scheduleMapper;

    @Value("${business.payment-timeout:15}")
    private int paymentTimeoutMinutes;

    @Scheduled(fixedDelay = 60000)
    @Transactional(rollbackFor = Exception.class)
    public void autoCancelTimeoutOrders() {
        int minutes = Math.max(1, paymentTimeoutMinutes);
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(minutes);
        List<Order> timeoutOrders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getStatus, 0)
                        .le(Order::getCreateTime, deadline)
                        .orderByAsc(Order::getCreateTime)
                        .last("LIMIT " + SCAN_LIMIT)
        );
        if (timeoutOrders.isEmpty()) return;

        timeoutOrders.forEach(this::cancelOneTimeoutOrder);
    }

    private void cancelOneTimeoutOrder(Order order) {
        if (order == null || order.getId() == null) return;

        int updated = orderMapper.update(
                null,
                new LambdaUpdateWrapper<Order>()
                        .eq(Order::getId, order.getId())
                        .eq(Order::getStatus, 0)
                        .set(Order::getStatus, 3)
        );
        if (updated == 0) return;

        int seatCount = countSeats(order.getSeats());
        if (seatCount > 0 && order.getScheduleId() != null) {
            scheduleMapper.update(
                    null,
                    new LambdaUpdateWrapper<Schedule>()
                            .eq(Schedule::getId, order.getScheduleId())
                            .setSql("available_seats = available_seats + " + seatCount)
            );
        }
    }

    private int countSeats(String seats) {
        if (seats == null || seats.isBlank()) return 0;
        int count = 0;
        for (String s : seats.split(",")) {
            if (s != null && !s.isBlank()) count++;
        }
        return count;
    }
}

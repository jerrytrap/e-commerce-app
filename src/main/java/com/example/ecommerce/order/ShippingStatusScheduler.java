package com.example.ecommerce.order;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ShippingStatusScheduler {

  private static final List<OrderStatus> PROGRESSABLE_STATUSES =
      List.of(OrderStatus.PAID, OrderStatus.SHIPPED, OrderStatus.IN_DELIVERY);

  private final OrderRepository orderRepository;

  @Scheduled(cron = "${shipping.scheduler.cron:0 0 0 * * *}")
  @Transactional
  public void progressDueOrders() {
    List<Order> dueOrders =
        orderRepository.findByStatusInAndNextStatusChangeAtLessThanEqual(
            PROGRESSABLE_STATUSES, LocalDateTime.now());

    dueOrders.forEach(Order::progressShipping);

    if (!dueOrders.isEmpty()) {
      log.info("배송 상태 자동 전이: {}건 처리", dueOrders.size());
    }
  }
}

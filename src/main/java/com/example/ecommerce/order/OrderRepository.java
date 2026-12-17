package com.example.ecommerce.order;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

  List<Order> findByMemberIdOrderByCreatedAtDesc(Long memberId);

  List<Order> findByStatusInAndNextStatusChangeAtLessThanEqual(
      List<OrderStatus> statuses, LocalDateTime now);
}

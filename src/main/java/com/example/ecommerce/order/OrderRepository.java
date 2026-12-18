package com.example.ecommerce.order;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

  List<Order> findByMemberIdOrderByCreatedAtDesc(Long memberId);
}

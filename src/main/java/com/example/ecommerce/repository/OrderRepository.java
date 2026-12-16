package com.example.ecommerce.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.ecommerce.domain.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

	List<Order> findByMemberIdOrderByCreatedAtDesc(Long memberId);
}

package com.example.ecommerce.address;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, Long> {

  List<Address> findAllByMemberIdOrderByIsDefaultDescCreatedAtDesc(Long memberId);

  Optional<Address> findByIdAndMemberId(Long id, Long memberId);

  Optional<Address> findByMemberIdAndIsDefaultTrue(Long memberId);

  boolean existsByMemberId(Long memberId);
}

package com.flexmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.flexmart.entity.Address;

import java.util.List;
import java.util.Optional;

public interface AddressRepository
        extends JpaRepository<Address, Long> {

    List<Address> findByUserId(Long userId);

    List<Address> findByUserIdAndDefaultAddressTrue(Long userId);

    Optional<Address> findByIdAndUserId(Long id, Long userId);
}
package com.flexmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.flexmart.entity.Address;
import java.util.List;

public interface AddressRepository
        extends JpaRepository<Address, Long> {

    List<Address> findByUserId(Long userId);

    List<Address> findByUserIdAndDefaultAddressTrue(Long userId);
}
package com.flexmart.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.flexmart.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {

}
package com.flexmart.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.flexmart.entity.Role;
import java.util.*;
public interface RoleRepository extends JpaRepository<Role, Long> {
	Optional<Role>findByRoleName(String roleName);
}
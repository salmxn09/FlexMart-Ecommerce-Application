package com.flexmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.flexmart.entity.Categories;
import java.util.Optional;

public interface CategoryRepository
        extends JpaRepository<Categories, Long> {

    Optional<Categories> findByName(String name);

    boolean existsByName(String name);
}
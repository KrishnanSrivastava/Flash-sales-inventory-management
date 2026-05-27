// server/src/main/java/com/flashsale/repository/ProductRepository.java

package com.flashsale.repository;

import com.flashsale.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    /**
     * Fetch all active products for the frontend catalog.
     */
    List<Product> findByActiveTrue();
}
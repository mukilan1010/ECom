package com.mukil.Ecom.repo;

import com.mukil.Ecom.model.Order;
import com.mukil.Ecom.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderRepo extends JpaRepository<Order, Integer> {
    Optional<Order> findByOrderId(String orderId);
}

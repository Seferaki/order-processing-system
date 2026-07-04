package com.example.order_processing_system.repository;

import com.example.order_processing_system.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // Здесь магия: Spring сам напишет все SQL-запросы (INSERT, SELECT, DELETE) за нас!
}
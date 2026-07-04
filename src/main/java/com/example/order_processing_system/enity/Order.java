package com.example.order_processing_system.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders") // Имя таблицы в БД
@Getter
@Setter
@NoArgsConstructor // Нужен для JPA под капотом
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Автоинкремент ID (1, 2, 3...)
    private Long id;

    @Column(nullable = false)
    private String customerEmail;

    @Column(nullable = false)
    private Double totalAmount;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public Order(String customerEmail, Double totalAmount) {
        this.customerEmail = customerEmail;
        this.totalAmount = totalAmount;
        this.createdAt = LocalDateTime.now();
    }
}
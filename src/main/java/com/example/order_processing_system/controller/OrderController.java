package com.example.order_processing_system.controller;

import com.example.order_processing_system.dto.CreateOrderRequest;
import com.example.order_processing_system.entity.Order;
import com.example.order_processing_system.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;


@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<String> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        orderService.createOrder(request.getEmail(), request.getAmount());
        return ResponseEntity.ok("Заказ принят в обработку!");
    }

    // НОВЫЙ МЕТОД ДЛЯ ПОЛУЧЕНИЯ ДАННЫХ
    @GetMapping // 1. Обрабатывает HTTP GET запросы на /api/orders
    public ResponseEntity<List<Order>> getAllOrders() {
        // Запрашиваем список всех заказов из сервиса
        List<Order> orders = orderService.getAllOrders();

        // Возвращаем список со статусом 200 OK. Spring автоматически переведет Java-список в JSON-массив!
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}") // Обрабатывает GET-запросы вида /api/orders/1, /api/orders/2
    public ResponseEntity<com.example.order_processing_system.entity.Order> getOrderById(@PathVariable Long id) {
        com.example.order_processing_system.entity.Order order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
    }
}
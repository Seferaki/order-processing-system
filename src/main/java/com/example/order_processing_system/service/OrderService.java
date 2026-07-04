package com.example.order_processing_system.service;

import com.example.order_processing_system.config.ChannelConfig;
import com.example.order_processing_system.entity.Order;
import com.example.order_processing_system.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final MessageChannel orderChannel;

    // ВМЕСТО @RequiredArgsConstructor пишем конструктор руками:
    public OrderService(OrderRepository orderRepository,
                        @Qualifier(ChannelConfig.ORDER_QUEUE) MessageChannel orderChannel) {
        this.orderRepository = orderRepository;
        this.orderChannel = orderChannel;
    }

    @Transactional
    public void createOrder(String email, Double amount) {
        log.info("1. Начало создания заказа для {}", email);

        Order order = new Order();
        order.setCustomerEmail(email);
        order.setTotalAmount(amount);
        order.setCreatedAt(LocalDateTime.now());

        orderRepository.save(order);
        log.info("2. Заказ успешно сохранен в БД PostgreSQL с ID: {}", order.getId());

        // Отправляем в наш канал-очередь
        orderChannel.send(MessageBuilder.withPayload(order).build());
        log.info("4. Сообщение о заказе успешно отправлено в очередь: " + ChannelConfig.ORDER_QUEUE);
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Заказ с ID " + id + " не найден в базе данных"));
    }
}
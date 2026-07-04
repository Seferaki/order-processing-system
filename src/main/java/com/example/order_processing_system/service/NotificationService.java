package com.example.order_processing_system.service;

import com.example.order_processing_system.config.ChannelConfig;
import com.example.order_processing_system.entity.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

    // Эта аннотация автоматически подписывает метод на канал ORDER_QUEUE.
    // Точно так же в микросервисах работают аннотации @KafkaListener или @RabbitListener!
    @ServiceActivator(inputChannel = ChannelConfig.ORDER_QUEUE)
    public void handleOrderMessage(Message<Order> message) {
        // Достаем "посылку" (объект заказа) из тела сообщения
        Order order = message.getPayload();

        log.info("3. [Брокер Каналов] Поймали сообщение из очереди! Обрабатываем заказ №{}", order.getId());

        try {
            // Эмулируем отправку email (задержка 3 секунды)
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        log.info("3. [Брокер Каналов] Письмо успешно отправлено на почту: {}", order.getCustomerEmail());
    }
}
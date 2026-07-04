package com.example.order_processing_system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.messaging.MessageChannel;

@Configuration
public class ChannelConfig {

    // Имя нашей виртуальной очереди сообщений
    public static final String ORDER_QUEUE = "orderQueueChannel";

    @Bean(name = ORDER_QUEUE)
    public MessageChannel orderQueueChannel() {
        // Создаем прямой изолированный канал.
        // В больших системах это будет топик Apache Kafka или очередь RabbitMQ!
        return new DirectChannel();
    }
}
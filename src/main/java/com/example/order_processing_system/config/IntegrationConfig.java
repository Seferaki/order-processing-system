package com.example.order_processing_system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.messaging.MessageChannel;

@Configuration
public class IntegrationConfig {

    // Создаем канал-очередь, куда будут лететь уведомления о заказах
    @Bean
    public MessageChannel orderNotificationChannel() {
        return new DirectChannel();
    }
}
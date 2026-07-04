package com.example.order_processing_system.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateOrderRequest {

    @NotBlank(message = "Email не должен быть пустым")
    @Email(message = "Некорректный формат email")
    private String email;

    @NotNull(message = "Сумма должна быть указана")
    @Positive(message = "Сумма заказа должна быть больше нуля")
    private Double amount;
}
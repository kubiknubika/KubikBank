package com.kubik.bank.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
public class CreateAccountRequest {
    @NotBlank
    private String username; // Имя владельца

    @NotBlank
    private String fullName; // Полное имя

    private BigDecimal initialBalance; // Стартовый капитал (по умолчанию 0)
}
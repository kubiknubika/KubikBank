package com.kubik.bank.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
@Data
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String accountNumber; // Например, UUID или номер карты

    @Column(nullable = false)
    private BigDecimal balance; // ТОЛЬКО BigDecimal для денег!

    // Связь: Один пользователь -> Много счетов
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User owner;
}
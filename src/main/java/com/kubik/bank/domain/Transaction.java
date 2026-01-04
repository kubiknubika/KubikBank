package com.kubik.bank.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Data
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // От кого
    @ManyToOne
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;

    // Кому
    @ManyToOne
    @JoinColumn(name = "to_account_id")
    private Account toAccount;

    @Column(nullable = false)
    private BigDecimal amount;

    private LocalDateTime timestamp;

    // Автоматически ставим время при создании
    @PrePersist
    public void init() {
        this.timestamp = LocalDateTime.now();
    }
}
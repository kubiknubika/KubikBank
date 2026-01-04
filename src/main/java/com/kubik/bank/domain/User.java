package com.kubik.bank.domain;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "users") // 'user' зарезервировано в Postgres, поэтому 'users'
@Data // Lombok сгенерирует геттеры, сеттеры и toString
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    private String fullName;
}
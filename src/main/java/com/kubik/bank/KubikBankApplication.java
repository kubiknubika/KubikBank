package com.kubik.bank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Эта аннотация говорит: "Это Spring Boot приложение, сканируй все папки рядом"
@SpringBootApplication
public class KubikBankApplication {

    public static void main(String[] args) {
        // Запускаем магию
        SpringApplication.run(KubikBankApplication.class, args);
    }
}
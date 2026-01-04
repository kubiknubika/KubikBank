package com.kubik.bank.repository;

import com.kubik.bank.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    // Обычный поиск (быстро, без блокировок)
    Optional<Account> findByAccountNumber(String accountNumber);

    // Сеньорский метод: Найти и ЗАБЛОКИРОВАТЬ
    // Мы используем @Query, чтобы Spring не пытался искать поле с названием "Lock" в таблице
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.accountNumber = :accountNumber")
    Optional<Account> findByAccountNumberWithLock(String accountNumber);
    Optional<Account> findByOwner_Username(String username);
}
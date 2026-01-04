package com.kubik.bank.service;

import com.kubik.bank.domain.Account;
import com.kubik.bank.domain.Transaction;
import com.kubik.bank.domain.User;
import com.kubik.bank.dto.CreateAccountRequest;
import com.kubik.bank.dto.TransferMoneyRequest;
import com.kubik.bank.repository.AccountRepository;
import com.kubik.bank.repository.TransactionRepository;
import com.kubik.bank.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor // Автоматически создает конструктор для всех final полей (DI)
public class BankService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    // 1. Создание счета
    @Transactional
    public Account createAccount(CreateAccountRequest request) {
        // Ищем пользователя или создаем нового (упрощенно)
        User user = userRepository.findAll().stream()
                .filter(u -> u.getUsername().equals(request.getUsername()))
                .findFirst()
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setUsername(request.getUsername());
                    newUser.setFullName(request.getFullName());
                    return userRepository.save(newUser);
                });

        // Создаем счет
        Account account = new Account();
        account.setOwner(user);
        account.setAccountNumber(UUID.randomUUID().toString()); // Генерируем уникальный номер
        account.setBalance(request.getInitialBalance() != null ? request.getInitialBalance() : BigDecimal.ZERO);

        return accountRepository.save(account);
    }

    // 2. Перевод денег (Самое важное!)
    @Transactional
    public Transaction transferMoney(TransferMoneyRequest request) {
        // 2.1. Ищем отправителя и БЛОКИРУЕМ его счет (Pessimistic Lock)
        Account fromAccount = accountRepository.findByAccountNumberWithLock(request.getFromAccountNumber())
                .orElseThrow(() -> new RuntimeException("Sender account not found"));

        // 2.2. Ищем получателя
        Account toAccount = accountRepository.findByAccountNumberWithLock(request.getToAccountNumber())
                .orElseThrow(() -> new RuntimeException("Receiver account not found"));

        // 2.3. Проверяем баланс
        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient funds");
        }

        // 2.4. Переводим
        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        // 2.5. Пишем историю
        Transaction transaction = new Transaction();
        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setAmount(request.getAmount());

        return transactionRepository.save(transaction);
    }

    public Account getAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }
    public Account getAccountByUsername(String username) {
        return accountRepository.findByOwner_Username(username)
            .orElseThrow(() -> new RuntimeException("User not found in Bank"));
}
}
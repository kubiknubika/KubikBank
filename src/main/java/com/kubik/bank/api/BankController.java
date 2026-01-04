package com.kubik.bank.api;

import com.kubik.bank.domain.Account;
import com.kubik.bank.domain.Transaction;
import com.kubik.bank.dto.CreateAccountRequest;
import com.kubik.bank.dto.TransferMoneyRequest;
import com.kubik.bank.service.BankService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bank")
@RequiredArgsConstructor
public class BankController {

    private final BankService bankService;

    @PostMapping("/accounts")
    public Account createAccount(@RequestBody CreateAccountRequest request) {
        return bankService.createAccount(request);
    }

    @GetMapping("/accounts/{accountNumber}")
    public Account getAccount(@PathVariable String accountNumber) {
        return bankService.getAccount(accountNumber);
    }

    @PostMapping("/transfer")
    public Transaction transfer(@RequestBody TransferMoneyRequest request) {
        return bankService.transferMoney(request);
    }
    @GetMapping("/accounts/by-user/{username}")
    public Account getAccountByUsername(@PathVariable String username) {
        return bankService.getAccountByUsername(username);
    }
}
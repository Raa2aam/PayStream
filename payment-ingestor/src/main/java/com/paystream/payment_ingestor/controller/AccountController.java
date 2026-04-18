package com.paystream.payment_ingestor.controller;

import com.paystream.payment_ingestor.entity.Account;
import com.paystream.payment_ingestor.exception.AccountNotFoundException;
import com.paystream.payment_ingestor.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountRepository accountRepository;

    // Path variable version — for simple IDs without slashes
    @GetMapping("/{accountId}")
    public Account getAccount(@PathVariable String accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Account not found: " + accountId));
    }

    // Request param version — handles IDs with slashes like 20-15-88/43917265
    @GetMapping("/search")
    public Account getAccountByParam(
            @RequestParam String accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() ->
                        new AccountNotFoundException(
                                "Account not found: " + accountId));
    }
}
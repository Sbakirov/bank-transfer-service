package com.example.bank.service;

import com.example.bank.dto.StatementResponse;
import com.example.bank.exception.AccountNotFoundException;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public Page<StatementResponse> getStatement(
            String accountNumber,
            LocalDate from,
            LocalDate to,
            int page,
            int size
    ) {
        accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));

        LocalDateTime fromDateTime = (from != null)
                ? from.atStartOfDay()
                : LocalDate.of(1970, 1, 1).atStartOfDay();

        LocalDateTime toDateTime = (to != null)
                ? to.atTime(LocalTime.MAX)
                : LocalDateTime.now();

        Pageable pageable = PageRequest.of(page, size);

        return transactionRepository
                .findStatementByAccountNumberAndPeriod(accountNumber, fromDateTime, toDateTime, pageable)
                .map(transaction -> new StatementResponse(
                        transaction.getCreatedAt(),
                        transaction.getTransactionType(),
                        transaction.getAmount(),
                        transaction.getBalanceAfterTransaction()
                ));
    }

}

package com.example.bank.service;

import com.example.bank.dto.TransferRequest;
import com.example.bank.dto.TransferResponse;
import com.example.bank.entity.Account;
import com.example.bank.entity.Transaction;
import com.example.bank.entity.TransactionStatus;
import com.example.bank.entity.TransactionType;
import com.example.bank.exception.AccountNotFoundException;
import com.example.bank.exception.BusinessException;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionLogService transactionLogService;

    @Transactional
    public TransferResponse transfer(TransferRequest request) {

        LocalDateTime now = LocalDateTime.now();
        BigDecimal amount = request.getAmount();

        Account fromAccount = accountRepository
                .findByAccountNumber(request.getFromAccount())
                .orElseThrow(() -> new AccountNotFoundException("Sender account not found"));

        Account toAccount = accountRepository
                .findByAccountNumber(request.getToAccount())
                .orElseThrow(() -> new AccountNotFoundException("Receiver account not found"));

        if (!fromAccount.getActive() || !toAccount.getActive()) {
            saveFailedTransaction(request, amount, now);
            throw new BusinessException("One of the accounts is inactive");
        }

        if (fromAccount.getAccountNumber().equals(toAccount.getAccountNumber())) {
            saveFailedTransaction(request, amount, now);
            throw new BusinessException("Cannot transfer to the same account");
        }

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            saveFailedTransaction(request, amount, now);
            throw new BusinessException("Insufficient balance");
        }

        // списание
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));

        // зачисление
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transaction debitTransaction = new Transaction();
        debitTransaction.setFromAccount(fromAccount.getAccountNumber());
        debitTransaction.setToAccount(toAccount.getAccountNumber());
        debitTransaction.setAmount(amount);
        debitTransaction.setStatus(TransactionStatus.SUCCESS);
        debitTransaction.setTransactionType(TransactionType.DEBIT);
        debitTransaction.setBalanceAfterTransaction(fromAccount.getBalance());
        debitTransaction.setCreatedAt(now);

        Transaction creditTransaction = new Transaction();
        creditTransaction.setFromAccount(fromAccount.getAccountNumber());
        creditTransaction.setToAccount(toAccount.getAccountNumber());
        creditTransaction.setAmount(amount);
        creditTransaction.setStatus(TransactionStatus.SUCCESS);
        creditTransaction.setTransactionType(TransactionType.CREDIT);
        creditTransaction.setBalanceAfterTransaction(toAccount.getBalance());
        creditTransaction.setCreatedAt(now);

        transactionRepository.save(debitTransaction);
        transactionRepository.save(creditTransaction);

        return new TransferResponse(
                "Transfer successful",
                fromAccount.getAccountNumber(),
                toAccount.getAccountNumber(),
                amount,
                "SUCCESS"
        );
    }

    private void saveFailedTransaction(TransferRequest request, BigDecimal amount, LocalDateTime now) {

        Transaction failedTransaction = new Transaction();
        failedTransaction.setFromAccount(request.getFromAccount());
        failedTransaction.setToAccount(request.getToAccount());
        failedTransaction.setAmount(amount);
        failedTransaction.setStatus(TransactionStatus.FAILED);
        failedTransaction.setTransactionType(TransactionType.DEBIT);
        failedTransaction.setBalanceAfterTransaction(BigDecimal.ZERO);
        failedTransaction.setCreatedAt(now);

        transactionLogService.save(failedTransaction);
    }
}

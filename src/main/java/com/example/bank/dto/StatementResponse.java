package com.example.bank.dto;

import com.example.bank.entity.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class StatementResponse {

    private LocalDateTime date;
    private TransactionType type;
    private BigDecimal amount;
    private BigDecimal balanceAfterTransaction;
}

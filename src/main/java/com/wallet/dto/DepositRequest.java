package com.wallet.dto;

import java.math.BigDecimal;

public class DepositRequest {
    private Long userId;
    private BigDecimal amount;

    public DepositRequest(long l, BigDecimal bigDecimal) {
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}

package com.wallet.dto;

public class CreateWalletRequest {
    private Long userId;

    public CreateWalletRequest(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
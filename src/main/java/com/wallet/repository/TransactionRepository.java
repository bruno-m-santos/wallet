package com.wallet.repository;

import com.wallet.models.Transactions;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transactions, Long> {
    List<Transactions> findAllByWalletIdAndTimestampBetween(Long walletId, LocalDateTime start, LocalDateTime end);

}

package com.wallet.services;

import com.wallet.dto.*;
import com.wallet.models.Transactions;
import com.wallet.models.Users;
import com.wallet.models.Wallet;
import com.wallet.repository.TransactionRepository;
import com.wallet.repository.UserRepository;
import com.wallet.repository.WalletRepository;
import com.wallet.utils.TransactionTypes;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class WalletService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public WalletService(UserRepository userRepository, WalletRepository walletRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    private static final Logger log = LoggerFactory.getLogger(WalletService.class);

    public String createUser(CreateUserRequest request) {
        log.info("[CreateUser-Service] Creating user with email {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("[CreateUser-Service] Email {} already registered", request.getEmail());
            throw new IllegalStateException("Email already registered.");
        }

        Users user = new Users();
        user.setName(request.getName());
        user.setEmail(request.getEmail());

        Users saved = userRepository.save(user);
        log.info("[CreateUser-Service] User created with ID {}", saved.getId());
        return "User created with ID: " + saved.getId();
    }

    public String createWallet(CreateWalletRequest request) {
        Long userId = request.getUserId();
        log.info("[CreateWallet-Service] Creating wallet for user ID {}", userId);

        Optional<Users> optionalUser = userRepository.findById(userId);
        if (optionalUser.isEmpty()) {
            log.warn("[CreateWallet-Service] User ID {} not found", userId);
            throw new IllegalArgumentException("User not found.");
        }

        if (walletRepository.existsById(userId)) {
            log.warn("[CreateWallet-Service] Wallet already exists for user ID {}", userId);
            throw new IllegalStateException("Wallet already exists for this user.");
        }

        Wallet wallet = new Wallet();
        wallet.setUser(optionalUser.get());
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setCreatedAt(LocalDateTime.now());
        walletRepository.save(wallet);

        log.info("[CreateWallet-Service] Wallet created successfully for user ID {}", userId);
        return "Wallet created for user ID " + userId;
    }

    @Transactional
    public String deposit(DepositRequest request) {
        Long userId = request.getUserId();
        BigDecimal amount = request.getAmount();
        log.info("[Deposit-Service] Deposit of {} for user ID {}", amount, userId);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be > 0");
        }

        Wallet wallet = walletRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));

        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);

        Transactions tx = new Transactions();
        tx.setWalletId(userId);
        tx.setType(TransactionTypes.DEPOSIT);
        tx.setAmount(amount);
        tx.setTimestamp(LocalDateTime.now());
        tx.setDescription("Deposit of R$" + amount);
        transactionRepository.save(tx);

        log.info("[Deposit-Service] Deposit completed for user ID {}", userId);
        return "Deposit completed for user ID " + userId;
    }

    @Transactional
    public String withdraw(WithdrawRequest request) {
        Long userId = request.getUserId();
        BigDecimal amount = request.getAmount();
        log.info("[Withdraw-Service] Withdraw of {} for user ID {}", amount, userId);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdraw amount must be > 0");
        }

        Wallet wallet = walletRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));

        if (wallet.getBalance().compareTo(amount) < 0) {
            log.warn("[Withdraw-Service] Insufficient funds for user ID {}", userId);
            throw new IllegalStateException("Insufficient funds.");
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));
        walletRepository.save(wallet);

        Transactions tx = new Transactions();
        tx.setWalletId(userId);
        tx.setType(TransactionTypes.WITHDRAW);
        tx.setAmount(amount);
        tx.setTimestamp(LocalDateTime.now());
        tx.setDescription("Withdraw of R$" + amount);
        transactionRepository.save(tx);

        log.info("[Withdraw-Service] Withdraw completed for user ID {}", userId);
        return "Withdraw completed for user ID " + userId;
    }

    @Transactional
    public String transfer(TransferRequest request) {
        Long fromUserId = request.getFromUserId();
        Long toUserId = request.getToUserId();
        BigDecimal amount = request.getAmount();
        log.info("[Transfer-Service] Transfer of {} from user {} to user {}", amount, fromUserId, toUserId);

        if (fromUserId.equals(toUserId)) {
            throw new IllegalArgumentException("Transfers between the same wallet are not allowed.");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be > 0.");
        }

        Wallet fromWallet = walletRepository.findById(fromUserId)
                .orElseThrow(() -> new IllegalArgumentException("Sender wallet not found"));
        Wallet toWallet = walletRepository.findById(toUserId)
                .orElseThrow(() -> new IllegalArgumentException("Recipient wallet not found"));

        if (fromWallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient funds to complete the transfer.");
        }

        fromWallet.setBalance(fromWallet.getBalance().subtract(amount));
        toWallet.setBalance(toWallet.getBalance().add(amount));
        walletRepository.save(fromWallet);
        walletRepository.save(toWallet);

        Transactions debitTx = new Transactions();
        debitTx.setWalletId(fromUserId);
        debitTx.setType(TransactionTypes.TRANSFER);
        debitTx.setAmount(amount.negate());
        debitTx.setTimestamp(LocalDateTime.now());
        debitTx.setDescription("Transfer sent to user ID " + toUserId);
        debitTx.setDestinationWalletId(toUserId);

        Transactions creditTx = new Transactions();
        creditTx.setWalletId(toUserId);
        creditTx.setType(TransactionTypes.TRANSFER);
        creditTx.setAmount(amount);
        creditTx.setTimestamp(LocalDateTime.now());
        creditTx.setDescription("Transfer received from user ID " + fromUserId);
        creditTx.setDestinationWalletId(fromUserId);

        transactionRepository.save(debitTx);
        transactionRepository.save(creditTx);

        log.info("[Transfer-Service] Transfer completed successfully.");
        return "Transfer of R$" + amount + " from user " + fromUserId + " to user " + toUserId + " completed.";
    }

    public Map<String, Object> getBalanceForPeriod(Long userId, LocalDateTime start, LocalDateTime end) {
        log.info("[BalancePeriod-Service] Retrieving balance for user ID {} between {} and {}", userId, start, end);

        Wallet wallet = walletRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));

        List<Transactions> txs = transactionRepository.findAllByWalletIdAndTimestampBetween(userId, start, end);
        BigDecimal movimentado = txs.stream()
                .map(Transactions::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal saldoFinal = wallet.getBalance();
        BigDecimal saldoInicial = saldoFinal.subtract(movimentado);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("saldoInicial", saldoInicial);
        response.put("movimentadoNoPeriodo", movimentado);
        response.put("saldoFinal", saldoFinal);
        response.put("transacoes", txs);

        log.info("[BalancePeriod-Service] Completed retrieval for user ID {}", userId);
        return response;
    }

    public BigDecimal getBalance(Long userId) {
        log.info("[Balance-Service] Checking balance for user ID {}", userId);

        Wallet wallet = walletRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Wallet not found"));

        return wallet.getBalance();
    }
}

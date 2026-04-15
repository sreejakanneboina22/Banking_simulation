package com.banking.service;

import com.banking.dto.TransactionResponse;
import com.banking.exception.InsufficientFundsException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.*;
import com.banking.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Core business logic for all financial transactions.
 *
 * @Transactional on class: every public method runs in a DB transaction.
 * If any method throws an unchecked exception, the transaction is rolled back
 * automatically by Spring — ensuring no partial state is committed.
 *
 * Transfer uses a single @Transactional scope: both the debit and credit
 * are committed together or rolled back together.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final AlertService alertService;

    // ── Deposit ──────────────────────────────────────────────────────────────

    public TransactionResponse deposit(String accountNumber, BigDecimal amount, String description) {
        validateAmount(amount);

        Account account = accountService.findByAccountNumberOrThrow(accountNumber);
        accountService.validateActiveAccount(account);

        BigDecimal balanceBefore = account.getBalance();
        BigDecimal balanceAfter  = balanceBefore.add(amount);

        account.setBalance(balanceAfter);

        Transaction tx = buildTransaction(account, TransactionType.DEPOSIT,
                TransactionStatus.SUCCESS, amount, balanceBefore, balanceAfter, description);
        Transaction saved = transactionRepository.save(tx);

        log.info("Deposit {} to account {}: {} -> {}", amount, accountNumber, balanceBefore, balanceAfter);

        // Check for low-balance alert after every transaction
        alertService.checkAndAlert(account);

        return TransactionResponse.from(saved);
    }

    // ── Withdraw ─────────────────────────────────────────────────────────────

    public TransactionResponse withdraw(String accountNumber, BigDecimal amount, String description) {
        validateAmount(amount);

        Account account = accountService.findByAccountNumberOrThrow(accountNumber);
        accountService.validateActiveAccount(account);

        BigDecimal balanceBefore = account.getBalance();

        // Guard: reject the withdrawal if balance would go negative
        if (balanceBefore.compareTo(amount) < 0) {
            // Record the failed attempt for auditability
            Transaction failed = buildTransaction(account, TransactionType.WITHDRAWAL,
                    TransactionStatus.FAILED, amount, balanceBefore, balanceBefore,
                    "FAILED: Insufficient funds");
            transactionRepository.save(failed);

            throw new InsufficientFundsException(
                String.format("Insufficient funds in account %s. Balance: %.2f, Requested: %.2f",
                        accountNumber, balanceBefore, amount));
        }

        BigDecimal balanceAfter = balanceBefore.subtract(amount);
        account.setBalance(balanceAfter);

        Transaction tx = buildTransaction(account, TransactionType.WITHDRAWAL,
                TransactionStatus.SUCCESS, amount, balanceBefore, balanceAfter, description);
        Transaction saved = transactionRepository.save(tx);

        log.info("Withdrawal {} from account {}: {} -> {}", amount, accountNumber, balanceBefore, balanceAfter);
        alertService.checkAndAlert(account);

        return TransactionResponse.from(saved);
    }

    // ── Transfer ─────────────────────────────────────────────────────────────

    /**
     * Transfers funds from one account to another.
     *
     * Both accounts are updated within the SAME @Transactional context.
     * If any step fails (e.g., insufficient funds, inactive account),
     * Spring rolls back ALL changes — no money is lost or duplicated.
     *
     * Two transaction records are created:
     *   TRANSFER_OUT on the sender's account
     *   TRANSFER_IN  on the receiver's account
     */
    public List<TransactionResponse> transfer(String fromAccountNumber, String toAccountNumber,
                                              BigDecimal amount, String description) {
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException("Cannot transfer to the same account.");
        }
        validateAmount(amount);

        Account sender   = accountService.findByAccountNumberOrThrow(fromAccountNumber);
        Account receiver = accountService.findByAccountNumberOrThrow(toAccountNumber);

        accountService.validateActiveAccount(sender);
        accountService.validateActiveAccount(receiver);

        BigDecimal senderBalanceBefore   = sender.getBalance();
        BigDecimal receiverBalanceBefore = receiver.getBalance();

        if (senderBalanceBefore.compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                String.format("Insufficient funds for transfer from %s. Balance: %.2f, Requested: %.2f",
                        fromAccountNumber, senderBalanceBefore, amount));
        }

        BigDecimal senderBalanceAfter   = senderBalanceBefore.subtract(amount);
        BigDecimal receiverBalanceAfter = receiverBalanceBefore.add(amount);

        sender.setBalance(senderBalanceAfter);
        receiver.setBalance(receiverBalanceAfter);

        // Create both transaction legs
        Transaction transferOut = buildTransaction(sender, TransactionType.TRANSFER_OUT,
                TransactionStatus.SUCCESS, amount, senderBalanceBefore, senderBalanceAfter,
                description + " -> " + toAccountNumber);

        Transaction transferIn = buildTransaction(receiver, TransactionType.TRANSFER_IN,
                TransactionStatus.SUCCESS, amount, receiverBalanceBefore, receiverBalanceAfter,
                description + " <- " + fromAccountNumber);

        transactionRepository.save(transferOut);
        transactionRepository.save(transferIn);

        log.info("Transfer {} from {} to {}", amount, fromAccountNumber, toAccountNumber);
        alertService.checkAndAlert(sender);
        alertService.checkAndAlert(receiver);

        return List.of(TransactionResponse.from(transferOut), TransactionResponse.from(transferIn));
    }

    // ── Queries ──────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAllByOrderByTimestampDesc()
                .stream().map(TransactionResponse::from).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAccountTransactions(String accountNumber) {
        Account account = accountService.findByAccountNumberOrThrow(accountNumber);
        return transactionRepository.findByAccountIdOrderByTimestampDesc(account.getId())
                .stream().map(TransactionResponse::from).collect(Collectors.toList());
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Transaction amount must be greater than zero.");
        }
    }

    private Transaction buildTransaction(Account account, TransactionType type,
                                         TransactionStatus status, BigDecimal amount,
                                         BigDecimal before, BigDecimal after, String description) {
        return Transaction.builder()
                .account(account)
                .type(type)
                .status(status)
                .amount(amount)
                .balanceBefore(before)
                .balanceAfter(after)
                .description(description)
                .build();
    }
}

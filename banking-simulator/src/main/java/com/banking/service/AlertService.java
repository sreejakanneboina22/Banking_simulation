package com.banking.service;

import com.banking.model.Account;
import com.banking.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Monitors account balances and sends low-balance alerts.
 *
 * Two triggers:
 *   1. After every transaction: TransactionService calls checkAndAlert(account)
 *   2. Hourly scheduled scan: @Scheduled(fixedRate = 3_600_000) scans all accounts
 *
 * Email alerts are sent only when banking.alert.email-enabled=true.
 * When false (default), alerts are logged to the console instead — safe for local dev.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final AccountRepository accountRepository;
    private final JavaMailSender mailSender;

    @Value("${banking.alert.low-balance-threshold:500.00}")
    private BigDecimal lowBalanceThreshold;

    @Value("${banking.alert.email-enabled:false}")
    private boolean emailEnabled;

    /**
     * Called after every transaction to check a single account.
     * If balance is below the threshold, triggers sendLowBalanceAlert().
     */
    @Transactional(readOnly = true)
    public void checkAndAlert(Account account) {
        if (account.getBalance().compareTo(lowBalanceThreshold) < 0) {
            log.warn("LOW BALANCE ALERT: Account {} ({}) balance {:.2f} is below threshold {:.2f}",
                    account.getAccountNumber(), account.getHolderName(),
                    account.getBalance(), lowBalanceThreshold);
            sendLowBalanceAlert(account);
        }
    }

    /**
     * Hourly automated scan of ALL active accounts.
     * fixedRate = 3_600_000ms = 1 hour between each run start.
     * initialDelay = 60_000ms = waits 1 min after startup before first scan.
     */
    @Scheduled(fixedRate = 3_600_000, initialDelay = 60_000)
    @Transactional(readOnly = true)
    public void scheduledLowBalanceScan() {
        log.info("Running scheduled low-balance scan (threshold: {})", lowBalanceThreshold);
        List<Account> lowBalanceAccounts =
                accountRepository.findAccountsBelowBalanceThreshold(lowBalanceThreshold);

        if (lowBalanceAccounts.isEmpty()) {
            log.info("Scheduled scan: no accounts below threshold.");
            return;
        }

        log.warn("Scheduled scan found {} account(s) below threshold.", lowBalanceAccounts.size());
        lowBalanceAccounts.forEach(this::sendLowBalanceAlert);
    }

    /**
     * Sends a low-balance alert — either as an email or a console log entry.
     *
     * If emailEnabled=true, uses JavaMailSender (configured via spring.mail.* properties).
     * If emailEnabled=false (default), prints a warning to the application log.
     */
    public void sendLowBalanceAlert(Account account) {
        String subject = "Low Balance Alert — Account " + account.getAccountNumber();
        String message = String.format(
            "Dear %s,%n%nYour account %s has a low balance of %.2f.%n" +
            "The minimum recommended balance is %.2f.%n%nPlease make a deposit at your earliest convenience.%n%n" +
            "Regards,%nBanking Simulator Team",
            account.getHolderName(),
            account.getAccountNumber(),
            account.getBalance(),
            lowBalanceThreshold
        );

        if (emailEnabled) {
            try {
                SimpleMailMessage mail = new SimpleMailMessage();
                mail.setTo(account.getEmail());
                mail.setSubject(subject);
                mail.setText(message);
                mailSender.send(mail);
                log.info("Low-balance email sent to: {}", account.getEmail());
            } catch (Exception e) {
                log.error("Failed to send low-balance email to {}: {}", account.getEmail(), e.getMessage());
            }
        } else {
            // Console alert (default when email is not configured)
            log.warn("=== LOW BALANCE ALERT (console) ===");
            log.warn("Account: {} | Holder: {} | Balance: {} | Email: {}",
                    account.getAccountNumber(), account.getHolderName(),
                    account.getBalance(), account.getEmail());
        }
    }
}

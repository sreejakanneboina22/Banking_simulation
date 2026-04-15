package com.banking.service;

import com.banking.dto.AccountResponse;
import com.banking.dto.CreateAccountRequest;
import com.banking.exception.AccountInactiveException;
import com.banking.exception.AccountNotFoundException;
import com.banking.exception.DuplicateAccountException;
import com.banking.model.Account;
import com.banking.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final Random random = new Random();

    public AccountResponse createAccount(CreateAccountRequest request) {
        log.info("Creating account for: {}", request.getHolderName());

        if (accountRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateAccountException(
                "An account with email '" + request.getEmail() + "' already exists.");
        }

        Account account = Account.builder()
                .accountNumber(generateUniqueAccountNumber())
                .holderName(request.getHolderName())
                .email(request.getEmail())
                .balance(request.getInitialBalance())
                .accountType(request.getAccountType())
                .active(true)
                .build();

        Account saved = accountRepository.save(account);
        log.info("Account created: {} for {}", saved.getAccountNumber(), saved.getHolderName());
        return AccountResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(String accountNumber) {
        return AccountResponse.from(findByAccountNumberOrThrow(accountNumber));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll()
                .stream()
                .map(AccountResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(String accountNumber) {
        return findByAccountNumberOrThrow(accountNumber).getBalance();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getBankSummary() {
        List<Account> all = accountRepository.findAll();
        BigDecimal totalBalance = all.stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalAccounts", all.size());
        summary.put("activeAccounts", all.stream().filter(Account::isActive).count());
        summary.put("totalBalance", totalBalance);
        return summary;
    }

    public AccountResponse deactivateAccount(String accountNumber) {
        Account account = findByAccountNumberOrThrow(accountNumber);
        account.setActive(false);
        log.info("Account {} deactivated", accountNumber);
        return AccountResponse.from(accountRepository.save(account));
    }

    public AccountResponse reactivateAccount(String accountNumber) {
        Account account = findByAccountNumberOrThrow(accountNumber);
        account.setActive(true);
        log.info("Account {} reactivated", accountNumber);
        return AccountResponse.from(accountRepository.save(account));
    }

    // Package-private: used by TransactionService
    Account findByAccountNumberOrThrow(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("account_number", accountNumber));
    }

    void validateActiveAccount(Account account) {
        if (!account.isActive()) {
            throw new AccountInactiveException(account.getAccountNumber());
        }
    }

    private String generateUniqueAccountNumber() {
        String accountNumber;
        do {
            long number = 100_000_000L + (long)(random.nextDouble() * 900_000_000L);
            accountNumber = "ACC" + number;
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }
}

package com.banking.service;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.TransactionStatus;
import com.banking.model.TransactionType;
import com.banking.repository.AccountRepository;
import com.banking.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Generates formatted plain-text report files for accounts and the bank.
 * Reports are saved to the directory configured in banking.reports.output-dir.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ReportService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;

    @Value("${banking.reports.output-dir:reports/}")
    private String reportsDir;

    private static final DateTimeFormatter FILE_FMT    = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");
    private static final String DIVIDER  = "=".repeat(70);
    private static final String TDIVIDER = "-".repeat(70);

    /**
     * Generates a full account statement with all transactions.
     *
     * @param accountNumber the account to generate the statement for
     * @return filename of the generated report
     */
    public String generateAccountStatement(String accountNumber) throws IOException {
        Account account = accountService.findByAccountNumberOrThrow(accountNumber);
        List<Transaction> transactions =
                transactionRepository.findByAccountIdOrderByTimestampDesc(account.getId());

        Files.createDirectories(Paths.get(reportsDir));
        String filename = reportsDir + "statement_" + accountNumber + "_"
                        + LocalDateTime.now().format(FILE_FMT) + ".txt";

        try (PrintWriter w = new PrintWriter(new FileWriter(filename))) {
            w.println(DIVIDER);
            w.println("            BANKING SIMULATOR — ACCOUNT STATEMENT");
            w.println(DIVIDER);
            w.printf("  Report Generated : %s%n", LocalDateTime.now().format(DISPLAY_FMT));
            w.printf("  Account Number   : %s%n", account.getAccountNumber());
            w.printf("  Account Holder   : %s%n", account.getHolderName());
            w.printf("  Email            : %s%n", account.getEmail());
            w.printf("  Account Type     : %s%n", account.getAccountType());
            w.printf("  Current Balance  : %.2f%n", account.getBalance());
            w.printf("  Account Status   : %s%n", account.isActive() ? "ACTIVE" : "INACTIVE");
            w.printf("  Opened On        : %s%n", account.getCreatedAt().format(DISPLAY_FMT));
            w.println(DIVIDER);
            w.println();

            if (transactions.isEmpty()) {
                w.println("  No transactions found.");
            } else {
                w.println("  TRANSACTION HISTORY");
                w.println(TDIVIDER);
                w.printf("  %-6s  %-13s  %-8s  %-13s  %-13s  %s%n",
                        "TXN ID", "TYPE", "STATUS", "AMOUNT", "BALANCE AFTER", "DATE");
                w.println(TDIVIDER);

                BigDecimal totalCredits = BigDecimal.ZERO;
                BigDecimal totalDebits  = BigDecimal.ZERO;

                for (Transaction tx : transactions) {
                    boolean isCredit = tx.getType() == TransactionType.DEPOSIT
                                    || tx.getType() == TransactionType.TRANSFER_IN;
                    w.printf("  %-6d  %-13s  %-8s  %+13.2f  %13.2f  %s%n",
                            tx.getId(), tx.getType(), tx.getStatus(),
                            isCredit ? tx.getAmount() : tx.getAmount().negate(),
                            tx.getBalanceAfter(),
                            tx.getTimestamp().format(DISPLAY_FMT));

                    if (isCredit && tx.getStatus() == TransactionStatus.SUCCESS)
                        totalCredits = totalCredits.add(tx.getAmount());
                    else if (!isCredit && tx.getStatus() == TransactionStatus.SUCCESS)
                        totalDebits = totalDebits.add(tx.getAmount());
                }

                w.println(TDIVIDER);
                w.printf("  Total Credits : %.2f%n", totalCredits);
                w.printf("  Total Debits  : %.2f%n", totalDebits);
                w.printf("  Net Movement  : %.2f%n", totalCredits.subtract(totalDebits));
            }

            w.println();
            w.println(DIVIDER);
            w.println("               END OF STATEMENT");
            w.println(DIVIDER);
        }

        log.info("Account statement generated: {}", filename);
        return filename;
    }

    /**
     * Generates a bank-wide summary report covering all accounts.
     *
     * @return filename of the generated report
     */
    public String generateBankSummaryReport() throws IOException {
        List<Account> accounts = accountRepository.findAll();
        Files.createDirectories(Paths.get(reportsDir));
        String filename = reportsDir + "bank_summary_" + LocalDateTime.now().format(FILE_FMT) + ".txt";

        try (PrintWriter w = new PrintWriter(new FileWriter(filename))) {
            w.println(DIVIDER);
            w.println("            BANKING SIMULATOR — BANK SUMMARY REPORT");
            w.println(DIVIDER);
            w.printf("  Report Generated : %s%n", LocalDateTime.now().format(DISPLAY_FMT));
            w.printf("  Total Accounts   : %d%n", accounts.size());
            w.printf("  Active Accounts  : %d%n", accounts.stream().filter(Account::isActive).count());
            w.println(DIVIDER);
            w.println();

            BigDecimal total = BigDecimal.ZERO;
            w.printf("  %-6s  %-20s  %-10s  %-8s  %12s%n",
                    "ID", "HOLDER NAME", "TYPE", "STATUS", "BALANCE");
            w.println(TDIVIDER);

            for (Account acc : accounts) {
                w.printf("  %-6d  %-20s  %-10s  %-8s  %12.2f%n",
                        acc.getId(), acc.getHolderName(), acc.getAccountType(),
                        acc.isActive() ? "ACTIVE" : "INACTIVE", acc.getBalance());
                total = total.add(acc.getBalance());
            }

            w.println(TDIVIDER);
            w.printf("  Total Assets Under Management : %.2f%n", total);
            if (!accounts.isEmpty()) {
                w.printf("  Average Balance               : %.2f%n",
                        total.divide(BigDecimal.valueOf(accounts.size()), 2, RoundingMode.HALF_UP));
            }

            w.println();
            w.println(DIVIDER);
            w.println("               END OF REPORT");
            w.println(DIVIDER);
        }

        log.info("Bank summary report generated: {}", filename);
        return filename;
    }

    /**
     * Lists all report filenames in the reports directory.
     * Returns an empty list if the directory does not exist yet.
     */
    public List<String> listReports() throws IOException {
        if (!Files.exists(Paths.get(reportsDir))) {
            return List.of();
        }
        return Files.list(Paths.get(reportsDir))
                .map(p -> p.getFileName().toString())
                .filter(name -> name.endsWith(".txt"))
                .sorted()
                .toList();
    }

    /**
     * Reads and returns the raw content of a specific report file.
     */
    public String readReport(String filename) throws IOException {
        return Files.readString(Paths.get(reportsDir + filename));
    }
}

package com.banking.controller;
import com.banking.dto.AccountResponse;
import com.banking.repository.AccountRepository;
import com.banking.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ReportController {
    private final ReportService reportService;
    private final AccountRepository accountRepository;

    @Value("${banking.alert.low-balance-threshold:500.00}")
    private BigDecimal lowBalanceThreshold;

    @GetMapping("/account/{accountNumber}/statement")
    public ResponseEntity<Map<String, String>> generateAccountStatement(@PathVariable String accountNumber) throws IOException {
        String filename = reportService.generateAccountStatement(accountNumber);
        return ResponseEntity.ok(Map.of("message", "Statement generated", "filename", filename));
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, String>> generateBankSummary() throws IOException {
        String filename = reportService.generateBankSummaryReport();
        return ResponseEntity.ok(Map.of("message", "Bank summary generated", "filename", filename));
    }

    @GetMapping("/list")
    public ResponseEntity<List<String>> listReports() throws IOException {
        return ResponseEntity.ok(reportService.listReports());
    }

    @GetMapping("/{filename}")
    public ResponseEntity<String> readReport(@PathVariable String filename) throws IOException {
        return ResponseEntity.ok(reportService.readReport(filename));
    }

    @GetMapping("/alerts/low-balance")
    public ResponseEntity<List<AccountResponse>> getLowBalanceAccounts() {
        return ResponseEntity.ok(
            accountRepository.findAccountsBelowBalanceThreshold(lowBalanceThreshold)
                .stream().map(AccountResponse::from).collect(Collectors.toList())
        );
    }
}

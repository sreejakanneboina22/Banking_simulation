package com.banking;
import com.banking.dto.CreateAccountRequest;
import com.banking.dto.TransactionResponse;
import com.banking.exception.*;
import com.banking.model.AccountType;
import com.banking.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BankingSimulatorApplicationTests {
    @Autowired private AccountService accountService;
    @Autowired private TransactionService transactionService;

    private String newAccount(String name, String email, double balance, AccountType type) {
        CreateAccountRequest r = new CreateAccountRequest();
        r.setHolderName(name); r.setEmail(email);
        r.setInitialBalance(BigDecimal.valueOf(balance)); r.setAccountType(type);
        return accountService.createAccount(r).getAccountNumber();
    }

    @Test void contextLoads() { assertNotNull(accountService); }

    @Test void testDeposit_shouldIncreaseBalance() {
        String acc = newAccount("A","a@t.com",1000.0,AccountType.SAVINGS);
        transactionService.deposit(acc, BigDecimal.valueOf(500.0), "Salary");
        assertEquals(0, accountService.getBalance(acc).compareTo(BigDecimal.valueOf(1500.0)));
    }

    @Test void testWithdrawal_shouldDecreaseBalance() {
        String acc = newAccount("B","b@t.com",2000.0,AccountType.CHECKING);
        transactionService.withdraw(acc, BigDecimal.valueOf(300.0), "ATM");
        assertEquals(0, accountService.getBalance(acc).compareTo(BigDecimal.valueOf(1700.0)));
    }

    @Test void testOverdraft_shouldThrowInsufficientFundsException() {
        String acc = newAccount("C","c@t.com",100.0,AccountType.SAVINGS);
        assertThrows(InsufficientFundsException.class, () ->
            transactionService.withdraw(acc, BigDecimal.valueOf(500.0), "Overdraft"));
    }

    @Test void testTransfer_shouldDebitSenderAndCreditReceiver() {
        String s = newAccount("S","s@t.com",5000.0,AccountType.SAVINGS);
        String r = newAccount("R","r@t.com",1000.0,AccountType.CHECKING);
        List<TransactionResponse> res = transactionService.transfer(s,r,BigDecimal.valueOf(1000.0),"Rent");
        assertEquals(0, accountService.getBalance(s).compareTo(BigDecimal.valueOf(4000.0)));
        assertEquals(0, accountService.getBalance(r).compareTo(BigDecimal.valueOf(2000.0)));
        assertEquals(2, res.size());
    }

    @Test void testInvalidAmount_shouldThrowInvalidAmountException() {
        String acc = newAccount("D","d@t.com",500.0,AccountType.CURRENT);
        assertThrows(InvalidAmountException.class, () ->
            transactionService.deposit(acc, BigDecimal.valueOf(-100.0), "Neg"));
    }

    @Test void testDeactivateAccount_shouldPreventTransactions() {
        String acc = newAccount("E","e@t.com",1000.0,AccountType.SAVINGS);
        accountService.deactivateAccount(acc);
        assertThrows(AccountInactiveException.class, () ->
            transactionService.deposit(acc, BigDecimal.valueOf(100.0), "Inactive"));
    }

    @Test void testSameAccountTransfer_shouldThrowIllegalArgument() {
        String acc = newAccount("F","f@t.com",1000.0,AccountType.SAVINGS);
        assertThrows(IllegalArgumentException.class, () ->
            transactionService.transfer(acc,acc,BigDecimal.valueOf(100.0),"Self"));
    }
}

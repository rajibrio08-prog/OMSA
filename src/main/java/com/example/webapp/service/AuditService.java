package com.example.webapp.service;

import com.example.webapp.model.BankAccount;
import com.example.webapp.model.Transaction;
import com.example.webapp.repository.BankAccountRepository;
import com.example.webapp.repository.TransactionRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditService {

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private TransactionRepository transactionRepository;
    
    // ব্যালেন্স তথ্য সহ অ্যাকাউন্টের একটি ক্লাস তৈরি (NEW FIELDS ADDED BELOW)
    public static class BankAccountInfo {
        public Long id;
        public String accountName;
        public BigDecimal currentBalance;

        // --- NEW FIELDS (added without removing anything) ---
        public LocalDate lastTransactionDate;
        public String lastTransactionType;

        public BankAccountInfo(Long id, String accountName, BigDecimal currentBalance) {
            this.id = id;
            this.accountName = accountName;
            this.currentBalance = currentBalance;
        }

        // NEW: overloaded constructor to include last transaction info
        public BankAccountInfo(Long id, String accountName, BigDecimal currentBalance,
                               LocalDate lastTransactionDate, String lastTransactionType) {
            this.id = id;
            this.accountName = accountName;
            this.currentBalance = currentBalance;
            this.lastTransactionDate = lastTransactionDate;
            this.lastTransactionType = lastTransactionType;
        }
    }

    /**
     * প্রতিটি অ্যাকাউন্টের বর্তমান ব্যালেন্স গণনা করে।
     */
    public List<BankAccountInfo> getAllAccountBalances() {
        List<BankAccount> accounts = bankAccountRepository.findAll();

        return accounts.stream().map(account -> {

            // Opening Balance + Net Transaction Amount
            BigDecimal netTransactionAmount = transactionRepository.calculateNetTransactionAmount(account.getId());
            BigDecimal currentBalance = account.getOpeningBalance().add(netTransactionAmount);

            // --- NEW: Fetch last transaction ---
            Transaction lastTx = transactionRepository.findTopByAccountOrderByTransactionDateDesc(account);

            LocalDate lastDate = lastTx != null ? lastTx.getTransactionDate() : null;
            String lastType = lastTx != null ? lastTx.getType() : null;

            // --- Return new extended object with new fields ---
            return new BankAccountInfo(
                    account.getId(),
                    account.getAccountName(),
                    currentBalance,
                    lastDate,
                    lastType
            );
        }).collect(Collectors.toList());
    }

    /**
     * সব অ্যাকাউন্টের মোট বর্তমান ব্যালেন্স গণনা করে।
     */
    public BigDecimal getTotalCurrentBalance() {
        return getAllAccountBalances().stream()
                .map(info -> info.currentBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * একটি নতুন লেনদেন সংরক্ষণ করে এবং অ্যাকাউন্টের ব্যালেন্স আপডেট করে।
     * (Modified only to accept custom date)
     */
    public void saveTransaction(Long accountId, BigDecimal amount, String type, String description, LocalDate transactionDate) {
        BankAccount account = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Bank Account not found for ID: " + accountId));

        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setAmount(amount);
        transaction.setType(type.toUpperCase());
        transaction.setDescription(description);

        // --- NEW: use passed date or current date ---
        transaction.setTransactionDate(transactionDate != null ? transactionDate : LocalDate.now());

        transactionRepository.save(transaction);
    }

    // ORIGINAL METHOD kept 100% untouched
    public void saveTransaction(Long accountId, BigDecimal amount, String type, String description) {
        saveTransaction(accountId, amount, type, description, LocalDate.now());
    }
    
    /**
     * অ্যাপ্লিকেশন স্টার্ট করার সময় প্রাথমিক ব্যাংক অ্যাকাউন্ট ডেটা তৈরি করে।
     */
    @PostConstruct
    public void setupInitialData() {
        if (bankAccountRepository.count() == 0) {
            
            BankAccount acc1 = new BankAccount();
            acc1.setAccountName("YES Bank - Savings");
            acc1.setOpeningBalance(new BigDecimal("10000.00"));
            bankAccountRepository.save(acc1);

            BankAccount acc2 = new BankAccount();
            acc2.setAccountName("ICIC Bank");
            acc2.setOpeningBalance(new BigDecimal("50000.00"));
            bankAccountRepository.save(acc2);

            BankAccount acc3 = new BankAccount();
            acc3.setAccountName("SBI Bank");
            acc3.setOpeningBalance(new BigDecimal("5000.00"));
            bankAccountRepository.save(acc3);
            
            BankAccount acc4 = new BankAccount();
            acc4.setAccountName("HDFC Bank");
            acc4.setOpeningBalance(new BigDecimal("100000.00"));
            bankAccountRepository.save(acc4);
            
            BankAccount acc5 = new BankAccount();
            acc5.setAccountName("IDBI Bank");
            acc5.setOpeningBalance(new BigDecimal("2000.00"));
            bankAccountRepository.save(acc5);
            
            System.out.println("5 initial Bank Accounts created.");

            saveTransaction(acc1.getId(), new BigDecimal("2000.00"), "DEPOSIT", "Initial Deposit");
            saveTransaction(acc2.getId(), new BigDecimal("500.00"), "DEBIT", "Rent Payment");

            System.out.println("Initial Transactions created.");
        }
    }
}

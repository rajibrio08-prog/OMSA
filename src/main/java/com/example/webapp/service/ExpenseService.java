package com.example.webapp.service;

import com.example.webapp.model.Expense;
import com.example.webapp.dto.ExpenseDto;
import com.example.webapp.model.BankAccount;
import com.example.webapp.repository.ExpenseRepository;
import com.example.webapp.repository.BankAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@Service
public class ExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private AuditService auditService;

    // ---------------- SAVE EXPENSE ----------------

    @Transactional
    public Expense saveExpense(ExpenseDto expenseDto) {

        Long bankAccountId = expenseDto.getBankAccountId();
        if (bankAccountId == null) {
            throw new IllegalArgumentException("Bank Account ID must be provided for the expense.");
        }

        BankAccount bankAccount = bankAccountRepository.findById(bankAccountId)
                .orElseThrow(() -> new RuntimeException("Bank Account not found"));

        Expense expense = new Expense();
        expense.setAmount(expenseDto.getAmount());
        expense.setExpenseDate(expenseDto.getExpenseDate());
        expense.setName(expenseDto.getName());
        expense.setRemark(expenseDto.getRemark());

        if (expenseDto.getAccountId() == null)
            throw new IllegalArgumentException("Expense Category ID cannot be null");

        expense.setAccountId(expenseDto.getAccountId());
        expense.setBankAccount(bankAccount);

        return saveExpense(expense, bankAccountId);
    }

    @Transactional
    public Expense saveExpense(Expense expense, Long bankAccountId) {

        BankAccount bankAccount = bankAccountRepository.findById(bankAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Bank Account ID"));

        expense.setBankAccount(bankAccount);

        Expense savedExpense = expenseRepository.save(expense);

        auditService.saveTransaction(
                bankAccountId,
                savedExpense.getAmount(),
                "DEBIT",
                "Expense: " + savedExpense.getName()
                        + (savedExpense.getRemark() != null ? " (" + savedExpense.getRemark() + ")" : "")
        );

        return savedExpense;
    }

    // ---------------- GET EXPENSE LIST ----------------

    @Transactional(readOnly = true)
    public List<Expense> getExpensesBetweenDates(LocalDate startDate, LocalDate endDate) {
        List<Expense> expenses =
                expenseRepository.findByExpenseDateBetweenOrderByExpenseDateAsc(startDate, endDate);

        // Initialize lazy bankAccount so Thymeleaf can use it safely
        for (Expense e : expenses) {
            if (e.getBankAccount() != null) {
                e.getBankAccount().getAccountName();
            }
        }
        return expenses;
    }

    // ---------------- GET TOTAL EXPENSE ----------------

    @Transactional(readOnly = true)
    public BigDecimal getTotalExpenseForDate(LocalDate startDate, LocalDate endDate) {
        BigDecimal sum = expenseRepository.sumAmountBetweenDates(startDate, endDate);
        return sum != null ? sum : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public BigDecimal calculateTotalExpenses() {
        BigDecimal sum = expenseRepository.sumAllAmounts();
        return sum != null ? sum : BigDecimal.ZERO;
    }
	


@Transactional(readOnly = true)
public List<Expense> getExpensesByDateAndCategory(LocalDate start, LocalDate end, Long categoryId) {
    List<Expense> expenses = expenseRepository
            .findByExpenseDateBetweenAndAccountIdOrderByExpenseDateAsc(start, end, categoryId);

    for (Expense e : expenses) {
        if (e.getBankAccount() != null) {
            e.getBankAccount().getAccountName();
        }
    }
    return expenses;
}

// এক বা একাধিক category অনুযায়ী expenses fetch করার জন্য
@Transactional(readOnly = true)
public List<Expense> getExpensesByCategoryAndDate(LocalDate start, LocalDate end, Long categoryId) {
    return expenseRepository.findByExpenseDateBetweenAndAccountIdOrderByExpenseDateAsc(start, end, categoryId);
}

// এক বা একাধিক category অনুযায়ী total expense calculate করার জন্য
@Transactional(readOnly = true)
public BigDecimal getTotalExpenseForCategoryAndDate(LocalDate start, LocalDate end, Long categoryId) {
    BigDecimal sum = expenseRepository.sumAmountByDateAndCategory(start, end, categoryId);
    return sum != null ? sum : BigDecimal.ZERO;
}


    // ---------------- MONTHLY REPORT EXCEL ----------------

    @Transactional(readOnly = true)
    public ByteArrayOutputStream generateMonthlyReport(YearMonth yearMonth) throws IOException {

        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        List<Expense> expenses = getExpensesBetweenDates(start, end);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Monthly Expenses");

        String[] headers = {"Expense Date", "Amount", "Name", "Remark", "Paid From Account"};
        Row headerRow = sheet.createRow(0);

        for (int i = 0; i < headers.length; i++)
            headerRow.createCell(i).setCellValue(headers[i]);

        int rowNo = 1;

        for (Expense e : expenses) {
            Row row = sheet.createRow(rowNo++);
            row.createCell(0).setCellValue(e.getExpenseDate().toString());
            row.createCell(1).setCellValue(e.getAmount().doubleValue());
            row.createCell(2).setCellValue(e.getName());
            row.createCell(3).setCellValue(e.getRemark());
            row.createCell(4).setCellValue(
                    e.getBankAccount() != null ? e.getBankAccount().getAccountName() : "N/A");
        }

        for (int i = 0; i < headers.length; i++)
            sheet.autoSizeColumn(i);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();

        return out;
    }
}

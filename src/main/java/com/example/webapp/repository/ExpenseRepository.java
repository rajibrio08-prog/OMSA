package com.example.webapp.repository;

import com.example.webapp.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
	
	// নির্দিষ্ট category অনুযায়ী expense fetch
List<Expense> findByExpenseDateBetweenAndAccountIdOrderByExpenseDateAsc(LocalDate start, LocalDate end, Long accountId);

// নির্দিষ্ট category অনুযায়ী total expense calculate
@Query("SELECT SUM(e.amount) FROM Expense e WHERE e.expenseDate BETWEEN :start AND :end AND e.accountId = :categoryId")
BigDecimal sumAmountByDateAndCategory(@Param("start") LocalDate start,
                                      @Param("end") LocalDate end,
                                      @Param("categoryId") Long categoryId);


    List<Expense> findByExpenseDateBetweenOrderByExpenseDateAsc(LocalDate start, LocalDate end);

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.expenseDate >= :start AND e.expenseDate <= :end")
    BigDecimal sumAmountBetweenDates(@Param("start") LocalDate start,
                                     @Param("end") LocalDate end);

    @Query("SELECT SUM(e.amount) FROM Expense e")
    BigDecimal sumAllAmounts();
	
}

package com.financetracker.repository;

import com.financetracker.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUserIdOrderByDateDesc(Long userId);

    List<Expense> findTop5ByUserIdOrderByDateDesc(Long userId);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user.id = :userId")
    BigDecimal sumAmountByUserId(@Param("userId") Long userId);

    @Query("SELECT e.category, SUM(e.amount) FROM Expense e WHERE e.user.id = :userId GROUP BY e.category")
    List<Object[]> findExpenseByCategory(@Param("userId") Long userId);

    @Query("SELECT FUNCTION('DATE_FORMAT', e.date, '%Y-%m') as month, SUM(e.amount) as total " +
           "FROM Expense e WHERE e.user.id = :userId " +
           "AND e.date >= :startDate " +
           "GROUP BY FUNCTION('DATE_FORMAT', e.date, '%Y-%m') " +
           "ORDER BY month ASC")
    List<Object[]> findMonthlyExpenseByUserId(@Param("userId") Long userId, @Param("startDate") LocalDate startDate);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user.id = :userId " +
           "AND e.date BETWEEN :startDate AND :endDate")
    BigDecimal sumAmountByUserIdBetweenDates(@Param("userId") Long userId,
                                             @Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user.id = :userId " +
           "AND e.category = :category " +
           "AND e.date BETWEEN :startDate AND :endDate")
    BigDecimal sumAmountByUserIdAndCategoryBetweenDates(@Param("userId") Long userId,
                                                         @Param("category") String category,
                                                         @Param("startDate") LocalDate startDate,
                                                         @Param("endDate") LocalDate endDate);

    boolean existsByIdAndUserId(Long id, Long userId);
}

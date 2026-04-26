package com.financetracker.repository;

import com.financetracker.entity.Income;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface IncomeRepository extends JpaRepository<Income, Long> {

    List<Income> findByUserIdOrderByDateDesc(Long userId);

    List<Income> findTop5ByUserIdOrderByDateDesc(Long userId);

    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Income i WHERE i.user.id = :userId")
    BigDecimal sumAmountByUserId(@Param("userId") Long userId);

    @Query("SELECT FUNCTION('DATE_FORMAT', i.date, '%Y-%m') as month, SUM(i.amount) as total " +
           "FROM Income i WHERE i.user.id = :userId " +
           "AND i.date >= :startDate " +
           "GROUP BY FUNCTION('DATE_FORMAT', i.date, '%Y-%m') " +
           "ORDER BY month ASC")
    List<Object[]> findMonthlyIncomeByUserId(@Param("userId") Long userId, @Param("startDate") LocalDate startDate);

    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Income i WHERE i.user.id = :userId " +
           "AND i.date BETWEEN :startDate AND :endDate")
    BigDecimal sumAmountByUserIdBetweenDates(@Param("userId") Long userId,
                                             @Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Income i WHERE i.user.id = :userId " +
           "AND i.source = :source " +
           "AND i.date BETWEEN :startDate AND :endDate")
    BigDecimal sumAmountByUserIdAndSourceBetweenDates(@Param("userId") Long userId,
                                                      @Param("source") String source,
                                                      @Param("startDate") LocalDate startDate,
                                                      @Param("endDate") LocalDate endDate);

    boolean existsByIdAndUserId(Long id, Long userId);
}

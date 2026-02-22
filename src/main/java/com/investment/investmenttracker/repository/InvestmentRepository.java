package com.investment.investmenttracker.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.investment.investmenttracker.model.Investment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;


@Repository
public interface InvestmentRepository extends JpaRepository<Investment, Long> {
    @Query("SELECT SUM(i.amountInPln) FROM Investment i")
    BigDecimal sumAllInvestments();

    @Query("SELECT SUM(i.amountInPln) FROM Investment i WHERE i.user.id = :userId")
    BigDecimal sumAllInvestmentsByUser(@Param("userId") Long userId);

    @Query("SELECT SUM(i.amount) FROM Investment i WHERE i.currency_name = :currency")
    BigDecimal sumAllInvestmentsInCurrency(@Param("currency")String currency);

    @Query("SELECT SUM(i.amount) FROM Investment i WHERE i.currency_name = :currency AND i.user.id = :userId")
    BigDecimal sumAllInvestmentsByUserInCurrency(@Param("userId") Long userId,@Param("currency")String currency);

    @Query("SELECT i FROM Investment i WHERE i.currency_name = :currency")
    List<Investment> findAllByCurrencyName(@Param("currency") String currency);

    @Query("SELECT i FROM Investment i WHERE i.user.id = :userId")
    List<Investment> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT i FROM Investment i WHERE i.user.id = :userId AND i.currency_name = :currency")
    List<Investment> findAllInvestmentsByUserInCurrency(@Param("userId") long userId, @Param("currency") String currency);

    boolean existsByUserId(long userId);

    @Transactional
    @Modifying
    long deleteByUserId(long userId);
}

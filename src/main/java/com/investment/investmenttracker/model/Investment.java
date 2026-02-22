package com.investment.investmenttracker.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity //tablica
@Table(name = "investments")
@Data //dla lombok'a - automatycznie generuje getery,setery,toString
@NoArgsConstructor// dla lombok'a jest potrzebny pusty konstruktor dla hibernata
public class Investment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotNull(message = "Amount is mandatory")
    @DecimalMin(value = "0.00",message = "Amount must be equal or greater than 0")
    private BigDecimal amount;
    @NotBlank(message = "Currency is mandatory")
    private String currency_name;

    private LocalDateTime createdAt;
    private BigDecimal amountInPln;
    private LocalDate exchangeRateDate;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "user_id",nullable = false)
    User user;

    public Investment(BigDecimal amount, String currency_name){
        this.amount = amount;
        this.currency_name = currency_name;
        this.createdAt = LocalDateTime.now();
    }
}
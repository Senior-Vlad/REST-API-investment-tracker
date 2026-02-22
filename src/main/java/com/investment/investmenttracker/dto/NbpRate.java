package com.investment.investmenttracker.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class NbpRate {
    private double mid;  // 0.3...
    private LocalDate effectiveDate;  // ****-**-**
}

package com.investment.investmenttracker.dto;

import lombok.Data;
import java.util.List;

@Data
public class NbpResponse {
    private String code;
    private List<NbpRate> rates;
}

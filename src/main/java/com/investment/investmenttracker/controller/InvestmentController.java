package com.investment.investmenttracker.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.investment.investmenttracker.model.Investment;
import com.investment.investmenttracker.service.InvestmentService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/investments")
public class InvestmentController {
    private final InvestmentService investmentService;

    public InvestmentController(InvestmentService investmentService) {
        this.investmentService = investmentService;
    }

    @GetMapping
    public List<Investment> getAllInvestments(@RequestParam(required = false) String currency) {
        if (currency != null && !currency.isBlank()) {
            return investmentService.getAllInvestmentsInCurrency(currency.trim().toUpperCase());
        }
        return investmentService.getAllInvestments();
    }

    @GetMapping("/{id}")
    public Investment getInvestmentById(@PathVariable long id) {
        return investmentService.getInvestmentById(id);
    }

    @GetMapping("/summary")
    public ResponseEntity<BigDecimal> getTotalInvestmentsInCurrency(@RequestParam(required = false) String currency) {
        if (currency == null || currency.isBlank()) {
            BigDecimal total = investmentService.getTotalInvestments();
            return ResponseEntity.ok(total);
        }
        BigDecimal total = investmentService.getTotalInvestmentsInCurrency(currency.trim().toUpperCase());
        return ResponseEntity.ok(total);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Investment> updateInvestment(@PathVariable long id, @Valid @RequestBody Investment investment) {
        Investment investmentToUpdate = investmentService.updateInvestment(id, investment);
        return ResponseEntity.ok(investmentToUpdate);
    }

    @PatchMapping("/{id}/balance")
    public ResponseEntity<Investment> adjustInvestmentBalance(@PathVariable long id, @RequestParam BigDecimal amount) {
        Investment updatedInvestment = investmentService.adjustBalance(id, amount);
        return ResponseEntity.ok(updatedInvestment);
    }

    @PatchMapping("/{id}/currency")
    public ResponseEntity<Investment> changeCurrency(@PathVariable long id, @RequestParam String currency) {
        Investment updatedInvestment = investmentService.changeCurrencyName(id, currency);
        return ResponseEntity.ok(updatedInvestment);
    }

    @PatchMapping("/{id}/user")
    public ResponseEntity<Investment> changeUser(@PathVariable long id, @RequestParam long userId) {
        Investment updatedInvestment = investmentService.changeUser(id, userId);
        return ResponseEntity.ok(updatedInvestment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvestment(@PathVariable long id) {
        investmentService.deleteInvestmentById(id);
        return ResponseEntity.noContent().build();
    }
}

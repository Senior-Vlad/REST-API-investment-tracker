package com.investment.investmenttracker.controller;

import com.investment.investmenttracker.model.Investment;
import com.investment.investmenttracker.model.User;
import com.investment.investmenttracker.service.InvestmentService;
import com.investment.investmenttracker.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final InvestmentService investmentService;

    public UserController(UserService userService, InvestmentService investmentService) {
        this.userService = userService;
        this.investmentService = investmentService;
    }

    public static class CreateUserRequest {
        @NotBlank(message = "Username is mandatory")
        public String username;
    }

    @GetMapping
    public List<User> getAllUsers(){
        return userService.getAllUsers();
    }

    @GetMapping("/{userId}")
    public User getUserById(@PathVariable long userId){
        return userService.getUserById(userId);
    }

    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody CreateUserRequest request){
        User created = userService.createUser(request.username);
        return ResponseEntity.status(201).body(created);
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable long userId){
        userService.deleteUserById(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}/investments")
    public List<Investment> getUserInvestments(
            @PathVariable long userId,
            @RequestParam(required = false) String currency
    ){
        if (currency == null || currency.isBlank()){
            return investmentService.getAllInvestmentsByUser(userId);
        }
        return investmentService.getAllInvestmentsInCurrencyByUser(userId, currency.trim().toUpperCase());
    }

    @GetMapping("/{userId}/investments/summary")
    public ResponseEntity<BigDecimal> getUserInvestmentsSummary(
            @PathVariable long userId,
            @RequestParam(required = false) String currency
    ){
        if (currency == null || currency.isBlank()){
            return ResponseEntity.ok(investmentService.getTotalInvestmentsByUser(userId));
        }
        return ResponseEntity.ok(investmentService.getTotalInvestmentsByUserInCurrency(userId, currency.trim().toUpperCase()));
    }

    @PostMapping("/{userId}/investments")
    public ResponseEntity<Investment> addInvestment(@PathVariable long userId, @Valid @RequestBody Investment investment) {
        Investment savedInvestment = investmentService.createInvestment(investment, userId);
        return ResponseEntity.status(201).body(savedInvestment);
    }
}

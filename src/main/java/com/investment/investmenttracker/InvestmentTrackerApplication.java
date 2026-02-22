package com.investment.investmenttracker;


import com.investment.investmenttracker.dto.NbpRate;
import com.investment.investmenttracker.model.Investment;
import com.investment.investmenttracker.model.User;
import com.investment.investmenttracker.repository.InvestmentRepository;
import com.investment.investmenttracker.repository.UserRepository;
import com.investment.investmenttracker.service.NbpService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class InvestmentTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(InvestmentTrackerApplication.class, args);
    }
    @Bean
    public CommandLineRunner demo(InvestmentRepository investmentRepository, UserRepository userRepository){


        return args -> {
//            User newUser = new User("Test_User");
//            userRepository.save(newUser);
//
//
//            Investment investment = new Investment(BigDecimal.valueOf(100.00),"USD");
//            NbpService nbpService = new NbpService();
//            NbpRate nbpRate = nbpService.getRates(investment.getCurrency_name().trim().toUpperCase());
//            investment.setAmountInPln(investment.getAmount().multiply(BigDecimal.valueOf(nbpRate.getMid())));
//            investment.setExchangeRateDate(nbpRate.getEffectiveDate()); // seeding
//            investment.setUser(newUser);
//            investmentRepository.save(investment);
//            System.out.println("Saved");

            System.out.println("Current count in DB: " + investmentRepository.count());
        };
    }
}

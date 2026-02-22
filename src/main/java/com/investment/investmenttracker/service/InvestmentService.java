package com.investment.investmenttracker.service;


import com.investment.investmenttracker.dto.NbpRate;
import com.investment.investmenttracker.exception.InvalidAmountException;
import com.investment.investmenttracker.exception.InvalidCurrencyException;
import com.investment.investmenttracker.exception.InvestmentNotFoundException;
import com.investment.investmenttracker.exception.UserNotFoundException;
import com.investment.investmenttracker.model.User;
import org.springframework.stereotype.Service;
import com.investment.investmenttracker.model.Investment;
import com.investment.investmenttracker.repository.InvestmentRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class InvestmentService {
    private final InvestmentRepository investmentRepository;
    private final NbpService nbpService;
    private final UserService userService;

    public InvestmentService(InvestmentRepository investmentRepository, NbpService nbpService, UserService userService){
        this.investmentRepository = investmentRepository;
        this.nbpService = nbpService;
        this.userService = userService;
    }

    public List<Investment> getAllInvestments(){
        return investmentRepository.findAll();
    }

    public List<Investment> getAllInvestmentsByUser(Long userId){
        userService.getUserById(userId);
        return investmentRepository.findAllByUserId(userId);
    }

    public List<Investment> getAllInvestmentsInCurrency(String currency){
        return investmentRepository.findAllByCurrencyName(currency);
    }

    public List<Investment> getAllInvestmentsInCurrencyByUser(Long userId, String currency){
        userService.getUserById(userId);
        return investmentRepository.findAllInvestmentsByUserInCurrency(userId, currency);
    }

    public Investment getInvestmentById(long id){
        return investmentRepository.findById(id).orElseThrow(() -> new InvestmentNotFoundException("Investment with such an ID not found."));
    }

    public Investment createInvestment(Investment investment, long userId){// id dla usera
        if (investment.getAmount().compareTo(new BigDecimal("1000000")) > 0) {
            throw new InvalidAmountException("The amount is too big for the transaction");
        }

        User user = userService.getUserById(userId);
        investment.setUser(user);

        String cleanCurrency = investment.getCurrency_name().trim().toUpperCase();
        investment.setCurrency_name(cleanCurrency);

        NbpRate rate = nbpService.getRates(cleanCurrency);

        System.out.println(rate.getMid());

        investment.setAmountInPln(investment.getAmount().multiply(BigDecimal.valueOf(rate.getMid())));
        investment.setExchangeRateDate(rate.getEffectiveDate());

        return investmentRepository.save(investment);
    }

    public Investment updateInvestment(long id, Investment investment){
        Investment existingInvestment = getInvestmentById(id);

        boolean refresh = false;
        System.out.println("1");

        if (investment.getAmount() != null){
            existingInvestment.setAmount(investment.getAmount());
            refresh = true;
        }
        System.out.println("2");

        if (investment.getCurrency_name() != null){
            String cleanCurrency = investment.getCurrency_name().trim().toUpperCase();
            existingInvestment.setCurrency_name(cleanCurrency);
            refresh = true;

        }
        System.out.println("3");
        if (refresh){
            NbpRate rate = nbpService.getRates(existingInvestment.getCurrency_name().trim().toUpperCase());

            existingInvestment.setAmountInPln(existingInvestment.getAmount().multiply(BigDecimal.valueOf(rate.getMid())));
            existingInvestment.setExchangeRateDate(rate.getEffectiveDate());
        }
        System.out.println("4");

        return investmentRepository.save(existingInvestment);
    }

    public Investment adjustBalance(long id, BigDecimal amountToAdjust){
        Investment existingInvestment = getInvestmentById(id);

        BigDecimal newBalance = existingInvestment.getAmount().add(amountToAdjust);

        if (newBalance.compareTo(BigDecimal.ZERO) < 0){
            throw new InvalidAmountException("The balance can't be negative. Attempt to withdraw: " + amountToAdjust);
        }

        existingInvestment.setAmount(newBalance);

        NbpRate rate = nbpService.getRates(existingInvestment.getCurrency_name());

        existingInvestment.setAmountInPln(newBalance.multiply(BigDecimal.valueOf(rate.getMid())));
        existingInvestment.setExchangeRateDate(rate.getEffectiveDate());

        return investmentRepository.save(existingInvestment);
    }

    public Investment changeCurrencyName(long id, String adjustCurrencyName){

        String cleanCurrency = adjustCurrencyName.trim().toUpperCase();

        if (cleanCurrency.length() != 3){
            throw new InvalidCurrencyException("Investment with " + cleanCurrency +" was not found.");
        }

        Investment existingInvestment = getInvestmentById(id);

        if (existingInvestment.getCurrency_name().equalsIgnoreCase(cleanCurrency)){
            return existingInvestment;
        }

        existingInvestment.setCurrency_name(cleanCurrency);

        NbpRate rate = nbpService.getRates(existingInvestment.getCurrency_name());

        existingInvestment.setAmountInPln(existingInvestment.getAmount().multiply(BigDecimal.valueOf(rate.getMid())));
        existingInvestment.setExchangeRateDate(rate.getEffectiveDate());

        return investmentRepository.save(existingInvestment);
    }

    public Investment changeUser(Long id, Long newUserId){
        Investment investment = getInvestmentById(id);
        User user = userService.getUserById(newUserId);
        investment.setUser(user);
        return investmentRepository.save(investment);
    }

//    public BigDecimal getTotalInvestmentsInPln(){
//        BigDecimal total = investmentRepository.sumAllInvestmentsInPln();
//        return total != null ? total : BigDecimal.ZERO;
//    }

    public void deleteInvestmentById(long id){
        if (investmentRepository.existsById(id)){
            investmentRepository.deleteById(id);
        }else {
            throw new InvestmentNotFoundException("Investment with such an ID not found.");
        }
    }


    public BigDecimal getTotalInvestments(){
        BigDecimal total = investmentRepository.sumAllInvestments();
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalInvestmentsInCurrency(String currency){
        BigDecimal total = investmentRepository.sumAllInvestmentsInCurrency(currency);
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalInvestmentsByUserInCurrency(Long userId, String currency){
        userService.getUserById(userId);
        BigDecimal total = investmentRepository.sumAllInvestmentsByUserInCurrency(userId,currency);
        return total != null ? total : BigDecimal.ZERO;
    }

    public BigDecimal getTotalInvestmentsByUser(Long id){
        userService.getUserById(id);
        BigDecimal total = investmentRepository.sumAllInvestmentsByUser(id);
        return total != null ? total : BigDecimal.ZERO;
    }

    public boolean existsById(long id){
        return investmentRepository.existsById(id);
    }

}

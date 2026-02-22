package com.investment.investmenttracker.service;

import com.investment.investmenttracker.dto.NbpRate;
import com.investment.investmenttracker.exception.InvalidAmountException;
import com.investment.investmenttracker.exception.UserNotFoundException;
import com.investment.investmenttracker.model.Investment;
import com.investment.investmenttracker.model.User;
import com.investment.investmenttracker.repository.InvestmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InvestmentServiceTest {

    @Mock
    private InvestmentRepository investmentRepository;

    @Mock
    private NbpService nbpService;

    @Mock
    private UserService userService;

    @InjectMocks
    private InvestmentService investmentService;

    @Test
    void createInvestment_throwsWhenAmountTooBig() {
        long userId = 1L;

        Investment investment = new Investment();
        investment.setAmount(new BigDecimal("1000000.01"));
        investment.setCurrency_name("USD");

        assertThrows(InvalidAmountException.class, () -> investmentService.createInvestment(investment, userId));

        verifyNoInteractions(userService);
        verifyNoInteractions(nbpService);
        verify(investmentRepository, never()).save(any(Investment.class));
    }

    @Test
    void getAllInvestmentsByUser_throwsWhenUserNotFound() {
        long userId = 999L;

        when(userService.getUserById(userId)).thenThrow(new UserNotFoundException("User with such an ID not found."));

        assertThrows(UserNotFoundException.class, () -> investmentService.getAllInvestmentsByUser(userId));

        verify(userService, times(1)).getUserById(userId);
        verify(investmentRepository, never()).findAllByUserId(anyLong());
    }

    @Test
    void getAllInvestmentsByUser_returnsListWhenUserExists() {
        long userId = 1L;

        User user = new User("test_user");
        user.setId(userId);

        when(userService.getUserById(userId)).thenReturn(user);

        Investment inv = new Investment();
        inv.setId(10L);
        inv.setAmount(new BigDecimal("5.00"));
        inv.setCurrency_name("USD");

        when(investmentRepository.findAllByUserId(userId)).thenReturn(List.of(inv));

        List<Investment> result = investmentService.getAllInvestmentsByUser(userId);

        assertEquals(1, result.size());
        assertEquals(10L, result.getFirst().getId());
        verify(userService, times(1)).getUserById(userId);
        verify(investmentRepository, times(1)).findAllByUserId(userId);
    }

    @Test
    void returnAllInvestmentsInCurrency() {
        String currency = "USD";
        BigDecimal expectedTotal = new BigDecimal("1500");

        when(investmentRepository.sumAllInvestmentsInCurrency(currency)).thenReturn(expectedTotal);

        BigDecimal total = investmentService.getTotalInvestmentsInCurrency(currency);

        assertEquals(expectedTotal, total);
    }

    @Test
    void calculatePlnAndSaveInvestment() {
        long userId = 1L;

        User user = new User("test_user");
        user.setId(userId);

        Investment investment = new Investment();
        investment.setAmount(BigDecimal.valueOf(100));
        investment.setCurrency_name("USD");

        NbpRate rate = new NbpRate();
        rate.setMid(4.0);
        rate.setEffectiveDate(LocalDate.now());

        when(userService.getUserById(userId)).thenReturn(user);
        when(nbpService.getRates("USD")).thenReturn(rate);

        when(investmentRepository.save(any(Investment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Investment savedInvestment = investmentService.createInvestment(investment, userId);

        assertEquals(0, BigDecimal.valueOf(400.0).compareTo(savedInvestment.getAmountInPln()));
        assertEquals("USD", savedInvestment.getCurrency_name());
        assertEquals(user, savedInvestment.getUser());

        verify(userService, times(1)).getUserById(userId);
        verify(nbpService, times(1)).getRates("USD");
        verify(investmentRepository, times(1)).save(any(Investment.class));
    }

    @Test
    void throwsExceptionWhenAdjustingBelowZero() {
        long id = 1L;
        BigDecimal amountToAdjust = BigDecimal.valueOf(-500.00);

        Investment investment = new Investment();
        investment.setId(id);
        investment.setAmount(BigDecimal.valueOf(100.00));
        investment.setCurrency_name("USD");

        when(investmentRepository.findById(id)).thenReturn(Optional.of(investment));

        assertThrows(InvalidAmountException.class, () -> investmentService.adjustBalance(id, amountToAdjust));

        verify(investmentRepository, never()).save(any(Investment.class));
        verify(nbpService, never()).getRates(anyString());
        verify(investmentRepository, times(1)).findById(id);
    }

    @Test
    void successfullyAdjustBalanceAndSave() {
        long id = 1L;
        BigDecimal amountToAdjust = BigDecimal.valueOf(-500.00);

        Investment investment = new Investment();
        investment.setId(id);
        investment.setAmount(BigDecimal.valueOf(600.00));
        investment.setCurrency_name("USD");

        when(investmentRepository.findById(id)).thenReturn(Optional.of(investment));

        NbpRate rate = new NbpRate();
        rate.setMid(4.0);
        rate.setEffectiveDate(LocalDate.now());

        when(nbpService.getRates("USD")).thenReturn(rate);
        when(investmentRepository.save(any(Investment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Investment investmentExpected = investmentService.adjustBalance(id, amountToAdjust);

        assertEquals(0, BigDecimal.valueOf(100.00).compareTo(investmentExpected.getAmount()));
        verify(investmentRepository, times(1)).save(any(Investment.class));
        verify(nbpService, times(1)).getRates("USD");
    }
}


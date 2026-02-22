package com.investment.investmenttracker.service;

import com.investment.investmenttracker.dto.NbpRate;
import com.investment.investmenttracker.dto.NbpResponse;
import com.investment.investmenttracker.exception.InvalidCurrencyException;
import com.investment.investmenttracker.exception.RateNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;

@Service
public class NbpService {
    private final RestTemplate restTemplate = new RestTemplate(); // dla pobierania z url

    public NbpRate getRates(String currencyCode){

        if (currencyCode.equalsIgnoreCase("pln")){
            NbpRate plnRate = new NbpRate();
            plnRate.setMid(1.0);
            plnRate.setEffectiveDate(LocalDate.now());
            return plnRate;
        }

        String url = "https://api.nbp.pl/api/exchangerates/rates/a/" + currencyCode + "/?format=json";
        NbpResponse response;
        try{
            response = restTemplate.getForObject(url, NbpResponse.class);
        }catch(HttpClientErrorException.NotFound ex){
            throw new InvalidCurrencyException("Investment with " + currencyCode +" code was not found.");
        }

        if (response == null || response.getRates() == null || response.getCode() == null){
            throw new InvalidCurrencyException("Investment with " + currencyCode +" was not found.");
        }

        List<NbpRate> rates = response.getRates();

        if (rates.getFirst() == null || rates.isEmpty()){
            throw new RateNotFoundException("Data about the rates's missing.");
        }

        return rates.getFirst();
    }
}

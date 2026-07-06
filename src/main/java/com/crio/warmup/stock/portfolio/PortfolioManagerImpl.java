package com.crio.warmup.stock.portfolio;

import com.crio.warmup.stock.PortfolioManagerApplication;
import com.crio.warmup.stock.dto.AnnualizedReturn;
import com.crio.warmup.stock.dto.Candle;
import com.crio.warmup.stock.dto.PortfolioTrade;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.client.RestTemplate;

public class PortfolioManagerImpl
        implements PortfolioManager {

    private RestTemplate restTemplate;

    public PortfolioManagerImpl(
            RestTemplate restTemplate) {

        this.restTemplate = restTemplate;
    }

    protected List<Candle> getStockQuote(
            String symbol,
            LocalDate from,
            LocalDate to) {

        PortfolioTrade trade =
                new PortfolioTrade();

        trade.setSymbol(symbol);
        trade.setPurchaseDate(from);

        return PortfolioManagerApplication
                .fetchCandles(
                        trade,
                        to,
                        PortfolioManagerApplication
                                .getToken());
    }

    @Override
    public List<AnnualizedReturn>
    calculateAnnualizedReturn(
            List<PortfolioTrade> trades,
            LocalDate endDate) {

        List<AnnualizedReturn>
                annualizedReturns =
                new ArrayList<>();

        for (PortfolioTrade trade : trades) {

            List<Candle> candles =
                    getStockQuote(
                            trade.getSymbol(),
                            trade.getPurchaseDate(),
                            endDate);

            Double buyPrice =
                    PortfolioManagerApplication
                            .getOpeningPriceOnStartDate(
                                    candles);

            Double sellPrice =
                    PortfolioManagerApplication
                            .getClosingPriceOnEndDate(
                                    candles);

            AnnualizedReturn annualizedReturn =
                    PortfolioManagerApplication
                            .calculateAnnualizedReturns(
                                    endDate,
                                    trade,
                                    buyPrice,
                                    sellPrice);

            annualizedReturns.add(
                    annualizedReturn);
        }

        annualizedReturns.sort(
                (a, b) -> Double.compare(
                        b.getAnnualizedReturn(),
                        a.getAnnualizedReturn()
                )
        );

        return annualizedReturns;
    }
}
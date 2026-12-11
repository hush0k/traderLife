package com.hush0k.traderlife.market.internal.stocks;

import com.hush0k.traderlife.market.internal.StockType;
import com.hush0k.traderlife.market.internal.finnhub.FinnhubClient;
import com.hush0k.traderlife.market.internal.finnhub.FinnhubQuoteResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class StockPriceUpdater {

    private final StockRepository stockRepository;
    private final FinnhubClient finnhubClient;
    private final StockService stockService;

    @Scheduled(fixedRate = 60000)
    public void updateStock() {
        List<Stock> stocks =
                stockRepository.findByStockTypeAndPopularityRankIsNotNullOrderByPopularityRankAsc(StockType.STOCK);
        List<Stock> etfs = stockRepository.findByStockTypeAndPopularityRankIsNotNullOrderByPopularityRankAsc(StockType.ETF);


        Map<String, FinnhubQuoteResponse> quotes = new HashMap<>();
        for(Stock stock: stocks){
            try {
                quotes.put(stock.getTicker(), finnhubClient.getQuote(stock.getTicker()));
            } catch (Exception e) {
                log.warn("Data of stock with ticker {} not found", stock.getTicker());
            }
        }

        for(Stock stock: etfs){
            try {
                quotes.put(stock.getTicker(), finnhubClient.getQuote(stock.getTicker()));
            } catch (Exception e) {
                log.warn("Data of etf with ticker {} not found", stock.getTicker());
            }
        }

        stockService.updateStocks(quotes);
        log.info("Updated stocks for {} quotes", quotes.size());
    }

}

package com.hush0k.traderlife.market.internal.stocks;

import com.hush0k.traderlife.market.internal.StockType;
import com.hush0k.traderlife.market.internal.finnhub.FinnhubClient;
import com.hush0k.traderlife.market.internal.finnhub.FinnhubQuoteResponse;
import com.hush0k.traderlife.market.internal.stocks.dto.response.StockMarket;
import com.hush0k.traderlife.market.internal.stocks.dto.response.StockResponseDto;
import com.hush0k.traderlife.market.internal.stocks.dto.response.StockShortResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final StockMapper stockMapper;
    private final FinnhubClient finnhubClient;

    @Transactional(readOnly = true)
    public StockMarket getStockMarket() {
        List<StockShortResponseDto> stockList = findByStockType(StockType.STOCK);
        List<StockShortResponseDto> etfList = findByStockType(StockType.ETF);
        return new StockMarket(stockList,etfList);
    }

    @Transactional(readOnly = true)
    public StockResponseDto getStockResponseDto(String ticker) {
        return stockMapper.toStockResponseDto(stockRepository.findByTicker(ticker));
    }

    @Transactional(readOnly = true)
    public List<StockShortResponseDto> searchStock(String query) {
        return stockRepository.search(query.trim(), PageRequest.of(0, 10))
                .stream()
                .map(stockMapper::toStockShortResponseDto)
                .toList();
    }

    @Transactional
    public void updateStocks(Map<String, FinnhubQuoteResponse> quotes) {
        List<Stock> stocks = stockRepository.findByTickerIn(quotes.keySet());
        for (Stock stock : stocks) {
            FinnhubQuoteResponse quote = quotes.get(stock.getTicker());
            stock.setPrice(quote.c());
            stock.setChangePercent(quote.dp());
            stock.setChangeMoney(quote.d());
            stock.setPriceUpdatedAt(LocalDateTime.now());
        }
    }


    private List<StockShortResponseDto> findByStockType(StockType stockType) {
        return stockMapper.toShortListResponseDto(stockRepository.findByStockTypeAndPopularityRankIsNotNullOrderByPopularityRankAsc(stockType));
    }

}

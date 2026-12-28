package com.hush0k.traderlife.market.internal.stocks;

import com.hush0k.traderlife.market.StockApi;
import com.hush0k.traderlife.market.internal.StockType;
import com.hush0k.traderlife.market.internal.finnhub.FinnhubClient;
import com.hush0k.traderlife.market.internal.finnhub.FinnhubQuoteResponse;
import com.hush0k.traderlife.market.internal.stocks.dto.response.StockMarket;
import com.hush0k.traderlife.market.StockResponseDto;
import com.hush0k.traderlife.market.internal.stocks.dto.response.StockShortResponseDto;
import com.hush0k.traderlife.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class StockService implements StockApi {

    private final StockRepository stockRepository;
    private final StockMapper stockMapper;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final FinnhubClient finnhubClient;


    @Transactional(readOnly = true)
    public StockMarket getStockMarket() {
        List<StockShortResponseDto> stockList = findByStockType(StockType.STOCK);
        List<StockShortResponseDto> etfList = findByStockType(StockType.ETF);
        return new StockMarket(stockList,etfList);
    }

    @Transactional(readOnly = true)
    public List<StockShortResponseDto> searchStock(String query) {
        return stockRepository.search(query.trim(), PageRequest.of(0, 10))
                .stream()
                .map(stockMapper::toStockShortResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StockResponseDto getStockByTicker(String t) {
        String ticker = t.toUpperCase();
        String key = "stock:" + ticker;

        try {
            String value = redis.opsForValue().get(key);
            if (value != null) {
                return objectMapper.readValue(value, StockResponseDto.class);
            }
        } catch (Exception e) {
            log.warn("Redis read failed for {}: {}", key, e.getMessage());
        }

        Stock stock = stockRepository.findByTicker(ticker).orElseThrow(
                () -> new NotFoundException(String.format("Stock with ticker %s not found", ticker))
        );
        FinnhubQuoteResponse quote = finnhubClient.getQuote(stock.getTicker());
        stock.setPrice(quote.c());
        stock.setChangePercent(quote.dp());
        stock.setChangeMoney(quote.d());
        stock.setPriceUpdatedAt(LocalDateTime.now());

        try {
            Duration ttl = Duration.ofMinutes(1).plusMillis(ThreadLocalRandom.current().nextInt(0, 100));
            redis.opsForValue().set(key, objectMapper.writeValueAsString(stock), ttl);
        } catch (Exception e) {
            log.warn("Redis set failed for {}: {}", key, e.getMessage());
        }

        return stockMapper.toStockResponseDto(stock);
    }

    @Transactional(readOnly = true)
    public List<StockShortResponseDto> findStocksByTickers(Set<String> tickers) {
        return stockMapper.toShortListResponseDto(stockRepository.findByTickerIn(tickers));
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

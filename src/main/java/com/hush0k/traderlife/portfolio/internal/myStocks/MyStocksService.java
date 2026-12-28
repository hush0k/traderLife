package com.hush0k.traderlife.portfolio.internal.myStocks;

import com.hush0k.traderlife.portfolio.internal.dto.request.MyStocksCreateDto;
import com.hush0k.traderlife.portfolio.internal.dto.request.MyStocksSellDto;
import com.hush0k.traderlife.portfolio.internal.dto.response.MyStocksResponseDto;
import com.hush0k.traderlife.portfolio.internal.portfolio.Portfolio;
import com.hush0k.traderlife.portfolio.internal.portfolio.PortfolioMapper;
import com.hush0k.traderlife.portfolio.internal.portfolio.PortfolioService;
import com.hush0k.traderlife.shared.exception.BadRequestException;
import com.hush0k.traderlife.shared.exception.NotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Validated
public class MyStocksService {

    private final MyStocksMapper myStocksMapper;
    private final MyStocksRepository myStocksRepository;
    private final PortfolioService portfolioService;
    private final PortfolioMapper portfolioMapper;

    @Transactional
    public MyStocksResponseDto buyStocks(@Valid MyStocksCreateDto dto, UUID userId, UUID key) {
        Portfolio portfolio = portfolioService.lockPortfolioByUserId(userId);
        String ticker = dto.ticker().toUpperCase();

        if (myStocksRepository.saveIdempotencyKey(userId, key) == 0) {
            MyStocks existing = myStocksRepository.findByTickerAndPortfolioId(ticker, portfolio.getId()).orElseThrow(
                    () -> new NotFoundException("Stock with this ticker: " + ticker + " not found")
            );
            return myStocksMapper.toMyStocksResponseDto(existing);
        }

        Optional<MyStocks> find = myStocksRepository.findByTickerAndPortfolioId(ticker, portfolio.getId());

        if (find.isPresent()) {
            MyStocks stock = find.get();
            int newQuantity = stock.getQuantity() + dto.quantity();
            BigDecimal totalCost = stock.getPurchasePrice().multiply(BigDecimal.valueOf(stock.getQuantity()))
                    .add(dto.purchasePrice().multiply(BigDecimal.valueOf(dto.quantity())));

            stock.setQuantity(newQuantity);
            stock.setPurchasePrice(totalCost.divide(BigDecimal.valueOf(newQuantity), 2, RoundingMode.HALF_UP));

            return myStocksMapper.toMyStocksResponseDto(stock);
        }

        MyStocks myStocks = myStocksMapper.toMyStocks(dto);
        myStocks.setPortfolio(portfolio);
        myStocks.setTicker(ticker);
        return myStocksMapper.toMyStocksResponseDto(myStocksRepository.save(myStocks));
    }

    @Transactional
    public void sellStocks(@Valid MyStocksSellDto dto, UUID userId, UUID key) {
        if (myStocksRepository.saveIdempotencyKey(userId, key) == 0) {
            return;
        }

        String ticker = dto.ticker().toUpperCase();
        Portfolio portfolio = portfolioService.lockPortfolioByUserId(userId);

        MyStocks myStocks = myStocksRepository.findByTickerAndPortfolioId(ticker, portfolio.getId()).orElseThrow(
                () -> new NotFoundException("Stock with this ticker: " +  ticker + " in portfolio: " + portfolio.getId() + " not found")
        );

        if (myStocks.getQuantity() < dto.quantity()) {
            throw new BadRequestException("Invalid stock quantity");
        } else if (myStocks.getQuantity() == dto.quantity()) {
            myStocksRepository.delete(myStocks);
        } else {
            myStocks.setQuantity(myStocks.getQuantity() - dto.quantity());
        }
    }

    @Transactional(readOnly = true)
    public List<MyStocksResponseDto> getMyStocks(UUID userId) {
        UUID portfolioId = portfolioService.getPortfolioIdByUserId(userId);
        return myStocksRepository.findByPortfolioId(portfolioId).stream()
                .map(myStocksMapper::toMyStocksResponseDto)
                .toList();
    }

}

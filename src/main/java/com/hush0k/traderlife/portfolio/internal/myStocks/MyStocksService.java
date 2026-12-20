package com.hush0k.traderlife.portfolio.internal.myStocks;

import com.hush0k.traderlife.portfolio.internal.dto.request.MyStocksCreateDto;
import com.hush0k.traderlife.portfolio.internal.dto.response.MyStocksResponseDto;
import com.hush0k.traderlife.portfolio.internal.portfolio.PortfolioService;
import com.hush0k.traderlife.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MyStocksService {

    private final MyStocksMapper myStocksMapper;
    private final MyStocksRepository myStocksRepository;
    private final PortfolioService portfolioService;

    @Transactional
    public MyStocksResponseDto createMyStocks(MyStocksCreateDto dto) {
        MyStocks myStocks = myStocksMapper.toMyStocks(dto);
        MyStocks saved = myStocksRepository.save(myStocks);
        return myStocksMapper.toMyStocksResponseDto(saved);
    }

    @Transactional(readOnly = true)
    public MyStocksResponseDto getMyStocksById(UUID myStocksId) {
        return myStocksMapper.toMyStocksResponseDto(myStocksRepository.findById(myStocksId).orElseThrow(
                () -> new NotFoundException("My Stocks with id: " + myStocksId + " not found")
        ));
    }

    @Transactional(readOnly = true)
    public List<MyStocksResponseDto> getMyStocks(UUID userId) {
        UUID portfolioId = portfolioService.getPorfolioIdByUserId(userId);
        return myStocksRepository.findByPortfolioId(portfolioId).stream()
                .map(myStocksMapper::toMyStocksResponseDto)
                .toList();
    }

}

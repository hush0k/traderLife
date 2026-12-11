package com.hush0k.traderlife.market.internal.stocks;

import com.hush0k.traderlife.market.internal.stocks.dto.response.StockResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @GetMapping("/{ticker}")
    public StockResponseDto getStock(@PathVariable String ticker){}

}

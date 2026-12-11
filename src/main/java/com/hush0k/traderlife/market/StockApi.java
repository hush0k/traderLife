package com.hush0k.traderlife.market;

public interface StockApi {
    public StockResponseDto getStockByTicker(String ticker);
}

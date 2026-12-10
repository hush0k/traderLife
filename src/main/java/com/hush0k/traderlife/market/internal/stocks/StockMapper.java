package com.hush0k.traderlife.market.internal.stocks;

import com.hush0k.traderlife.market.internal.stocks.dto.response.StockResponseDto;
import com.hush0k.traderlife.market.internal.stocks.dto.response.StockShortResponseDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface StockMapper {

    List<StockShortResponseDto> toShortListResponseDto(List<Stock> stock);
    StockResponseDto toStockResponseDto(Stock stock);
    StockShortResponseDto toStockShortResponseDto(Stock stock);

}

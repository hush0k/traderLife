package com.hush0k.traderlife.portfolio.internal.myStocks;

import com.hush0k.traderlife.portfolio.internal.dto.request.MyStocksCreateDto;
import com.hush0k.traderlife.portfolio.internal.dto.response.MyStocksResponseDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MyStocksMapper {
    MyStocks toMyStocks(MyStocksCreateDto myStocksCreateDto);
    MyStocksResponseDto toMyStocksResponseDto(MyStocks myStocks);
}

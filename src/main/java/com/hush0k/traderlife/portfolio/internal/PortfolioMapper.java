package com.hush0k.traderlife.portfolio.internal;

import com.hush0k.traderlife.portfolio.internal.dto.response.PortfolioResponseDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PortfolioMapper {

    PortfolioResponseDto toPortfolioResponseDto(Portfolio portfolio);

}

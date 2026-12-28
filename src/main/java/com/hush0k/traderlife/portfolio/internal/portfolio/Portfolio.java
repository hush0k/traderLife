package com.hush0k.traderlife.portfolio.internal.portfolio;

import com.hush0k.traderlife.portfolio.internal.enums.PortfolioStatus;
import com.hush0k.traderlife.shared.BaseEntity;
import com.hush0k.traderlife.shared.enums.Currency;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "portfolios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Portfolio extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "total_price")
    @Builder.Default
    private BigDecimal totalPrice = BigDecimal.ZERO;

    @Column(name = "entire_change")
    @Builder.Default
    private BigDecimal entireChange = BigDecimal.ZERO;

    @Column(name = "entire_change_percentage")
    @Builder.Default
    private BigDecimal entireChangePercentage = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency")
    @Builder.Default
    private Currency currency =  Currency.USD;

    @Enumerated(EnumType.STRING)
    @Column(name = "portfolio_status")
    @Builder.Default
    private PortfolioStatus portfolioStatus = PortfolioStatus.ACTIVE;

}

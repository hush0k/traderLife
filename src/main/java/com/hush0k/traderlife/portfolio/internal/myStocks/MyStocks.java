package com.hush0k.traderlife.portfolio.internal.myStocks;

import com.hush0k.traderlife.portfolio.internal.portfolio.Portfolio;
import com.hush0k.traderlife.shared.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "my_stocks")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MyStocks extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "portfolio_id")
    private Portfolio portfolio;

    @Column(name = "stock_ticker",  nullable = false)
    private String ticker;

    @Column(name = "quantity", nullable = false)
    @Positive
    private int quantity;

    @Column(name = "purchase_price", nullable = false)
    private BigDecimal purchasePrice;

}

package com.hush0k.traderlife.market.internal.stocks;


import com.hush0k.traderlife.shared.enums.Currency;
import com.hush0k.traderlife.market.internal.StockType;
import com.hush0k.traderlife.shared.BaseEntity;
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
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "stocks")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Stock extends BaseEntity {

    @Column(name = "ticker")
    private String ticker;

    @Column(name = "name")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "stock_type")
    private StockType stockType;

    @Column(name = "description")
    private String description;

    @Column(name = "exchange")
    private String exchange;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency")
    private Currency currency;

    @Column(name = "sector")
    private String sector;

    @Column(name = "industry")
    private String industry;

    @Column(name = "country")
    private String country;

    @Column(name = "state")
    private String state;

    @Column(name = "city")
    private String city;

    @Column(name = "address")
    private String address;

    @Column(name = "phone")
    private String phone;

    @Column(name = "web_url")
    private String webUrl;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "cusip")
    private String cusip;

    @Column(name = "sedol")
    private String sedol;

    @Column(name = "employee_total")
    private Integer employeeTotal;

    @Column(name = "ipo")
    private LocalDate ipo;

    @Column(name = "market_capitalization")
    private BigDecimal marketCapitalization;

    @Column(name = "share_outstanding")
    private BigDecimal shareOutstanding;

    @Column(name = "popularity_rank")
    private Integer popularityRank;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "change_percent")
    private BigDecimal changePercent;

    @Column(name = "change_money")
    private BigDecimal changeMoney;

    @Column(name = "price_updated_at")
    private LocalDateTime priceUpdatedAt;

}

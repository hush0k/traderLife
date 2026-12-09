package com.hush0k.traderlife.balance.internal.balanceHistory;

import com.hush0k.traderlife.balance.internal.balance.Balance;
import com.hush0k.traderlife.balance.internal.balanceHistory.dto.request.ProductInfo;
import com.hush0k.traderlife.balance.internal.enums.Currency;
import com.hush0k.traderlife.balance.internal.enums.OperationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "balance_history")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class BalanceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "balance_id")
    private Balance balance;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "operation_type")
    private OperationType operationType;

    @Column(name = "price")
    private BigDecimal price;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "transfer_fee")
    private BigDecimal transferFee;

    @Column(name = "total_sum")
    private BigDecimal totalSum;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "product_info", columnDefinition = "jsonb")
    private ProductInfo productInfo;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency")
    private Currency currency;
}
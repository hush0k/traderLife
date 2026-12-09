package com.hush0k.traderlife.balance.internal.balance;

import com.hush0k.traderlife.balance.internal.balanceHistory.BalanceHistory;
import com.hush0k.traderlife.balance.internal.enums.BalanceStatus;
import com.hush0k.traderlife.balance.internal.enums.Currency;
import com.hush0k.traderlife.shared.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "balance")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Balance extends BaseEntity {

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "balance")
    @PositiveOrZero
    private BigDecimal balance;

    @OneToMany(mappedBy = "balance")
    private List<BalanceHistory> history;

    @Enumerated(EnumType.STRING)
    @Column(name = "balance_status")
    private BalanceStatus balanceStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency")
    private Currency currency;

    @Column(name = "deleted_at")
    private Instant deletedAt;

}

package com.hush0k.traderlife.balance.internal.balanceHistory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BalanceHistoryRepository extends JpaRepository<BalanceHistory, UUID> {

    Page<BalanceHistory> findAllByBalanceId(UUID balanceId, Pageable pageable);

}

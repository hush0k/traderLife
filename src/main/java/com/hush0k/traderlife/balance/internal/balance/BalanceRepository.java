package com.hush0k.traderlife.balance.internal.balance;

import com.hush0k.traderlife.balance.internal.balanceHistory.BalanceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BalanceRepository extends JpaRepository<BalanceHistory, UUID> {

}

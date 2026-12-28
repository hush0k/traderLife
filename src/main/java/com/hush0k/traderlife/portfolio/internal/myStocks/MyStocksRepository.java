package com.hush0k.traderlife.portfolio.internal.myStocks;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MyStocksRepository extends JpaRepository<MyStocks, UUID> {
    List<MyStocks> findByPortfolioId(UUID portfolioId);

    Optional<MyStocks> findByTickerAndPortfolioId(String ticker, UUID portfolioId);

    @Modifying
    @Query(value = "insert into idempotency_keys (user_id, idem_key) values (:userId, :key) on conflict do nothing", nativeQuery = true)
    int saveIdempotencyKey(UUID userId, UUID key);
}

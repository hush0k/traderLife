package com.hush0k.traderlife.portfolio.internal.myStocks;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MyStocksRepository extends JpaRepository<MyStocks, UUID> {
    List<MyStocks> findByPortfolioId(UUID portfolioId);
}

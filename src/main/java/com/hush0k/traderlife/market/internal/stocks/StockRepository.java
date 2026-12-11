package com.hush0k.traderlife.market.internal.stocks;

import com.hush0k.traderlife.market.internal.StockType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface StockRepository extends JpaRepository<Stock, UUID> {

    List<Stock> findByStockTypeAndPopularityRankIsNotNullOrderByPopularityRankAsc(StockType stockType);

    Optional<Stock> findByTicker(String ticker);

    @Query("""
        select s from Stock s
        where lower(s.ticker) like lower(concat(:q, '%'))
           or lower(s.name) like lower(concat('%', :q, '%'))
        order by
            case
                when upper(s.ticker) = upper(:q) then 0
                when lower(s.ticker) like lower(concat(:q, '%')) then 1
                else 2
            end,
            s.popularityRank asc nulls last,
            s.name asc
        """)
    List<Stock> search(@Param("q") String q, Pageable pageable);

    List<Stock> findByTickerIn(Set<String> tickers);


}

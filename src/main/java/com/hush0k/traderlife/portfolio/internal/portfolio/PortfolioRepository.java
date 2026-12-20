package com.hush0k.traderlife.portfolio.internal.portfolio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, UUID> {

    Optional<Portfolio> findByUserId(UUID userId);

    @Query("select p.id from Portfolio p where p.user_id = :userId")
    Optional<UUID> findPortfolioIdByUserId(UUID userId);


}

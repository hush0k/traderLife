package com.hush0k.traderlife.balance.internal.balance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BalanceRepository extends JpaRepository<Balance, UUID> {

    @Modifying(clearAutomatically = true)
    @Query("update Balance b set b.balance = b.balance - :amount where b.id = :id and b.balance >= :amount")
    int debit(@Param("id") UUID id, @Param("amount") BigDecimal amount);

    @Modifying(clearAutomatically = true)
    @Query("update Balance b set b.balance = b.balance + :amount where b.id = :id")
    int credit(@Param("id") UUID id, @Param("amount") BigDecimal amount);

    List<Balance> findAllByUserId(UUID userId);

    @Query("select b.id from Balance b where b.userId = :userId")
    List<UUID> findBalanceIdsByUserId(UUID userId);


}

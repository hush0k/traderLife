package com.hush0k.traderlife.user.internal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByGoogleSub(String googleSub);

    Page<User> findByDeletedFalse(Pageable pageable);

    Page<User> findByDeletedTrue(Pageable pageable);

    Optional<User> findByUsernameIgnoreCase(String username);

    @Query("select case when count(u) > 0 then true else false end from User u where lower(u.email) = lower(:email) and u.deleted = true")
    boolean userDeletedByEmail(@Param("email") String email);

    @Query("select case when count(u) > 0 then true else false end from User u where lower(u.username) = lower(:username) and u.deleted = true")
    boolean userDeletedByUsername(@Param("username") String username);

}

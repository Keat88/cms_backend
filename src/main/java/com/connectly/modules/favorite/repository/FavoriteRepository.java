package com.connectly.modules.favorite.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.connectly.modules.favorite.entity.Favorite;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Favorite> findByUserIdAndContactId(Long userId, Long contactId);
    boolean existsByUserIdAndContactId(Long userId, Long contactId);
    long countByUserId(Long userId);
}


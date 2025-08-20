package com.artspirationbyaqsa.repository;

import com.artspirationbyaqsa.model.BaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * Base repository interface demonstrating inheritance
 */
@NoRepositoryBean
public interface BaseRepository<T extends BaseEntity> extends JpaRepository<T, Long> {
    // Common repository methods can be defined here
}
package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.BaseEntity;
import com.artspirationbyaqsa.repository.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

/**
 * Abstract base service class demonstrating inheritance and polymorphism
 */
public abstract class BaseService<T extends BaseEntity> {

    protected final BaseRepository<T> repository;

    public BaseService(BaseRepository<T> repository) {
        this.repository = repository;
    }

    // Template method pattern - can be overridden by subclasses
    public List<T> findAll() {
        return repository.findAll();
    }

    public Page<T> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Optional<T> findById(Long id) {
        return repository.findById(id);
    }

    public T save(T entity) {
        validate(entity);
        return repository.save(entity);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    public long count() {
        return repository.count();
    }

    // Abstract method - must be implemented by subclasses (polymorphism)
    public abstract Page<T> search(String query, Pageable pageable);

    // Protected method for validation - can be overridden
    protected void validate(T entity) {
        // Default validation logic
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
    }
}
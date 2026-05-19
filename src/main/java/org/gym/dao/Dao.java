package org.gym.dao;

import java.util.List;
import java.util.Optional;

public interface Dao<T> {
    List<T> findAll();
    Optional<T> findById(Long id);
    T save(T entity);
    T update(T entity);
    void delete(T entity);
}

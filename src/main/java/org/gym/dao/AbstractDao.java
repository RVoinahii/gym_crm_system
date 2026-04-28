package org.gym.dao;

import org.gym.model.Identifiable;
import org.slf4j.Logger;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public abstract class AbstractDao<T extends Identifiable> implements Dao<T> {
    protected Map<Long, T> storage;
    protected final AtomicLong idGenerator = new AtomicLong(0);

    protected abstract Logger getLogger();

    protected abstract String getEntityName();

    @Override
    public Collection<T> findAll() {
        return storage.values();
    }

    @Override
    public Optional<T> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public T save(T entity) {
        if (entity.getId() == null) {
            entity.setId(idGenerator.incrementAndGet());
        }
        storage.put(entity.getId(), entity);
        getLogger().debug("Saved {} with id: {}", getEntityName(), entity.getId());
        return entity;
    }

    @Override
    public T update(T entity) {
        if (entity.getId() == null || !storage.containsKey(entity.getId())) {
            throw new IllegalArgumentException(
                    getEntityName() + " with id " + entity.getId() + " was not found for update"
            );
        }

        storage.put(entity.getId(), entity);
        getLogger().debug("Updated {} with id: {}", getEntityName(), entity.getId());
        return entity;
    }

    @Override
    public void delete(Long id) {
        T removed = storage.remove(id);
        if (removed != null) {
            getLogger().debug("Deleted {} with id: {}", getEntityName(), id);
        } else {
            getLogger().warn("{} with id {} was not found for deletion", getEntityName(), id);
        }
    }

    protected void syncIdGenerator() {
        long maxId = storage.keySet().stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L);
        idGenerator.set(maxId);
    }
}
